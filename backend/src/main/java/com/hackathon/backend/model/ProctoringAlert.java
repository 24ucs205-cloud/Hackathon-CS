package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.Severity;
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
import java.util.Map;

@Entity
@Table(name = "proctoring_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProctoringAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String participantId;

    private String teamId;

    private String competitionId = "GLOBAL";

    private String eventType; // TAB_SWITCH, VISIBILITY_CHANGE, FULLSCREEN_EXIT, CAMERA_UNAVAILABLE,
                               // FACE_NOT_DETECTED, HEAD_MOVEMENT, SUSPICIOUS_ACTIVITY, MULTIPLE_WARNINGS

    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Column(columnDefinition = "text")
    private String message;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    private Instant timestamp = Instant.now();
}
