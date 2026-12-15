package com.hackathon.backend.repository;

import com.hackathon.backend.model.ProctoringAlert;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProctoringAlertRepository extends MongoRepository<ProctoringAlert, String> {
    List<ProctoringAlert> findByParticipantId(String participantId);
    List<ProctoringAlert> findAllByOrderByTimestampDesc();
}
