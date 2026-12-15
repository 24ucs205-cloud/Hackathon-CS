
package com.hackathon.backend.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CompetitionBroadcaster {

    private final SimpMessagingTemplate messagingTemplate;

    // =========================================================
    // COMPETITION STATUS
    // =========================================================

    public void broadcastCompetitionState(
            Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/competition",
                payload
        );
    }

    // =========================================================
    // COMPETITION STOPPED
    // =========================================================

    public void broadcastStopped() {
        broadcastStopped(null);
    }

    public void broadcastStopped(String round) {

        Map<String, Object> payload = new LinkedHashMap<>();

        payload.put("type", "COMPETITION_STOPPED");
        payload.put("status", "STOPPED");
        payload.put("round", round);
        payload.put("activeRound", null);
        payload.put("remainingSeconds", 0);

        messagingTemplate.convertAndSend(
                "/topic/competition",
                payload
        );
    }

    // =========================================================
    // PROCTORING ALERTS
    // =========================================================

    public void broadcastAlert(
            Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/alerts",
                payload
        );
    }

    // =========================================================
    // NOTIFICATIONS
    // =========================================================

    public void broadcastNotification(
            Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/notifications",
                payload
        );
    }

    // =========================================================
    // PARTICIPANT SUBMISSIONS
    // =========================================================

    public void broadcastSubmission(
            Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/submissions",
                payload
        );
    }
}
