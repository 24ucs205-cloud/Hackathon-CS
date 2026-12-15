package com.hackathon.backend.controller;

import com.hackathon.backend.dto.CertificateRequest;
import com.hackathon.backend.model.Certificate;
import com.hackathon.backend.security.UserPrincipal;
import com.hackathon.backend.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    @PostMapping
    public ResponseEntity<Certificate> create(@Valid @RequestBody CertificateRequest request) {
        return ResponseEntity.status(201).body(certificateService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<Certificate>> all() {
        return ResponseEntity.ok(certificateService.listAll());
    }

    @GetMapping("/participant/{participantId}")
    public ResponseEntity<List<Certificate>> forParticipant(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String participantId) {
        boolean isParticipant = principal != null && principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PARTICIPANT"));
        if (isParticipant && !participantId.equals(principal.getId())) {
            throw new AccessDeniedException("You can only access your own certificates.");
        }
        return ResponseEntity.ok(certificateService.forParticipant(participantId));
    }

    @GetMapping("/verify/{code}")
    public ResponseEntity<Certificate> verify(@PathVariable String code) {
        return ResponseEntity.ok(certificateService.verify(code));
    }
}
