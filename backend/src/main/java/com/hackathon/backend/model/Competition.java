package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.CompetitionStatus;
import com.hackathon.backend.model.enums.Round;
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

/**
 * Singleton document (id = "GLOBAL") holding the authoritative competition
 * state. The backend, not the browser, is the source of truth for timing.
 */
@Entity
@Table(name = "competitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Competition {

    @Id
    private String id = "GLOBAL";

    @Enumerated(EnumType.STRING)
    private CompetitionStatus status = CompetitionStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private Round activeRound;

    private Instant startTime;

    private Instant endTime;

    private long durationSeconds;

    private Instant updatedAt = Instant.now();
}
