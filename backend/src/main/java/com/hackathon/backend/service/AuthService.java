package com.hackathon.backend.service;
import com.hackathon.backend.dto.CurrentUserResponse;
import com.hackathon.backend.dto.AuthResponse;
import com.hackathon.backend.dto.LoginRequest;
import com.hackathon.backend.dto.RegisterRequest;
import com.hackathon.backend.exception.ApiException;
import com.hackathon.backend.model.Team;
import com.hackathon.backend.model.User;
import com.hackathon.backend.model.enums.Role;
import com.hackathon.backend.repository.TeamRepository;
import com.hackathon.backend.repository.UserRepository;
import com.hackathon.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // =========================================================
    // REGISTER
    // =========================================================

    public AuthResponse register(RegisterRequest request) {

        // Check Participant 1 email
        if (userRepository.existsByEmail(request.getEmail1())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Participant 1 email already exists"
            );
        }

        // Check Participant 2 email
        if (userRepository.existsByEmail(request.getEmail2())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Participant 2 email already exists"
            );
        }

        // =====================================================
        // CHECK TEAM
        // =====================================================

        Team team = teamRepository.findAll()
                .stream()
                .filter(t ->
                        t.getTeamName() != null &&
                        t.getTeamName().equalsIgnoreCase(
                                request.getTeamName().trim()
                        )
                )
                .findFirst()
                .orElse(null);

        // Maximum 2 members per team
        if (team != null &&
                team.getMemberIds() != null &&
                team.getMemberIds().size() >= 2) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Team '" + team.getTeamName()
                            + "' already has 2 members"
            );
        }

        // =====================================================
        // CREATE TEAM
        // =====================================================

        if (team == null) {

            team = new Team();

            team.setTeamName(
                    request.getTeamName().trim()
            );

            team.setTeamCode(
                    UUID.randomUUID()
                            .toString()
                            .substring(0, 8)
                            .toUpperCase()
            );

            team.setMemberIds(
                    new ArrayList<>()
            );
        }

        // =====================================================
        // PARTICIPANT 1
        // =====================================================

        User participant1 = new User();

        participant1.setName(
                request.getParticipant1()
        );

        participant1.setEmail(
                request.getEmail1()
        );

        // Use registration password
        participant1.setPasswordHash(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        participant1.setRole(
                Role.PARTICIPANT
        );

        participant1 = userRepository.save(
                participant1
        );

        // =====================================================
        // PARTICIPANT 2
        // =====================================================

        User participant2 = new User();

        participant2.setName(
                request.getParticipant2()
        );

        participant2.setEmail(
                request.getEmail2()
        );

        // Use same registration password
        participant2.setPasswordHash(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        participant2.setRole(
                Role.PARTICIPANT
        );

        participant2 = userRepository.save(
                participant2
        );

        // =====================================================
        // ADD MEMBERS TO TEAM
        // =====================================================

        team.getMemberIds().add(
                participant1.getId()
        );

        team.getMemberIds().add(
                participant2.getId()
        );

        team = teamRepository.save(
                team
        );

        // =====================================================
        // LINK TEAM TO PARTICIPANTS
        // =====================================================

        participant1.setTeamId(
                team.getId()
        );

        participant2.setTeamId(
                team.getId()
        );

        participant1 = userRepository.save(
                participant1
        );

        participant2 = userRepository.save(
                participant2
        );

        // =====================================================
        // GENERATE JWT
        // =====================================================

        String token = jwtService.generateToken(
                participant1.getId(),
                participant1.getEmail(),
                participant1.getRole().name()
        );

        // =====================================================
        // RETURN RESPONSE
        // =====================================================

        return new AuthResponse(
                participant1.getId(),
                participant1.getName(),
                participant1.getEmail(),
                participant1.getRole(),
                token,
                participant1.getTeamId()
        );
    }

    // =========================================================
    // LOGIN
    // =========================================================

    public AuthResponse login(LoginRequest request) {

        // Find user using email
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ApiException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password"
                        )
                );

        // Check password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        )) {

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Check account active
        if (!user.isActive()) {

            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Account disabled"
            );
        }

        // Generate JWT
        String token = jwtService.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );

        // Return response
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token,
                user.getTeamId()
        );
    }

    // =========================================================
// CURRENT USER
// =========================================================

public CurrentUserResponse getCurrentUser(String userId) {

    User user = userRepository
            .findById(userId)
            .orElseThrow(() ->
                    new ApiException(
                            HttpStatus.NOT_FOUND,
                            "User not found"
                    )
            );

    String teamName = null;

    if (user.getTeamId() != null) {

        teamName = teamRepository
                .findById(user.getTeamId())
                .map(Team::getTeamName)
                .orElse(null);
    }

    return new CurrentUserResponse(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getRole(),
            user.getTeamId(),
            teamName,
            user.getParticipantId(),
            user.getJudgeId(),
            user.isActive(),
            user.getCreatedAt()
    );
}
}