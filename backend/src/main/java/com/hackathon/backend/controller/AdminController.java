package com.hackathon.backend.controller;

import com.hackathon.backend.model.Team;
import com.hackathon.backend.model.User;
import com.hackathon.backend.model.enums.Role;
import com.hackathon.backend.repository.TeamRepository;
import com.hackathon.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin APIs for participants, judges, teams and dashboard statistics.
 *
 * Other admin operations such as competition control, questions,
 * evaluation, proctoring, analytics etc. are handled by their
 * respective controllers.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    /**
     * Get all registered participants.
     */
    @GetMapping("/participants")
    public ResponseEntity<List<User>> participants() {

        List<User> participants = userRepository.findAll()
                .stream()
                .filter(user -> Role.PARTICIPANT.equals(user.getRole()))
                .toList();

        return ResponseEntity.ok(participants);
    }

    /**
     * Get all registered judges.
     */
    @GetMapping("/judges")
    public ResponseEntity<List<User>> judges() {

        List<User> judges = userRepository.findAll()
                .stream()
                .filter(user -> Role.JUDGE.equals(user.getRole()))
                .toList();

        return ResponseEntity.ok(judges);
    }

    /**
     * Get all registered teams.
     */
    @GetMapping("/teams")
    public ResponseEntity<List<Team>> teams() {

        return ResponseEntity.ok(teamRepository.findAll());
    }

    /**
     * Admin dashboard statistics.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {

        List<User> users = userRepository.findAll();
        List<Team> teams = teamRepository.findAll();

        long participantCount = users.stream()
                .filter(user -> Role.PARTICIPANT.equals(user.getRole()))
                .count();

        long judgeCount = users.stream()
                .filter(user -> Role.JUDGE.equals(user.getRole()))
                .count();

        long adminCount = users.stream()
                .filter(user -> Role.ADMIN.equals(user.getRole()))
                .count();

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("participants", participantCount);
        response.put("teams", teams.size());
        response.put("judges", judgeCount);
        response.put("admins", adminCount);
        response.put("totalUsers", users.size());

        return ResponseEntity.ok(response);
    }
}