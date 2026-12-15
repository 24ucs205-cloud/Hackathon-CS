package com.hackathon.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class ProctoringEventRequest {

    @NotBlank
    private String eventType;

    private String severity; // optional override; backend computes a default if absent

    private String message;

    private Map<String, Object> metadata;
}
