package com.hackathon.backend.service;

import com.hackathon.backend.dto.QuestionGenerationRequest;
import com.hackathon.backend.exception.ApiException;
import com.hackathon.backend.model.Question;
import com.hackathon.backend.model.enums.Round;
import com.hackathon.backend.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final GeminiService geminiService;

    public List<Question> listByRound(Round round) {
        return questionRepository.findByRound(round);
    }

    public Question get(String id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found"));
    }

    public Question createManual(Question question) {
        question.setSource("MANUAL");
        return questionRepository.save(question);
    }

    /** Calls Gemini, validates the structured response, and persists only valid questions. */
    public List<Question> generateWithGemini(QuestionGenerationRequest request) {
        List<Question> generated = geminiService.generateQuestions(request);
        return questionRepository.saveAll(generated);
    }
}
