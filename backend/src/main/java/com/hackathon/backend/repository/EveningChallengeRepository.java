package com.hackathon.backend.repository;

import com.hackathon.backend.model.EveningChallenge;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EveningChallengeRepository extends JpaRepository<EveningChallenge, String> {
}
