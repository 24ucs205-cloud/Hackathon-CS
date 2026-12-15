package com.hackathon.backend.controller;

import com.hackathon.backend.dto.JudgeScoreRequest;
import com.hackathon.backend.model.JudgeEvaluation;
import com.hackathon.backend.model.Submission;
import com.hackathon.backend.security.UserPrincipal;
import com.hackathon.backend.service.JudgeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/judge")
@RequiredArgsConstructor
public class JudgeController {

    private final JudgeService judgeService;

    @GetMapping("/submissions")
    public ResponseEntity<List<Submission>> submissions() {
        return ResponseEntity.ok(judgeService.allSubmissions());
    }

    @PostMapping("/submissions/{id}/score")
    public ResponseEntity<JudgeEvaluation> score(@AuthenticationPrincipal UserPrincipal principal,
                                                  @PathVariable String id,
                                                  @Valid @RequestBody JudgeScoreRequest request) {
        return ResponseEntity.status(201).body(judgeService.scoreSubmission(principal.getId(), id, request));
    }

    @GetMapping("/submissions/{id}/scores")
    public ResponseEntity<List<JudgeEvaluation>> scoresForSubmission(@PathVariable String id) {
        return ResponseEntity.ok(judgeService.forSubmission(id));
    }
}
