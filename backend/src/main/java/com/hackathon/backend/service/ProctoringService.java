
package com.hackathon.backend.service;

import com.hackathon.backend.dto.ProctoringEventRequest;
import com.hackathon.backend.model.ProctoringAlert;
import com.hackathon.backend.model.User;
import com.hackathon.backend.model.enums.NotificationType;
import com.hackathon.backend.model.enums.Severity;
import com.hackathon.backend.repository.ProctoringAlertRepository;
import com.hackathon.backend.repository.TeamRepository;
import com.hackathon.backend.websocket.CompetitionBroadcaster;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProctoringService {

    private static final Set<String> HIGH_SEVERITY_EVENTS = Set.of(
            "TAB_SWITCH",
            "FULLSCREEN_EXIT",
            "MULTIPLE_WARNINGS"
    );

    private static final Set<String> MEDIUM_SEVERITY_EVENTS = Set.of(
            "VISIBILITY_CHANGE",
            "CAMERA_UNAVAILABLE",
            "SUSPICIOUS_ACTIVITY",
            "COPY",
            "PASTE"
    );

    private final ProctoringAlertRepository proctoringAlertRepository;
    private final TeamRepository teamRepository;
    private final CompetitionBroadcaster broadcaster;
    private final NotificationService notificationService;

    public ProctoringAlert recordEvent(
            User participant,
            ProctoringEventRequest request) {

        ProctoringAlert alert = new ProctoringAlert();

        alert.setParticipantId(participant.getId());
        alert.setTeamId(participant.getTeamId());
        alert.setEventType(request.getEventType().toUpperCase());

        alert.setSeverity(resolveSeverity(request));

        alert.setMessage(
                request.getMessage() != null
                        ? request.getMessage()
                        : defaultMessage(request.getEventType())
        );

        alert.setMetadata(request.getMetadata());

        alert = proctoringAlertRepository.save(alert);

        // Live alert to Admin / Judge dashboards.
        // LinkedHashMap (not Map.of): Map.of throws NullPointerException when any
        // value is null, which made the alert request fail with HTTP 500.
        Map<String, Object> livePayload = new java.util.LinkedHashMap<>();

        livePayload.put("id", alert.getId());
        livePayload.put("participantId", alert.getParticipantId());
        livePayload.put(
                "participantName",
                participant.getName() != null ? participant.getName() : "Unknown"
        );
        livePayload.put(
                "teamId",
                participant.getTeamId() != null ? participant.getTeamId() : ""
        );
        livePayload.put("teamName", getTeamName(participant.getTeamId()));
        livePayload.put("eventType", alert.getEventType());
        livePayload.put("severity", alert.getSeverity().name());
        livePayload.put("message", alert.getMessage());
        livePayload.put("timestamp", alert.getTimestamp().toString());

        broadcaster.broadcastAlert(livePayload);

        if (alert.getSeverity() == Severity.HIGH) {
            try {
                notificationService.notify(
                        null,
                        "ADMIN",
                        NotificationType.SUSPICIOUS_ACTIVITY,
                        "High-severity proctoring alert for "
                                + participant.getName()
                                + ": "
                                + alert.getMessage()
                );
            } catch (Exception e) {
                // The alert is already saved and broadcast; never fail the request
                System.err.println("Notification failed: " + e.getMessage());
            }
        }

        return alert;
    }

    private Severity resolveSeverity(ProctoringEventRequest request) {

        if (request.getSeverity() != null) {
            try {
                return Severity.valueOf(
                        request.getSeverity().toUpperCase()
                );
            } catch (IllegalArgumentException ignored) {
                // Use default severity
            }
        }

        String type = request.getEventType().toUpperCase();

        if (HIGH_SEVERITY_EVENTS.contains(type)) {
            return Severity.HIGH;
        }

        if (MEDIUM_SEVERITY_EVENTS.contains(type)) {
            return Severity.MEDIUM;
        }

        return Severity.LOW;
    }

    private String defaultMessage(String eventType) {

        return switch (eventType.toUpperCase()) {
            case "TAB_SWITCH" ->
                    "Participant switched browser tab.";
            case "VISIBILITY_CHANGE" ->
                    "Competition window lost focus.";
            case "FULLSCREEN_EXIT" ->
                    "Participant exited fullscreen mode.";
            case "CAMERA_UNAVAILABLE" ->
                    "Camera feed became unavailable.";
            case "FACE_NOT_DETECTED" ->
                    "Face not detected in camera frame (signal only, not conclusive).";
            case "HEAD_MOVEMENT" ->
                    "Repeated head movement detected (signal only, not conclusive).";
            case "MULTIPLE_WARNINGS" ->
                    "Participant has accumulated multiple proctoring warnings.";
            default ->
                    "Suspicious activity signal detected.";
        };
    }

    private String getTeamName(String teamId) {

        if (teamId == null || teamId.isBlank()) {
            return "No Team";
        }

        return teamRepository.findById(teamId)
                .map(team -> team.getTeamName())
                .orElse("Unknown Team");
    }

    public List<ProctoringAlert> allAlerts() {
        return proctoringAlertRepository
                .findAllByOrderByTimestampDesc();
    }

    public List<ProctoringAlert> forParticipant(String participantId) {
        return proctoringAlertRepository
                .findByParticipantId(participantId);
    }

    // Permanently delete all proctoring alerts from the database
    public void clearAllAlerts() {
        proctoringAlertRepository.deleteAll();
    }
}
