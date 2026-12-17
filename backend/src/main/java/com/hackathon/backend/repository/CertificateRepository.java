package com.hackathon.backend.repository;

import com.hackathon.backend.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, String> {
    List<Certificate> findByParticipantId(String participantId);
    Optional<Certificate> findByVerificationCode(String verificationCode);
}
