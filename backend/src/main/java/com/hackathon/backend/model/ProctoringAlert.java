package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.Severity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document(collection = "proctoring_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProctoringAlert {

    @Id
    private String id;

    private String participantId;

    private String teamId;

    private String competitionId = "GLOBAL";

    private String eventType; // TAB_SWITCH, VISIBILITY_CHANGE, FULLSCREEN_EXIT, CAMERA_UNAVAILABLE,
                               // FACE_NOT_DETECTED, HEAD_MOVEMENT, SUSPICIOUS_ACTIVITY, MULTIPLE_WARNINGS

    private Severity severity;

    private String message;

    private Map<String, Object> metadata;

    private Instant timestamp = Instant.now();
}
