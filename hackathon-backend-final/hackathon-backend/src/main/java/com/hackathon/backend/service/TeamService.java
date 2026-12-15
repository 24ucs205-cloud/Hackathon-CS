package com.hackathon.backend.service;

import com.hackathon.backend.exception.ApiException;
import com.hackathon.backend.model.Team;
import com.hackathon.backend.model.User;
import com.hackathon.backend.repository.TeamRepository;
import com.hackathon.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {

    private static final int MAX_TEAM_SIZE = 2;

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public Team createTeam(String teamName) {
        Team team = new Team();
        team.setTeamName(teamName);
        team.setTeamCode(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return teamRepository.save(team);
    }

    public Team getTeam(String id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Team not found"));
    }

    public List<Team> listTeams() {
        return teamRepository.findAll();
    }

    public Team addMember(String teamId, String participantId) {
        Team team = getTeam(teamId);
        if (team.getMemberIds().size() >= MAX_TEAM_SIZE) {
            throw new ApiException(HttpStatus.CONFLICT, "Team already has the maximum of " + MAX_TEAM_SIZE + " members");
        }
        if (team.getMemberIds().contains(participantId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Participant is already on this team");
        }
        User user = userRepository.findById(participantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Participant not found"));

        team.getMemberIds().add(participantId);
        teamRepository.save(team);

        user.setTeamId(team.getId());
        userRepository.save(user);
        return team;
    }

    public Team removeMember(String teamId, String participantId) {
        Team team = getTeam(teamId);
        team.getMemberIds().remove(participantId);
        teamRepository.save(team);

        userRepository.findById(participantId).ifPresent(u -> {
            u.setTeamId(null);
            userRepository.save(u);
        });
        return team;
    }

    public Team updateTeam(String teamId, String newName) {
        Team team = getTeam(teamId);
        if (newName != null && !newName.isBlank()) {
            team.setTeamName(newName);
        }
        return teamRepository.save(team);
    }
}
