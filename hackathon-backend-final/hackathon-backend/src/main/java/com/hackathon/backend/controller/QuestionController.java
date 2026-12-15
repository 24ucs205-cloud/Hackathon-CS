package com.hackathon.backend.controller;

import com.hackathon.backend.dto.QuestionGenerationRequest;
import com.hackathon.backend.model.Question;
import com.hackathon.backend.model.enums.Round;
import com.hackathon.backend.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping
    public ResponseEntity<List<Question>> list(@RequestParam(defaultValue = "MORNING") String round) {
        return ResponseEntity.ok(questionService.listByRound(Round.valueOf(round.toUpperCase())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Question> get(@PathVariable String id) {
        return ResponseEntity.ok(questionService.get(id));
    }

    @PostMapping
    public ResponseEntity<Question> create(@RequestBody Question question) {
        return ResponseEntity.status(201).body(questionService.createManual(question));
    }

    @PostMapping("/generate")
    public ResponseEntity<List<Question>> generate(@Valid @RequestBody QuestionGenerationRequest request) {
        return ResponseEntity.status(201).body(questionService.generateWithGemini(request));
    }
}
