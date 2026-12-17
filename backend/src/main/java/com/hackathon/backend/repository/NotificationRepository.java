package com.hackathon.backend.repository;

import com.hackathon.backend.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findByRecipientIdOrRecipientRoleOrderByCreatedAtDesc(String recipientId, String recipientRole);
}
