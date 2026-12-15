package com.hackathon.backend.controller;

import com.hackathon.backend.dto.ProctoringEventRequest;
import com.hackathon.backend.model.ProctoringAlert;
import com.hackathon.backend.security.UserPrincipal;
import com.hackathon.backend.service.ProctoringService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proctoring")
@RequiredArgsConstructor
public class ProctoringController {

    private final ProctoringService proctoringService;

    @PostMapping("/events")
    public ResponseEntity<ProctoringAlert> record(@AuthenticationPrincipal UserPrincipal principal,
                                                    @Valid @RequestBody ProctoringEventRequest request) {
        return ResponseEntity.status(201).body(proctoringService.recordEvent(principal.getUser(), request));
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<ProctoringAlert>> all() {
        return ResponseEntity.ok(proctoringService.allAlerts());
    }

    @GetMapping("/alerts/{participantId}")
    public ResponseEntity<List<ProctoringAlert>> forParticipant(@PathVariable String participantId) {
        return ResponseEntity.ok(proctoringService.forParticipant(participantId));
    }
    @DeleteMapping("/alerts")
public ResponseEntity<Void> clearAllAlerts() {
    proctoringService.clearAllAlerts();
    return ResponseEntity.noContent().build();
}
}
