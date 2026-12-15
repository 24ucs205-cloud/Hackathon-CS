package com.hackathon.backend.service;

import com.hackathon.backend.model.LeaderboardEntry;
import com.hackathon.backend.model.Submission;
import com.hackathon.backend.repository.LeaderboardEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final LeaderboardEntryRepository leaderboardEntryRepository;
    private final SubmissionService submissionService;

    public List<LeaderboardEntry> computeAndStore(String roundFilter) {

        List<Submission> submissions = submissionService.listAll()
                .stream()
                .filter(s ->
                        roundFilter == null
                                || roundFilter.equalsIgnoreCase("FINAL")
                                || (s.getRound() != null
                                && s.getRound().equalsIgnoreCase(roundFilter))
                )
                .filter(s ->
                        s.getTeamId() != null
                                && s.getScore() != null
                )
                .toList();

        Map<String, List<Submission>> byTeam =
                submissions.stream()
                        .collect(Collectors.groupingBy(
                                Submission::getTeamId
                        ));

        List<LeaderboardEntry> entries =
                byTeam.entrySet()
                        .stream()
                        .map(e -> {

                            String teamId = e.getKey();
                            List<Submission> teamSubs = e.getValue();

                            double totalScore = teamSubs.stream()
                                    .mapToDouble(s ->
                                            s.getScore() != null
                                                    ? s.getScore()
                                                    : 0
                                    )
                                    .sum();

                            LeaderboardEntry entry =
                                    new LeaderboardEntry();

                            entry.setTeamId(teamId);

                            entry.setScore(
                                    Math.round(totalScore * 100.0) / 100.0
                            );

                            entry.setSubmissionCount(
                                    teamSubs.size()
                            );

                            entry.setCompletionStatus(
                                    teamSubs.size() > 0
                                            ? "SUBMITTED"
                                            : "NONE"
                            );

                            entry.setRound(
                                    roundFilter == null
                                            ? "OVERALL"
                                            : roundFilter.toUpperCase()
                            );

                            return entry;
                        })
                        .sorted(
                                Comparator.comparingDouble(
                                        LeaderboardEntry::getScore
                                ).reversed()
                        )
                        .collect(Collectors.toList());

        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }

        String round =
                roundFilter == null
                        ? "OVERALL"
                        : roundFilter.toUpperCase();

        leaderboardEntryRepository.deleteAll(
                leaderboardEntryRepository
                        .findByRoundOrderByRankAsc(round)
        );

        return leaderboardEntryRepository.saveAll(entries);
    }

    public List<LeaderboardEntry> current() {
        return computeAndStore(null);
    }

    public List<LeaderboardEntry> forRound(String round) {
        return computeAndStore(round);
    }

    public List<LeaderboardEntry> finalLeaderboard() {
        return computeAndStore("FINAL");
    }
}