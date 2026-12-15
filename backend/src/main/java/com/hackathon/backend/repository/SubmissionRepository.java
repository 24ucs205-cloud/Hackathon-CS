package com.hackathon.backend.repository;

import com.hackathon.backend.model.Submission;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SubmissionRepository
        extends MongoRepository<Submission, String> {

    List<Submission> findByParticipantId(String participantId);

    List<Submission> findByTeamId(String teamId);

    List<Submission> findByRound(String round);

    List<Submission> findByParticipantIdAndRound(
            String participantId, String round);

    List<Submission> findByParticipantIdAndRoundAndLevel(
            String participantId, String round, String level);
}