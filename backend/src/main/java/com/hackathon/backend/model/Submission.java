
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
@Table(name = "submissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String participantId;
    private String participantName;

    private String teamId;
    private String teamName;

    private String round;
    private String language;

    // ALL for combined Round I submission
    private String level;

    @Column(columnDefinition = "text")
    private String question;
    @Column(columnDefinition = "text")
    private String code;
    @Column(columnDefinition = "text")
    private String output;

    // Store all three levels in one submission
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<LevelSubmission> levels;

    private Integer score = 0;
    private String status = "SUBMITTED";

    private Instant submittedAt = Instant.now();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LevelSubmission {

        private String level;
        @Column(columnDefinition = "text")
    private String question;
        @Column(columnDefinition = "text")
    private String code;
        @Column(columnDefinition = "text")
    private String output;
    }
}
