package com.hackathon.backend.repository;

import com.hackathon.backend.model.JudgeEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JudgeEvaluationRepository extends JpaRepository<JudgeEvaluation, String> {
    List<JudgeEvaluation> findBySubmissionId(String submissionId);
    List<JudgeEvaluation> findByJudgeId(String judgeId);
}
