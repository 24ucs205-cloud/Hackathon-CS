package com.hackathon.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticsResponse {
    private long totalParticipants;
    private long totalTeams;
    private long totalJudges;
    private long activeParticipants;
    private long totalSubmissions;
    private long completedSubmissions;
    private long suspiciousAlerts;
    private double averageScore;
    private String competitionStatus;
}
