package com.hackathon.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CertificateRequest {

    @NotBlank
    private String participantId;

    private String certificateType = "PARTICIPATION";

    private Integer rank;

    private Double score;
}
