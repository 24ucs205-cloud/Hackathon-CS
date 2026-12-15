package com.hackathon.backend.service;

import com.hackathon.backend.dto.AnalyticsResponse;
import com.hackathon.backend.model.enums.Role;
import com.hackathon.backend.repository.ProctoringAlertRepository;
import com.hackathon.backend.repository.SubmissionRepository;
import com.hackathon.backend.repository.TeamRepository;
import com.hackathon.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final SubmissionRepository submissionRepository;
    private final ProctoringAlertRepository proctoringAlertRepository;
    private final CompetitionService competitionService;

    public AnalyticsResponse computeAnalytics() {

        // =====================================================
        // PARTICIPANTS
        // =====================================================

        long totalParticipants =
                userRepository.findAll()
                        .stream()
                        .filter(u ->
                                u.getRole() == Role.PARTICIPANT)
                        .count();

        // =====================================================
        // JUDGES
        // =====================================================

        long totalJudges =
                userRepository.findAll()
                        .stream()
                        .filter(u ->
                                u.getRole() == Role.JUDGE)
                        .count();

        // =====================================================
        // TEAMS
        // =====================================================

        long totalTeams =
                teamRepository.count();

        // =====================================================
        // SUBMISSIONS
        // =====================================================

        var submissions =
                submissionRepository.findAll();

        long totalSubmissions =
                submissions.size();

        // =====================================================
        // COMPLETED SUBMISSIONS
        // =====================================================
        // Submission.status is String in current model.
        // Therefore compare with String values.

        long completedSubmissions =
                submissions.stream()
                        .filter(s -> {

                            String status =
                                    s.getStatus();

                            return "EXECUTED".equalsIgnoreCase(status)
                                    || "EVALUATED".equalsIgnoreCase(status)
                                    || "JUDGED".equalsIgnoreCase(status)
                                    || "SUBMITTED".equalsIgnoreCase(status);

                        })
                        .count();

        // =====================================================
        // ACTIVE PARTICIPANTS
        // =====================================================

        long activeParticipants =
                submissions.stream()
                        .map(s -> s.getParticipantId())
                        .filter(id -> id != null && !id.isBlank())
                        .distinct()
                        .count();

        // =====================================================
        // AVERAGE SCORE
        // =====================================================

        double averageScore =
                submissions.stream()
                        .filter(s -> s.getScore() != null)
                        .mapToDouble(s -> s.getScore())
                        .average()
                        .orElse(0.0);

        // =====================================================
        // PROCTORING ALERTS
        // =====================================================

        long suspiciousAlerts =
                proctoringAlertRepository
                        .findAll()
                        .size();

        // =====================================================
        // COMPETITION STATUS
        // =====================================================

        String competitionStatus =
                competitionService
                        .getStatus()
                        .getStatus()
                        .name();

        // =====================================================
        // RESPONSE
        // =====================================================

        return new AnalyticsResponse(
                totalParticipants,
                totalTeams,
                totalJudges,
                activeParticipants,
                totalSubmissions,
                completedSubmissions,
                suspiciousAlerts,
                Math.round(averageScore * 100.0) / 100.0,
                competitionStatus
        );
    }
}