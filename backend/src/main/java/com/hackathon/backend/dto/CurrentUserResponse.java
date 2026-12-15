package com.hackathon.backend.dto;

import com.hackathon.backend.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserResponse {

    private String id;
    private String email;
    private String name;
    private Role role;

    private String teamId;
    private String teamName;

    private String participantId;
    private String judgeId;

    private boolean active;
    private Instant createdAt;
}