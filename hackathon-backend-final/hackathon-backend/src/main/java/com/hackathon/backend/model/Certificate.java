package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.CertificateStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "certificates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Certificate {

    @Id
    private String id;

    private String participantId;

    private String teamId;

    private String competitionId = "GLOBAL";

    private String certificateType; // PARTICIPATION, WINNER, RUNNER_UP, etc.

    private Instant issueDate = Instant.now();

    private String verificationCode;

    private CertificateStatus status = CertificateStatus.ISSUED;

    private Integer rank;

    private Double score;
}
