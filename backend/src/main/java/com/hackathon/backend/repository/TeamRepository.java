package com.hackathon.backend.repository;

import com.hackathon.backend.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, String> {
    Optional<Team> findByTeamCode(String teamCode);
}
