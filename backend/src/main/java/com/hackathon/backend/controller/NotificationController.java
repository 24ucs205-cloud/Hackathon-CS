package com.hackathon.backend.controller;

import com.hackathon.backend.model.Notification;
import com.hackathon.backend.security.UserPrincipal;
import com.hackathon.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<Notification>> mine(@AuthenticationPrincipal UserPrincipal principal) {
        String role = principal.getUser().getRole().name();
        return ResponseEntity.ok(notificationService.forRecipient(principal.getId(), role));
    }
}
