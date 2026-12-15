package com.hackathon.backend.service;

import com.hackathon.backend.exception.ApiException;
import com.hackathon.backend.model.Evaluation;
import com.hackathon.backend.model.Submission;
import com.hackathon.backend.model.enums.NotificationType;
import com.hackathon.backend.repository.EvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Evaluation service compatible with the current Submission model.
 *
 * Current Submission model stores:
 * - code
 * - output
 * - score
 * - status
 *
 * It does not currently store test-case counts or execution status.
 */
@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final SubmissionService submissionService;
    private final NotificationService notificationService;

    // =========================================================
    // EVALUATE SUBMISSION
    // =========================================================

    public Evaluation evaluate(String submissionId) {

        Submission submission =
                submissionService.get(submissionId);

        if (submission == null) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "Submission not found"
            );
        }

        Evaluation evaluation =
                evaluationRepository
                        .findBySubmissionId(submissionId)
                        .orElseGet(Evaluation::new);

        evaluation.setSubmissionId(submissionId);
        evaluation.setParticipantId(
                submission.getParticipantId()
        );
        evaluation.setTeamId(
                submission.getTeamId()
        );

        // Current Submission.score is Integer.
        if (submission.getScore() != null) {
            evaluation.setScore(
                    submission.getScore().doubleValue()
            );
        } else {
            evaluation.setScore(0.0);
        }

        // =====================================================
        // CURRENT SUBMISSION STATUS
        // =====================================================

        String status = submission.getStatus();

        if (status == null || status.isBlank()) {

            evaluation.setStatus("UNAVAILABLE");

            evaluation.setCorrectness(
                    "Submission status is not available"
            );

            evaluation.setFeedback(
                    "This submission has not been evaluated yet."
            );

        } else if ("SUBMITTED".equalsIgnoreCase(status)) {

            evaluation.setStatus("COMPLETED");

            evaluation.setCorrectness(
                    "Submission received successfully"
            );

            evaluation.setCodeQuality(
                    estimateQuality(submission.getCode())
            );

            evaluation.setEfficiency(
                    "Execution result is available from the submission"
            );

            evaluation.setFeedback(
                    buildFeedback(submission)
            );

        } else if ("EXECUTED".equalsIgnoreCase(status)) {

            evaluation.setStatus("COMPLETED");

            evaluation.setCorrectness(
                    "Execution completed"
            );

            evaluation.setCodeQuality(
                    estimateQuality(submission.getCode())
            );

            evaluation.setEfficiency(
                    "Execution completed successfully"
            );

            evaluation.setFeedback(
                    buildFeedback(submission)
            );

        } else if ("EVALUATED".equalsIgnoreCase(status)) {

            evaluation.setStatus("COMPLETED");

            evaluation.setCorrectness(
                    "Submission evaluated successfully"
            );

            evaluation.setCodeQuality(
                    estimateQuality(submission.getCode())
            );

            evaluation.setEfficiency(
                    "Submission evaluation completed"
            );

            evaluation.setFeedback(
                    buildFeedback(submission)
            );

        } else if ("JUDGED".equalsIgnoreCase(status)) {

            evaluation.setStatus("COMPLETED");

            evaluation.setCorrectness(
                    "Submission judged successfully"
            );

            evaluation.setCodeQuality(
                    estimateQuality(submission.getCode())
            );

            evaluation.setEfficiency(
                    "Judge evaluation completed"
            );

            evaluation.setFeedback(
                    buildFeedback(submission)
            );

        } else {

            evaluation.setStatus("COMPLETED");

            evaluation.setCorrectness(
                    "Submission status: " + status
            );

            evaluation.setCodeQuality(
                    estimateQuality(submission.getCode())
            );

            evaluation.setEfficiency(
                    "Submission processed successfully"
            );

            evaluation.setFeedback(
                    buildFeedback(submission)
            );
        }

        // =====================================================
        // SAVE EVALUATION
        // =====================================================

        evaluation =
                evaluationRepository.save(evaluation);

        // =====================================================
        // NOTIFY PARTICIPANT
        // =====================================================

        if (submission.getParticipantId() != null) {

            notificationService.notify(
                    submission.getParticipantId(),
                    "PARTICIPANT",
                    NotificationType.EVALUATION_COMPLETED,
                    "Your submission has been evaluated: "
                            + evaluation.getCorrectness()
            );
        }

        return evaluation;
    }

    // =========================================================
    // CODE QUALITY
    // =========================================================

    private String estimateQuality(String code) {

        if (code == null || code.isBlank()) {
            return "N/A";
        }

        int lines =
                code.split("\\R").length;

        boolean hasComments =
                code.contains("//")
                        || code.contains("/*")
                        || code.contains("#");

        return "Lines: "
                + lines
                + (hasComments
                ? ", includes comments"
                : ", no comments detected");
    }

    // =========================================================
    // FEEDBACK
    // =========================================================

    private String buildFeedback(Submission submission) {

        Integer score =
                submission.getScore();

        if (score == null) {
            return "Submission received. Score is pending.";
        }

        if (score >= 80) {
            return "Strong submission with a high score.";
        }

        if (score >= 50) {
            return "Good submission. Some improvements may be possible.";
        }

        if (score > 0) {
            return "Submission received. Review the problem requirements and improve the solution.";
        }

        return "Submission received. Evaluation or judge review is required.";
    }

    // =========================================================
    // GET EVALUATION
    // =========================================================

    public Evaluation get(String submissionId) {

        return evaluationRepository
                .findBySubmissionId(submissionId)
                .orElseThrow(() ->
                        new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No evaluation found for this submission"
                        )
                );
    }

    // =========================================================
    // TEAM EVALUATIONS
    // =========================================================

    public List<Evaluation> listForTeam(String teamId) {

        return evaluationRepository
                .findByTeamId(teamId);
    }

    // =========================================================
    // ALL EVALUATIONS
    // =========================================================

    public List<Evaluation> listAll() {

        return evaluationRepository.findAll();
    }
}