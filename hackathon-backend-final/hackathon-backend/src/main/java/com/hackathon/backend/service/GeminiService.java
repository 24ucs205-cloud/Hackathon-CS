package com.hackathon.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackathon.backend.dto.QuestionGenerationRequest;
import com.hackathon.backend.exception.ApiException;
import com.hackathon.backend.model.Question;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Integrates with the Google Gemini API to generate structured coding
 * questions. The API key is read from the GEMINI_API_KEY environment
 * variable (see application.properties) and is never hard-coded.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-1.5-flash}")
    private String model;

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public List<Question> generateQuestions(QuestionGenerationRequest request) {
        if (!isConfigured()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Gemini API key is not configured. Set the GEMINI_API_KEY environment variable to enable AI question generation.");
        }

        String prompt = buildPrompt(request);

        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;

        var body = new java.util.HashMap<String, Object>();
        body.put("contents", List.of(
                java.util.Map.of("parts", List.of(java.util.Map.of("text", prompt)))
        ));
        body.put("generationConfig", java.util.Map.of("response_mime_type", "application/json"));

        String raw;
        try {
            raw = webClient.post()
                    .uri(url)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            log.error("Gemini API call failed", e);
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Failed to reach the Gemini API: " + e.getMessage());
        }

        String jsonText = extractText(raw);
        return parseQuestions(jsonText, request);
    }

    private String buildPrompt(QuestionGenerationRequest request) {
        return """
                You are generating coding challenge questions for a hackathon.
                Language: %s
                Topic: %s
                Difficulty: %s
                Number of questions: %d

                Respond with ONLY a JSON array (no markdown fences, no commentary). Each element must be an object with:
                title, description, inputFormat, outputFormat, constraints, sampleInput, sampleOutput,
                and testCases (an array of objects with "input" and "expectedOutput").
                Make the questions non-trivial and appropriate for a competitive hackathon setting.
                """.formatted(request.getLanguage(), request.getTopic(), request.getDifficulty(), request.getNumberOfQuestions());
    }

    private String extractText(String rawResponse) {
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Unexpected Gemini response format");
        }
    }

    private List<Question> parseQuestions(String jsonText, QuestionGenerationRequest request) {
        List<Question> result = new ArrayList<>();
        String cleaned = jsonText.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("```json", "").replaceAll("```", "").trim();
        }

        JsonNode arr;
        try {
            arr = objectMapper.readTree(cleaned);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini returned malformed JSON and it was rejected");
        }

        if (!arr.isArray()) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini response was not a JSON array and was rejected");
        }

        for (JsonNode node : arr) {
            if (!node.has("title") || !node.has("description")) {
                continue; // reject malformed entries rather than saving partial data
            }
            Question q = new Question();
            q.setRound(com.hackathon.backend.model.enums.Round.valueOf(request.getRound().toUpperCase()));
            q.setLanguage(request.getLanguage());
            q.setTopic(request.getTopic());
            try {
                q.setDifficulty(com.hackathon.backend.model.enums.Difficulty.valueOf(request.getDifficulty().toUpperCase()));
            } catch (Exception e) {
                q.setDifficulty(com.hackathon.backend.model.enums.Difficulty.MEDIUM);
            }
            q.setTitle(node.path("title").asText());
            q.setDescription(node.path("description").asText());
            q.setInputFormat(node.path("inputFormat").asText(""));
            q.setOutputFormat(node.path("outputFormat").asText(""));
            q.setConstraints(node.path("constraints").asText(""));
            q.setSampleInput(node.path("sampleInput").asText(""));
            q.setSampleOutput(node.path("sampleOutput").asText(""));
            q.setSource("GEMINI");

            List<Question.TestCase> testCases = new ArrayList<>();
            if (node.has("testCases") && node.path("testCases").isArray()) {
                for (JsonNode tc : node.path("testCases")) {
                    testCases.add(new Question.TestCase(tc.path("input").asText(""), tc.path("expectedOutput").asText(""), false));
                }
            }
            q.setTestCases(testCases);
            result.add(q);
        }

        if (result.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini did not return any valid questions");
        }
        return result;
    }
}
