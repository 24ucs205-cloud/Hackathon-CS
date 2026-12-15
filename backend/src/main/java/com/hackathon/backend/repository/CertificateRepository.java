package com.hackathon.backend.repository;

import com.hackathon.backend.model.Certificate;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends MongoRepository<Certificate, String> {
    List<Certificate> findByParticipantId(String participantId);
    Optional<Certificate> findByVerificationCode(String verificationCode);
}
