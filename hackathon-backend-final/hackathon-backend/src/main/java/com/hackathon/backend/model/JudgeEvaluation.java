package com.hackathon.backend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "judge_evaluations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JudgeEvaluation {

    @Id
    private String id;

    private String submissionId;

    private String judgeId;

    private String participantId;

    private String teamId;

    private Double score;

    private String feedback;

    private String decision = "PENDING"; // PENDING, APPROVED, REJECTED

    private Instant createdAt = Instant.now();
}
