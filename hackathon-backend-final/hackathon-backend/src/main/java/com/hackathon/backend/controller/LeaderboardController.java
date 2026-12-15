package com.hackathon.backend.controller;

import com.hackathon.backend.model.LeaderboardEntry;
import com.hackathon.backend.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping
    public ResponseEntity<List<LeaderboardEntry>> current() {
        return ResponseEntity.ok(leaderboardService.current());
    }

    @GetMapping("/round/{round}")
    public ResponseEntity<List<LeaderboardEntry>> byRound(@PathVariable String round) {
        return ResponseEntity.ok(leaderboardService.forRound(round));
    }

    @GetMapping("/final")
    public ResponseEntity<List<LeaderboardEntry>> finalBoard() {
        return ResponseEntity.ok(leaderboardService.finalLeaderboard());
    }
}
