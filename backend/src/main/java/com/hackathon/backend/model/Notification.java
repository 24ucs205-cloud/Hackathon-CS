package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.NotificationType;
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
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String recipientId; // null/"ALL" for broadcast

    private String recipientRole; // ADMIN, JUDGE, PARTICIPANT, ALL

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Column(columnDefinition = "text")
    private String message;

    private boolean read = false;

    private Instant createdAt = Instant.now();
}
