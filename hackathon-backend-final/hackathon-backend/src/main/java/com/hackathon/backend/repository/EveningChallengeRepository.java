package com.hackathon.backend.repository;

import com.hackathon.backend.model.EveningChallenge;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EveningChallengeRepository extends MongoRepository<EveningChallenge, String> {
}
