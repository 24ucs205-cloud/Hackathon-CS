package com.hackathon.backend.dto;

import com.hackathon.backend.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String id;
    private String name;
    private String email;
    private Role role;
    private String token;
    private String teamId;
}
