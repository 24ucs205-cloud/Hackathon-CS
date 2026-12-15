package com.hackathon.backend.dto;

import com.hackathon.backend.model.enums.CompetitionStatus;
import com.hackathon.backend.model.enums.Round;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompetitionStatusResponse {
    private CompetitionStatus status;
    private Round activeRound;
    private Instant startTime;
    private Instant endTime;
    private long remainingSeconds;
}
