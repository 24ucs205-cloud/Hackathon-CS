
package com.hackathon.backend.service;

import com.hackathon.backend.model.Submission;
import com.hackathon.backend.model.Submission.LevelSubmission;
import com.hackathon.backend.model.User;
import com.hackathon.backend.model.enums.Round;
import com.hackathon.backend.model.Team;

import com.hackathon.backend.repository.SubmissionRepository;
import com.hackathon.backend.repository.UserRepository;
import com.hackathon.backend.repository.TeamRepository;

import com.hackathon.backend.websocket.CompetitionBroadcaster;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final CompetitionBroadcaster broadcaster;
    private final CompetitionService competitionService;

    // SAVE SUBMISSION
    public Submission submit(Submission submission) {

        if (submission == null) {
            throw new IllegalArgumentException(
                    "Submission data is required."
            );
        }

        if (isBlank(submission.getParticipantId())) {
            throw new IllegalArgumentException(
                    "Participant ID is required."
            );
        }

        if (isBlank(submission.getRound())) {
            throw new IllegalArgumentException(
                    "Round is required."
            );
        }

        if (isBlank(submission.getCode())) {
            throw new IllegalArgumentException(
                    "Code is required."
            );
        }

        String round =
                submission.getRound().trim().toUpperCase();

        if (!round.equals("ROUND_I")
                && !round.equals("ROUND_II")) {

            throw new IllegalArgumentException(
                    "Invalid competition round."
            );
        }

        // BACKEND DECIDES ACCESS: the admin must have started this round
        competitionService.assertRoundActive(Round.valueOf(round));

        submission.setRound(round);

        String level =
                submission.getLevel() == null
                        ? ""
                        : submission.getLevel().trim();

        // ROUND I - ONE LEVEL (0 / 1 / 2) PER SUBMISSION
        if ("ROUND_I".equals(round)) {

            if (isBlank(submission.getLanguage())) {
                throw new IllegalArgumentException(
                        "Programming language is required."
                );
            }

            String language = submission.getLanguage().trim();

            if (!language.equals("C")
                    && !language.equals("C++")
                    && !language.equals("Java")) {

                throw new IllegalArgumentException(
                        "Language must be C, C++ or Java."
                );
            }

            if (!level.equals("0")
                    && !level.equals("1")
                    && !level.equals("2")) {

                throw new IllegalArgumentException(
                        "Level must be 0, 1 or 2."
                );
            }

            submission.setLanguage(language);
            submission.setLevel(level);

            submission.setLevels(List.of(
                    new LevelSubmission(
                            level,
                            submission.getQuestion(),
                            submission.getCode(),
                            submission.getOutput()
                    )
            ));
        }

        // ROUND II - ONE CHALLENGE (easy / medium / hard) PER SUBMISSION
        if ("ROUND_II".equals(round)) {

            level = level.toLowerCase();

            if (!level.equals("easy")
                    && !level.equals("medium")
                    && !level.equals("hard")) {

                throw new IllegalArgumentException(
                        "Challenge must be easy, medium or hard."
                );
            }

            submission.setLanguage("HTML/CSS/JavaScript");
            submission.setLevel(level);

            submission.setLevels(List.of(
                    new LevelSubmission(
                            level,
                            submission.getQuestion(),
                            submission.getCode(),
                            submission.getOutput()
                    )
            ));
        }

        // VERIFY PARTICIPANT USING MONGODB USER ID
        String requestedParticipantId =
                submission.getParticipantId().trim();

        User user = userRepository
                .findById(requestedParticipantId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Participant not found. Please login again."
                        )
                );

        // Store the actual database User ID
        submission.setParticipantId(user.getId());

        if (!isBlank(user.getName())) {
            submission.setParticipantName(user.getName());
        }

        // TEAM DETAILS - USE DATABASE DATA
        submission.setTeamId(null);
        submission.setTeamName(null);

        String teamId = user.getTeamId();

        if (!isBlank(teamId)) {

            Team team = teamRepository
                    .findById(teamId)
                    .orElse(null);

            if (team != null) {
                submission.setTeamId(team.getId());
                submission.setTeamName(team.getTeamName());
            }
        }

        // ONE DOCUMENT PER PARTICIPANT + ROUND + LEVEL
        // (re-submitting a level updates it instead of creating a duplicate)
        List<Submission> sameRound =
                submissionRepository.findByParticipantIdAndRound(
                        user.getId(), round);

        if ("ROUND_I".equals(round)) {
            for (Submission old : sameRound) {
                if (old.getLanguage() != null
                        && !old.getLanguage().equals(
                                submission.getLanguage())) {

                    throw new IllegalArgumentException(
                            "You already submitted using "
                                    + old.getLanguage()
                                    + ". Use the same language for all levels."
                    );
                }
            }
        }

        String existingId = null;

        for (Submission old : sameRound) {
            if (submission.getLevel().equals(old.getLevel())) {

                if ("EVALUATED".equals(old.getStatus())) {
                    throw new IllegalArgumentException(
                            "This level is already evaluated by the judge "
                                    + "and cannot be submitted again."
                    );
                }

                existingId = old.getId();
                break;
            }
        }

        // DEFAULT VALUES
        submission.setId(existingId);
        submission.setSubmittedAt(Instant.now());
        submission.setStatus("SUBMITTED");
        submission.setScore(0);

        // SAVE TO MONGODB FIRST
        Submission saved =
                submissionRepository.save(submission);

        log.info(
                "Submission saved successfully. ID: {}, Participant: {}, Round: {}",
                saved.getId(),
                saved.getParticipantId(),
                saved.getRound()
        );

        // NOTIFY JUDGE - NOTIFICATION FAILURE MUST NOT UNDO SAVE
        try {

            Map<String, Object> payload =
                    new LinkedHashMap<>();

            payload.put("type", "NEW_SUBMISSION");
            payload.put("id", saved.getId());

            payload.put("participantId", saved.getParticipantId());
            payload.put("participantName", saved.getParticipantName());

            payload.put("teamId", saved.getTeamId());
            payload.put("teamName", saved.getTeamName());

            payload.put("round", saved.getRound());
            payload.put("language", saved.getLanguage());

            payload.put("level", saved.getLevel());
            payload.put("levels", saved.getLevels());

            payload.put("question", saved.getQuestion());
            payload.put("code", saved.getCode());
            payload.put("output", saved.getOutput());

            payload.put("score", saved.getScore());
            payload.put("status", saved.getStatus());

            payload.put(
                    "submittedAt",
                    saved.getSubmittedAt().toString()
            );

            broadcaster.broadcastSubmission(payload);

        } catch (Exception e) {

            log.error(
                    "Submission saved, but WebSocket notification failed. Submission ID: {}",
                    saved.getId(),
                    e
            );
        }

        return saved;
    }

    // GET ALL
    public List<Submission> getAllSubmissions() {
        return submissionRepository.findAll();
    }

    public List<Submission> listAll() {
        return getAllSubmissions();
    }

    // GET SINGLE
    public Submission getSubmissionById(String id) {

        return submissionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Submission not found: " + id
                        )
                );
    }

    public Submission get(String id) {
        return getSubmissionById(id);
    }

    // PARTICIPANT SUBMISSIONS
    public List<Submission> getParticipantSubmissions(
            String participantId) {

        return submissionRepository
                .findByParticipantId(participantId);
    }

    // TEAM SUBMISSIONS
    public List<Submission> getTeamSubmissions(
            String teamId) {

        return submissionRepository.findByTeamId(teamId);
    }

    // ROUND SUBMISSIONS
    public List<Submission> getRoundSubmissions(
            String round) {

        return submissionRepository.findByRound(
                round.toUpperCase()
        );
    }

    // UPDATE SCORE
    public Submission updateScore(
            String id,
            Integer score) {

        if (score == null || score < 0) {
            throw new IllegalArgumentException(
                    "Invalid score."
            );
        }

        Submission submission =
                getSubmissionById(id);

        submission.setScore(score);
        submission.setStatus("EVALUATED");

        Submission saved =
                submissionRepository.save(submission);

        // NOTIFY JUDGE/PARTICIPANT
        try {

            Map<String, Object> payload =
                    new LinkedHashMap<>();

            payload.put("type", "SUBMISSION_EVALUATED");
            payload.put("id", saved.getId());

            payload.put("participantId", saved.getParticipantId());
            payload.put("participantName", saved.getParticipantName());

            payload.put("teamId", saved.getTeamId());
            payload.put("teamName", saved.getTeamName());

            payload.put("round", saved.getRound());
            payload.put("score", saved.getScore());
            payload.put("status", saved.getStatus());

            broadcaster.broadcastSubmission(payload);

        } catch (Exception e) {

            log.error(
                    "Score updated, but WebSocket notification failed. Submission ID: {}",
                    saved.getId(),
                    e
            );
        }

        return saved;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
