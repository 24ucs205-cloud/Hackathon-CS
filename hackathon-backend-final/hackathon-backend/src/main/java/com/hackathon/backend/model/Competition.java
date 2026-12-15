package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.CompetitionStatus;
import com.hackathon.backend.model.enums.Round;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Singleton document (id = "GLOBAL") holding the authoritative competition
 * state. The backend, not the browser, is the source of truth for timing.
 */
@Document(collection = "competitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Competition {

    @Id
    private String id = "GLOBAL";

    private CompetitionStatus status = CompetitionStatus.NOT_STARTED;

    private Round activeRound;

    private Instant startTime;

    private Instant endTime;

    private long durationSeconds;

    private Instant updatedAt = Instant.now();
}
