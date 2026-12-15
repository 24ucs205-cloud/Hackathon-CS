package com.hackathon.backend.service;

import com.hackathon.backend.dto.CertificateRequest;
import com.hackathon.backend.exception.ApiException;
import com.hackathon.backend.model.Certificate;
import com.hackathon.backend.model.User;
import com.hackathon.backend.model.enums.CertificateStatus;
import com.hackathon.backend.model.enums.NotificationType;
import com.hackathon.backend.repository.CertificateRepository;
import com.hackathon.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public Certificate create(CertificateRequest request) {
        User participant = userRepository.findById(request.getParticipantId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Participant not found"));

        Certificate cert = new Certificate();
        cert.setParticipantId(participant.getId());
        cert.setTeamId(participant.getTeamId());
        cert.setCertificateType(request.getCertificateType());
        cert.setRank(request.getRank());
        cert.setScore(request.getScore());
        cert.setVerificationCode(generateCode());
        cert.setStatus(CertificateStatus.ISSUED);
        cert = certificateRepository.save(cert);

        notificationService.notify(participant.getId(), "PARTICIPANT", NotificationType.CERTIFICATE_AVAILABLE,
                "Your " + request.getCertificateType() + " certificate is ready.");

        return cert;
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder("HKT-");
        for (int i = 0; i < 10; i++) {
            sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }

    public List<Certificate> listAll() {
        return certificateRepository.findAll();
    }

    public List<Certificate> forParticipant(String participantId) {
        return certificateRepository.findByParticipantId(participantId);
    }

    public Certificate verify(String verificationCode) {
        return certificateRepository.findByVerificationCode(verificationCode)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No certificate found for this verification code"));
    }
}
