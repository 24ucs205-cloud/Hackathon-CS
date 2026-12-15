package com.hackathon.backend.repository;

import com.hackathon.backend.model.Team;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TeamRepository extends MongoRepository<Team, String> {
    Optional<Team> findByTeamCode(String teamCode);
}
