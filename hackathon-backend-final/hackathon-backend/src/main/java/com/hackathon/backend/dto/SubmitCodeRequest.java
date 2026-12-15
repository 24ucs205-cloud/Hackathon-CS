package com.hackathon.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubmitCodeRequest {

    @NotBlank
    private String questionId;

    @NotBlank
    private String language;

    @NotBlank
    private String sourceCode;

    private String round = "MORNING";
}
