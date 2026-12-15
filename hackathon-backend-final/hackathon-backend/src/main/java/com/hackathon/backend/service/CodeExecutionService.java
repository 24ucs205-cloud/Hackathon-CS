
package com.hackathon.backend.service;

import com.hackathon.backend.model.Question;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CodeExecutionService {

    private static final int TIMEOUT_SECONDS = 10;
    private static final int COMPILE_TIMEOUT_SECONDS = 15;

    // ==========================================
    // AUTO EVALUATION
    // ==========================================

    public ExecutionResult execute(
            String language,
            String sourceCode,
            List<Question.TestCase> testCases) {

        int passed = 0;
        StringBuilder errors = new StringBuilder();

        if (testCases == null || testCases.isEmpty()) {
            return new ExecutionResult(
                    0, 0, 0,
                    "NO_TEST_CASES",
                    "No test cases are available."
            );
        }

        for (Question.TestCase testCase : testCases) {

            RunResult result = runCodeForParticipant(
                    language,
                    sourceCode,
                    testCase.getInput()
            );

            if (!"SUCCESS".equals(result.status())) {

                if (result.errorOutput() != null
                        && !result.errorOutput().isBlank()) {

                    errors.append(result.errorOutput())
                            .append("\n");
                }

                continue;
            }

            String actual = result.output() == null
                    ? "" : result.output().trim();

            String expected = testCase.getExpectedOutput() == null
                    ? "" : testCase.getExpectedOutput().trim();

            if (actual.equals(expected)) {
                passed++;
            }
        }

        double score = 100.0 * passed / testCases.size();

        return new ExecutionResult(
                passed,
                testCases.size(),
                score,
                "EXECUTED",
                errors.toString()
        );
    }

    // ==========================================
    // RUN CODE FOR PARTICIPANT
    // ==========================================

    public RunResult runCodeForParticipant(
            String language,
            String sourceCode,
            String input) {

        Path dir = null;

        try {

            if (language == null
                    || sourceCode == null
                    || sourceCode.isBlank()) {

                return new RunResult(
                        "ERROR",
                        "",
                        "Language and code are required."
                );
            }

            String lang = language.trim().toLowerCase();

            boolean windows = System.getProperty("os.name")
                    .toLowerCase().contains("win");

            dir = Files.createTempDirectory(
                    "hackathon-" + UUID.randomUUID()
            );

            List<String> compileCommand = new ArrayList<>();
            List<String> runCommand = new ArrayList<>();

            Path sourceFile;

            Path executable = dir.resolve(
                    windows ? "main.exe" : "main"
            );

            // ==================================
            // LANGUAGE CONFIGURATION
            // ==================================

            switch (lang) {

                case "c" -> {

                    sourceFile = dir.resolve("main.c");

                    Files.writeString(
                            sourceFile,
                            sourceCode,
                            StandardCharsets.UTF_8
                    );

                    compileCommand.add("gcc");
                    compileCommand.add(sourceFile.toString());
                    compileCommand.add("-o");
                    compileCommand.add(executable.toString());

                    runCommand.add(executable.toString());
                }

                case "c++", "cpp" -> {

                    sourceFile = dir.resolve("main.cpp");

                    Files.writeString(
                            sourceFile,
                            sourceCode,
                            StandardCharsets.UTF_8
                    );

                    compileCommand.add("g++");
                    compileCommand.add(sourceFile.toString());
                    compileCommand.add("-o");
                    compileCommand.add(executable.toString());

                    runCommand.add(executable.toString());
                }

                case "java" -> {

                    sourceFile = dir.resolve("Main.java");

                    Files.writeString(
                            sourceFile,
                            sourceCode,
                            StandardCharsets.UTF_8
                    );

                    compileCommand.add("javac");
                    compileCommand.add("-encoding");
                    compileCommand.add("UTF-8");
                    compileCommand.add(sourceFile.toString());

                    runCommand.add("java");
                    runCommand.add("-cp");
                    runCommand.add(dir.toString());
                    runCommand.add("Main");
                }

                case "javascript", "js" -> {

                    sourceFile = dir.resolve("main.js");

                    Files.writeString(
                            sourceFile,
                            sourceCode,
                            StandardCharsets.UTF_8
                    );

                    runCommand.add("node");
                    runCommand.add(sourceFile.toString());
                }

                default -> {

                    return new RunResult(
                            "UNSUPPORTED_LANGUAGE",
                            "",
                            "Supported languages: C, C++, Java, JavaScript."
                    );
                }
            }

            // ==================================
            // COMPILATION
            // ==================================

            if (!lang.equals("javascript")
                    && !lang.equals("js")) {

                ProcessResult compilation = runProcess(
                        compileCommand,
                        dir,
                        "",
                        COMPILE_TIMEOUT_SECONDS
                );

                if (compilation.timedOut()) {

                    return new RunResult(
                            "COMPILE_ERROR",
                            compilation.output(),
                            "Compilation timed out."
                    );
                }

                if (compilation.exitCode() != 0) {

                    return new RunResult(
                            "COMPILE_ERROR",
                            compilation.output(),
                            compilation.output()
                    );
                }
            }

            // ==================================
            // PROGRAM EXECUTION
            // ==================================

            ProcessResult execution = runProcess(
                    runCommand,
                    dir,
                    input,
                    TIMEOUT_SECONDS
            );

            if (execution.timedOut()) {

                return new RunResult(
                        "TIME_LIMIT_EXCEEDED",
                        execution.output(),
                        "Program exceeded the time limit."
                );
            }

            if (execution.exitCode() != 0) {

                return new RunResult(
                        "RUNTIME_ERROR",
                        execution.output(),
                        "Program exited with code "
                                + execution.exitCode()
                                + ". Details: "
                                + execution.output()
                );
            }

            return new RunResult(
                    "SUCCESS",
                    execution.output(),
                    ""
            );

        } catch (IOException e) {

            log.error("Compiler/runtime could not start", e);

            return new RunResult(
                    "COMPILER_NOT_FOUND",
                    "",
                    "Compiler or runtime could not start. "
                            + "Check PATH and installation. "
                            + e.getMessage()
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            return new RunResult(
                    "ERROR",
                    "",
                    "Program execution was interrupted."
            );

        } catch (Exception e) {

            log.error("Code execution failed", e);

            return new RunResult(
                    "ERROR",
                    "",
                    e.getMessage() == null
                            ? "Unknown execution error."
                            : e.getMessage()
            );

        } finally {

            if (dir != null) {
                cleanup(dir);
            }
        }
    }

    // ==========================================
    // PROCESS RUNNER
    // ==========================================

    private ProcessResult runProcess(
            List<String> command,
            Path directory,
            String input,
            int timeoutSeconds)
            throws IOException, InterruptedException {

        ProcessBuilder builder = new ProcessBuilder(command);

        builder.directory(directory.toFile());

        builder.redirectErrorStream(true);

        Process process = builder.start();

        // Read program output while running.

        CompletableFuture<String> outputFuture =
                CompletableFuture.supplyAsync(() -> {

                    try {

                        return new String(
                                process.getInputStream().readAllBytes(),
                                StandardCharsets.UTF_8
                        );

                    } catch (IOException e) {

                        return "Output reading error: "
                                + e.getMessage();
                    }
                });

        // Send input to program.

        try (OutputStreamWriter writer =
                     new OutputStreamWriter(
                             process.getOutputStream(),
                             StandardCharsets.UTF_8)) {

            if (input != null && !input.isEmpty()) {

                writer.write(input);

                if (!input.endsWith("\n")) {
                    writer.write("\n");
                }
            }
        }

        // Wait for program completion.

        boolean finished = process.waitFor(
                timeoutSeconds,
                TimeUnit.SECONDS
        );

        if (!finished) {

            process.destroyForcibly();

            process.waitFor();
        }

        String output;

        try {

            output = outputFuture.get(
                    5,
                    TimeUnit.SECONDS
            );

        } catch (Exception e) {

            output = "Could not retrieve output: "
                    + e.getMessage();
        }

        return new ProcessResult(
                finished ? process.exitValue() : -1,
                output,
                !finished
        );
    }

    // ==========================================
    // CLEAN TEMPORARY FILES
    // ==========================================

    private void cleanup(Path directory) {

        try (var paths = Files.walk(directory)) {

            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {

                        try {

                            Files.deleteIfExists(path);

                        } catch (IOException e) {

                            log.warn(
                                    "Could not delete temporary file: {}",
                                    path
                            );
                        }
                    });

        } catch (IOException e) {

            log.warn(
                    "Could not clean temporary directory: {}",
                    directory
            );
        }
    }

    // ==========================================
    // RESULT TYPES
    // ==========================================

    private record ProcessResult(
            int exitCode,
            String output,
            boolean timedOut
    ) {}

    public record RunResult(
            String status,
            String output,
            String errorOutput
    ) {}

    public record ExecutionResult(
            int passed,
            int total,
            double score,
            String status,
            String errorOutput
    ) {}
}
