
package com.hackathon.backend.controller;

import com.hackathon.backend.dto.CompetitionStatusResponse;
import com.hackathon.backend.service.CompetitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/competition")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;

    // Get current competition status
    @GetMapping("/status")
    public ResponseEntity<CompetitionStatusResponse> status() {

        return ResponseEntity.ok(
                competitionService.getStatus()
        );
    }

    // Start Round I - Admin only
    @PostMapping("/start-round-i")
    public ResponseEntity<CompetitionStatusResponse> startRoundI() {

        return ResponseEntity.ok(
                competitionService.startRoundI()
        );
    }

    // Start Round II - Admin only
    @PostMapping("/start-round-ii")
    public ResponseEntity<CompetitionStatusResponse> startRoundII() {

        return ResponseEntity.ok(
                competitionService.startRoundII()
        );
    }

    // Stop Round I - Admin only
    @PostMapping("/stop-round-i")
    public ResponseEntity<CompetitionStatusResponse> stopRoundI() {

        return ResponseEntity.ok(
                competitionService.stopRoundI()
        );
    }

    // Stop Round II - Admin only
    @PostMapping("/stop-round-ii")
    public ResponseEntity<CompetitionStatusResponse> stopRoundII() {

        return ResponseEntity.ok(
                competitionService.stopRoundII()
        );
    }
}
