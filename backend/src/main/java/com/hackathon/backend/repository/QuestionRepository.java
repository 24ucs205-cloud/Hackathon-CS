package com.hackathon.backend.repository;

import com.hackathon.backend.model.Question;
import com.hackathon.backend.model.enums.Round;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuestionRepository extends MongoRepository<Question, String> {
    List<Question> findByRound(Round round);
    List<Question> findByRoundAndLanguage(Round round, String language);
}
