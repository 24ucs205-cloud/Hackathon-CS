package com.hackathon.backend.repository;

import com.hackathon.backend.model.JudgeEvaluation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface JudgeEvaluationRepository extends MongoRepository<JudgeEvaluation, String> {
    List<JudgeEvaluation> findBySubmissionId(String submissionId);
    List<JudgeEvaluation> findByJudgeId(String judgeId);
}
