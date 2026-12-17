package com.hackathon.backend.repository;

import com.hackathon.backend.model.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EvaluationRepository extends JpaRepository<Evaluation, String> {
    Optional<Evaluation> findBySubmissionId(String submissionId);
    List<Evaluation> findByTeamId(String teamId);
}
