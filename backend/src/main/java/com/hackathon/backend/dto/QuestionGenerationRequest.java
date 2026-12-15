
package com.hackathon.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuestionGenerationRequest {

    @NotBlank(message = "Round is required")
    private String round;

    @NotBlank(message = "Language is required")
    private String language;

    @NotBlank(message = "Topic is required")
    private String topic;

    @NotBlank(message = "Difficulty is required")
    private String difficulty;

    @NotNull(message = "Number of questions is required")
    @Min(value = 1, message = "At least 1 question is required")
    @Max(value = 10, message = "Maximum 10 questions can be generated")
    private Integer numberOfQuestions;
}
