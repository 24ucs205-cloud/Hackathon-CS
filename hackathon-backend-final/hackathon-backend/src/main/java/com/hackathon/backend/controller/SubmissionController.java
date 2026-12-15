
package com.hackathon.backend.controller;

import com.hackathon.backend.model.Submission;
import com.hackathon.backend.service.SubmissionService;
import com.hackathon.backend.service.CodeExecutionService;
import com.hackathon.backend.service.CompetitionService;
import com.hackathon.backend.model.enums.Round;
import com.hackathon.backend.security.UserPrincipal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
@Slf4j
public class SubmissionController {

    private final SubmissionService submissionService;
    private final CodeExecutionService codeExecutionService;
    private final CompetitionService competitionService;

    // RUN CODE
    @PostMapping("/run")
    @PreAuthorize("hasAnyRole('PARTICIPANT', 'JUDGE', 'ADMIN')")
    public ResponseEntity<?> runCode(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody(required = false) Map<String, String> request) {

        if (request == null) {
            return ResponseEntity.badRequest().body(
                    Map.of(
                            "status", "ERROR",
                            "output", "",
                            "errorOutput", "Request body is required."
                    )
            );
        }

        // Participants can run code only while Round 1 is active
        if (principal != null
                && principal.getAuthorities().stream().anyMatch(
                        a -> a.getAuthority().equals("ROLE_PARTICIPANT"))) {

            try {
                competitionService.assertRoundActive(Round.ROUND_I);
            } catch (IllegalStateException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                        Map.of(
                                "status", "ERROR",
                                "output", "",
                                "errorOutput", e.getMessage()
                        )
                );
            }
        }

        String language = request.get("language");
        String code = request.get("code");
        String input = request.getOrDefault("input", "");

        if (language == null || language.isBlank()
                || code == null || code.isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "status", "ERROR",
                            "output", "",
                            "errorOutput", "Language and code are required."
                    )
            );
        }

        CodeExecutionService.RunResult result =
                codeExecutionService.runCodeForParticipant(
                        language, code, input
                );

        return ResponseEntity.ok(result);
    }

    // PARTICIPANT SUBMIT
    @PostMapping
    @PreAuthorize("hasRole('PARTICIPANT')")
    public ResponseEntity<?> submit(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody(required = false) Submission submission) {

        try {

            if (submission == null) {
                return ResponseEntity.badRequest().body(
                        Map.of(
                                "status", "ERROR",
                                "message", "Submission data is required."
                        )
                );
            }

            // Always use the logged-in user (JWT), never the id sent by the browser
            if (principal != null) {
                submission.setParticipantId(principal.getId());
            }

            Submission saved =
                    submissionService.submit(submission);

            return ResponseEntity.ok(saved);

        } catch (IllegalStateException e) {

            // Round not active (not started / already stopped)
            log.warn("Submission rejected: {}", e.getMessage());

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of(
                            "status", "ERROR",
                            "message", e.getMessage()
                    )
            );

        } catch (IllegalArgumentException e) {

            log.warn("Submission validation failed: {}", e.getMessage());

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "status", "ERROR",
                            "message", e.getMessage()
                    )
            );

        } catch (Exception e) {

            log.error("Unexpected submission failure", e);

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR
            ).body(
                    Map.of(
                            "status", "ERROR",
                            "message", "Submission failed. Please check backend logs."
                    )
            );
        }
    }

    // GET ALL SUBMISSIONS
    @GetMapping
    @PreAuthorize("hasAnyRole('JUDGE', 'ADMIN')")
    public ResponseEntity<List<Submission>> getAllSubmissions() {

        return ResponseEntity.ok(
                submissionService.getAllSubmissions()
        );
    }

    // GET PARTICIPANT SUBMISSIONS
    @GetMapping("/participant/{participantId}")
    @PreAuthorize("hasAnyRole('PARTICIPANT', 'JUDGE', 'ADMIN')")
    public ResponseEntity<List<Submission>> getParticipantSubmissions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String participantId) {

        if (isParticipant(principal)
                && !participantId.equals(principal.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only access your own submissions."
            );
        }

        return ResponseEntity.ok(
                submissionService.getParticipantSubmissions(participantId)
        );
    }

    // GET TEAM SUBMISSIONS
    @GetMapping("/team/{teamId}")
    @PreAuthorize("hasAnyRole('PARTICIPANT', 'JUDGE', 'ADMIN')")
    public ResponseEntity<List<Submission>> getTeamSubmissions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String teamId) {

        if (isParticipant(principal)
                && !teamId.equals(principal.getUser().getTeamId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only access your own team's submissions."
            );
        }

        return ResponseEntity.ok(
                submissionService.getTeamSubmissions(teamId)
        );
    }

    private boolean isParticipant(UserPrincipal principal) {
        return principal != null
                && principal.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_PARTICIPANT"));
    }

    // GET ROUND SUBMISSIONS
    @GetMapping("/round/{round}")
    @PreAuthorize("hasAnyRole('JUDGE', 'ADMIN')")
    public ResponseEntity<List<Submission>> getRoundSubmissions(
            @PathVariable String round) {

        return ResponseEntity.ok(
                submissionService.getRoundSubmissions(round)
        );
    }

    // GET SINGLE SUBMISSION
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('JUDGE', 'ADMIN')")
    public ResponseEntity<Submission> getSubmission(
            @PathVariable String id) {

        return ResponseEntity.ok(
                submissionService.getSubmissionById(id)
        );
    }

    // JUDGE UPDATE SCORE
    @PutMapping("/{id}/score")
    @PreAuthorize("hasAnyRole('JUDGE', 'ADMIN')")
    public ResponseEntity<Submission> updateScore(
            @PathVariable String id,
            @RequestParam Integer score) {

        return ResponseEntity.ok(
                submissionService.updateScore(id, score)
        );
    }
}
