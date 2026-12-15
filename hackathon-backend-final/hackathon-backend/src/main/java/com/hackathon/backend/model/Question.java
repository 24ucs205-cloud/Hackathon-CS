package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.Difficulty;
import com.hackathon.backend.model.enums.Round;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    @Id
    private String id;

    private Round round;

    private String language;

    private String topic;

    private Difficulty difficulty;

    private String title;

    private String description;

    private String inputFormat;

    private String outputFormat;

    private String constraints;

    private String sampleInput;

    private String sampleOutput;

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
