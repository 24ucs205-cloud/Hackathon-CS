package com.hackathon.backend.controller;

import com.hackathon.backend.model.Evaluation;
import com.hackathon.backend.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping("/{submissionId}")
    public ResponseEntity<Evaluation> evaluate(@PathVariable String submissionId) {
        return ResponseEntity.ok(evaluationService.evaluate(submissionId));
    }

    @GetMapping("/{submissionId}")
    public ResponseEntity<Evaluation> get(@PathVariable String submissionId) {
        return ResponseEntity.ok(evaluationService.get(submissionId));
    }

    @GetMapping
    public ResponseEntity<List<Evaluation>> all() {
        return ResponseEntity.ok(evaluationService.listAll());
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<Evaluation>> forTeam(@PathVariable String teamId) {
        return ResponseEntity.ok(evaluationService.listForTeam(teamId));
    }
}
