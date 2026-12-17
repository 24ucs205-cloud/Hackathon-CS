package com.hackathon.backend.repository;

import com.hackathon.backend.model.Question;
import com.hackathon.backend.model.enums.Round;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, String> {
    List<Question> findByRound(Round round);
    List<Question> findByRoundAndLanguage(Round round, String language);
}
