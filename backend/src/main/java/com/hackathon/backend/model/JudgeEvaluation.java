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

@Entity
@Table(name = "judge_evaluations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JudgeEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String submissionId;

    private String judgeId;

    private String participantId;

    private String teamId;

    private Double score;

    @Column(columnDefinition = "text")
    private String feedback;

    private String decision = "PENDING"; // PENDING, APPROVED, REJECTED

    private Instant createdAt = Instant.now();
}
