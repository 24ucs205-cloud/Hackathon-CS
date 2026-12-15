package com.hackathon.backend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "leaderboard")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardEntry {

    @Id
    private String id;

    private String teamId;

    private String participantId;

    private double score;

    private int rank;

    private int submissionCount;

    private String completionStatus;

    private String round; // MORNING, EVENING, FINAL
}
