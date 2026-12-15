package com.hackathon.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class JudgeScoreRequest {

    @NotNull
    private Double score;

    private String feedback;

    private String decision = "APPROVED"; // APPROVED / REJECTED
}
