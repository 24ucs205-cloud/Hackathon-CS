package com.hackathon.backend.repository;

import com.hackathon.backend.model.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findByRecipientIdOrRecipientRoleOrderByCreatedAtDesc(String recipientId, String recipientRole);
}
