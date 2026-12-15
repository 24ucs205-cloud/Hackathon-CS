package com.hackathon.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hackathon.backend.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String name;

    @JsonIgnore
    private String passwordHash;

    private Role role;

    private String teamId;      // set for PARTICIPANT
    private String participantId;
    private String judgeId;

    private boolean active = true;

    private Instant createdAt = Instant.now();
}
