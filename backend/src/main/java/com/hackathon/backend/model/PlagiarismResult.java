package com.hackathon.backend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Column;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "plagiarism_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlagiarismResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String submissionIdA;

    private String submissionIdB;

    private String participantIdA;

    private String participantIdB;

    private String teamIdA;

    private String teamIdB;

    private double similarityPercentage;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> matchedSections;

    private String status; // "Potential similarity detected." or "No significant similarity."

    private Instant createdAt = Instant.now();
}
