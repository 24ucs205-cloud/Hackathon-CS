package com.hackathon.backend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "plagiarism_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlagiarismResult {

    @Id
    private String id;

    private String submissionIdA;

    private String submissionIdB;

    private String participantIdA;

    private String participantIdB;

    private String teamIdA;

    private String teamIdB;

    private double similarityPercentage;

    private List<String> matchedSections;

    private String status; // "Potential similarity detected." or "No significant similarity."

    private Instant createdAt = Instant.now();
}
