package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    private String id;

    private String recipientId; // null/"ALL" for broadcast

    private String recipientRole; // ADMIN, JUDGE, PARTICIPANT, ALL

    private NotificationType type;

    private String message;

    private boolean read = false;

    private Instant createdAt = Instant.now();
}
