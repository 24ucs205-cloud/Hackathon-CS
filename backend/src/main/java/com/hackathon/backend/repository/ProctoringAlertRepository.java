package com.hackathon.backend.repository;

import com.hackathon.backend.model.ProctoringAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProctoringAlertRepository extends JpaRepository<ProctoringAlert, String> {
    List<ProctoringAlert> findByParticipantId(String participantId);
    List<ProctoringAlert> findAllByOrderByTimestampDesc();
}
