package com.hackathon.backend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * AI / automated evaluation of a submission (correctness, quality, efficiency).
 */
@Document(collection = "evaluations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Evaluation {

    @Id
    private String id;

    private String submissionId;

    private String participantId;

    private String teamId;

    private Double score;

    private String correctness;

    private String codeQuality;

    private String efficiency;

    private String feedback;

    private String improvedCode;

    private Integer rank;

    private String status = "PENDING"; // PENDING, COMPLETED, UNAVAILABLE

    private Instant createdAt = Instant.now();
}
