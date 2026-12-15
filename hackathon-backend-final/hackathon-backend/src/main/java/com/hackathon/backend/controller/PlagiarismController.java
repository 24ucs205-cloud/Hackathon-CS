package com.hackathon.backend.controller;

import com.hackathon.backend.model.PlagiarismResult;
import com.hackathon.backend.service.PlagiarismService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plagiarism")
@RequiredArgsConstructor
public class PlagiarismController {

    private final PlagiarismService plagiarismService;

    @PostMapping("/analyze/{questionId}")
    public ResponseEntity<List<PlagiarismResult>> analyze(@PathVariable String questionId) {
        return ResponseEntity.ok(plagiarismService.forQuestion(questionId));
    }

    @GetMapping
    public ResponseEntity<List<PlagiarismResult>> all() {
        return ResponseEntity.ok(plagiarismService.listAll());
    }
}
