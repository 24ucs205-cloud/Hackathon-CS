package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.Difficulty;
import com.hackathon.backend.model.enums.Round;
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
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Enumerated(EnumType.STRING)
    private Round round;

    private String language;

    private String topic;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(columnDefinition = "text")
    private String inputFormat;

    @Column(columnDefinition = "text")
    private String outputFormat;

    @Column(columnDefinition = "text")
    private String constraints;

    @Column(columnDefinition = "text")
    private String sampleInput;

    @Column(columnDefinition = "text")
    private String sampleOutput;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<TestCase> testCases = new ArrayList<>();

    private String source = "MANUAL"; // MANUAL or GEMINI

    private Instant createdAt = Instant.now();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        private String input;
        private String expectedOutput;
        private boolean hidden = false;
    }
}
