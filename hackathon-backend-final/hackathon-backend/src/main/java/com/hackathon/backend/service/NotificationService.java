package com.hackathon.backend.service;

import com.hackathon.backend.model.Notification;
import com.hackathon.backend.model.enums.NotificationType;
import com.hackathon.backend.repository.NotificationRepository;
import com.hackathon.backend.websocket.CompetitionBroadcaster;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CompetitionBroadcaster broadcaster;

    public Notification notify(String recipientId, String recipientRole, NotificationType type, String message) {
        Notification n = new Notification();
        n.setRecipientId(recipientId);
        n.setRecipientRole(recipientRole);
        n.setType(type);
        n.setMessage(message);
        n = notificationRepository.save(n);

        broadcaster.broadcastNotification(Map.of(
                "id", n.getId(),
                "type", n.getType().name(),
                "message", n.getMessage(),
                "recipientRole", recipientRole == null ? "ALL" : recipientRole
        ));
        return n;
    }

    public void notifyAll(NotificationType type, String message) {
        notify(null, "ALL", type, message);
    }

    public List<Notification> forRecipient(String userId, String role) {
        List<Notification> mine = notificationRepository.findByRecipientIdOrRecipientRoleOrderByCreatedAtDesc(userId, role);
        List<Notification> broadcast = notificationRepository.findByRecipientIdOrRecipientRoleOrderByCreatedAtDesc(null, "ALL");
        mine.addAll(broadcast);
        return mine;
    }
}
