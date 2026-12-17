package com.hackathon.backend.repository;

import com.hackathon.backend.model.LeaderboardEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaderboardEntryRepository extends JpaRepository<LeaderboardEntry, String> {
    List<LeaderboardEntry> findByRoundOrderByRankAsc(String round);
}
