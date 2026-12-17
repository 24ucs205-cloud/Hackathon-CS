package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.CertificateStatus;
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

@Entity
@Table(name = "certificates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String participantId;

    private String teamId;

    private String competitionId = "GLOBAL";

    private String certificateType; // PARTICIPATION, WINNER, RUNNER_UP, etc.

    private Instant issueDate = Instant.now();

    private String verificationCode;

    @Enumerated(EnumType.STRING)
    private CertificateStatus status = CertificateStatus.ISSUED;

    private Integer rank;

    private Double score;
}
