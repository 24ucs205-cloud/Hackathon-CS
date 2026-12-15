package com.hackathon.backend.controller;

import com.hackathon.backend.dto.AddMemberRequest;
import com.hackathon.backend.dto.TeamRequest;
import com.hackathon.backend.model.Team;
import com.hackathon.backend.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @PostMapping
    public ResponseEntity<Team> create(@Valid @RequestBody TeamRequest request) {
        return ResponseEntity.status(201).body(teamService.createTeam(request.getTeamName()));
    }

    @GetMapping
    public ResponseEntity<List<Team>> list() {
        return ResponseEntity.ok(teamService.listTeams());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Team> get(@PathVariable String id) {
        return ResponseEntity.ok(teamService.getTeam(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Team> update(@PathVariable String id, @RequestBody TeamRequest request) {
        return ResponseEntity.ok(teamService.updateTeam(id, request.getTeamName()));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<Team> addMember(@PathVariable String id, @Valid @RequestBody AddMemberRequest request) {
        return ResponseEntity.ok(teamService.addMember(id, request.getParticipantId()));
    }

    @DeleteMapping("/{id}/members/{participantId}")
    public ResponseEntity<Team> removeMember(@PathVariable String id, @PathVariable String participantId) {
        return ResponseEntity.ok(teamService.removeMember(id, participantId));
    }
}
