package com.hackathon.backend.repository;

import com.hackathon.backend.model.LeaderboardEntry;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LeaderboardEntryRepository extends MongoRepository<LeaderboardEntry, String> {
    List<LeaderboardEntry> findByRoundOrderByRankAsc(String round);
}
