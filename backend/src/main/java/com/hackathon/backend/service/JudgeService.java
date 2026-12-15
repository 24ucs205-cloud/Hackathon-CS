package com.hackathon.backend.service;

import com.hackathon.backend.dto.JudgeScoreRequest;
import com.hackathon.backend.model.JudgeEvaluation;
import com.hackathon.backend.model.Submission;
import com.hackathon.backend.repository.JudgeEvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JudgeService {

    private final JudgeEvaluationRepository judgeEvaluationRepository;
    private final SubmissionService submissionService;

    public JudgeEvaluation scoreSubmission(String judgeId, String submissionId, JudgeScoreRequest request) {
        Submission submission = submissionService.get(submissionId);

        JudgeEvaluation evaluation = new JudgeEvaluation();
        evaluation.setSubmissionId(submissionId);
        evaluation.setJudgeId(judgeId);
        evaluation.setParticipantId(submission.getParticipantId());
        evaluation.setTeamId(submission.getTeamId());
        evaluation.setScore(request.getScore());
        evaluation.setFeedback(request.getFeedback());
        evaluation.setDecision(request.getDecision() == null ? "APPROVED" : request.getDecision().toUpperCase());

        return judgeEvaluationRepository.save(evaluation);
    }

    public List<JudgeEvaluation> forSubmission(String submissionId) {
        return judgeEvaluationRepository.findBySubmissionId(submissionId);
    }

    public List<JudgeEvaluation> byJudge(String judgeId) {
        return judgeEvaluationRepository.findByJudgeId(judgeId);
    }

    public List<Submission> allSubmissions() {
        return submissionService.listAll();
    }
}
