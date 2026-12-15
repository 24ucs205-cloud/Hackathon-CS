
package com.hackathon.backend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "submissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Submission {

    @Id
    private String id;

    private String participantId;
    private String participantName;

    private String teamId;
    private String teamName;

    private String round;
    private String language;

    // ALL for combined Round I submission
    private String level;

    private String question;
    private String code;
    private String output;

    // Store all three levels in one submission
    private List<LevelSubmission> levels;

    private Integer score = 0;
    private String status = "SUBMITTED";

    private Instant submittedAt = Instant.now();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LevelSubmission {

        private String level;
        private String question;
        private String code;
        private String output;
    }
}
