
package com.hackathon.backend.service;

import com.hackathon.backend.dto.CompetitionStatusResponse;
import com.hackathon.backend.exception.InvalidStateException;
import com.hackathon.backend.model.Competition;
import com.hackathon.backend.model.enums.CompetitionStatus;
import com.hackathon.backend.model.enums.NotificationType;
import com.hackathon.backend.model.enums.Round;
import com.hackathon.backend.repository.CompetitionRepository;
import com.hackathon.backend.websocket.CompetitionBroadcaster;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CompetitionService {

    public static final String GLOBAL_ID = "GLOBAL";

    public static final long ROUND_I_DURATION_SECONDS = 60 * 60;
    public static final long ROUND_II_DURATION_SECONDS = 60 * 60;

    private final CompetitionRepository competitionRepository;
    private final CompetitionBroadcaster broadcaster;
    private final NotificationService notificationService;

    @PostConstruct
    public void init() {

        Competition c = competitionRepository.findById(GLOBAL_ID)
                .orElse(null);

        if (c == null) {
            c = new Competition();
            c.setId(GLOBAL_ID);
            c.setStatus(CompetitionStatus.NOT_STARTED);
            competitionRepository.save(c);
            return;
        }

        boolean changed = false;

        if (c.getActiveRound() == Round.MORNING) {
            c.setActiveRound(Round.ROUND_I);
            changed = true;
        } else if (c.getActiveRound() == Round.EVENING) {
            c.setActiveRound(Round.ROUND_II);
            changed = true;
        }

        if (c.getStatus() == CompetitionStatus.MORNING_ACTIVE) {
            c.setStatus(CompetitionStatus.ROUND_I_ACTIVE);
            changed = true;
        } else if (c.getStatus() == CompetitionStatus.EVENING_ACTIVE) {
            c.setStatus(CompetitionStatus.ROUND_II_ACTIVE);
            changed = true;
        }

        if (changed) {
            c.setUpdatedAt(Instant.now());
            competitionRepository.save(c);

            System.out.println(
                    "Legacy competition data migrated successfully."
            );
        }
    }

    private Competition get() {
        return competitionRepository.findById(GLOBAL_ID)
                .orElseGet(() -> {
                    Competition c = new Competition();
                    c.setId(GLOBAL_ID);
                    c.setStatus(CompetitionStatus.NOT_STARTED);
                    return competitionRepository.save(c);
                });
    }

    private boolean isActive(Competition c) {
        return c.getStatus() == CompetitionStatus.ROUND_I_ACTIVE
                || c.getStatus() == CompetitionStatus.ROUND_II_ACTIVE;
    }

    // START ROUND I
    public synchronized CompetitionStatusResponse startRoundI() {

        Competition c = get();

        if (isActive(c)) {
            throw new InvalidStateException(
                    "Another round is already active"
            );
        }

        Instant now = Instant.now();

        c.setStatus(CompetitionStatus.ROUND_I_ACTIVE);
        c.setActiveRound(Round.ROUND_I);
        c.setStartTime(now);
        c.setDurationSeconds(ROUND_I_DURATION_SECONDS);
        c.setEndTime(now.plusSeconds(ROUND_I_DURATION_SECONDS));
        c.setUpdatedAt(now);

        competitionRepository.save(c);

        broadcastState(c);

        notificationService.notifyAll(
                NotificationType.COMPETITION_STARTED,
                "Round I has started. Duration: 60 minutes."
        );

        return toResponse(c);
    }

    // START ROUND II
    public synchronized CompetitionStatusResponse startRoundII() {

        Competition c = get();

        if (isActive(c)) {
            throw new InvalidStateException(
                    "Another round is already active"
            );
        }

        Instant now = Instant.now();

        c.setStatus(CompetitionStatus.ROUND_II_ACTIVE);
        c.setActiveRound(Round.ROUND_II);
        c.setStartTime(now);
        c.setDurationSeconds(ROUND_II_DURATION_SECONDS);
        c.setEndTime(now.plusSeconds(ROUND_II_DURATION_SECONDS));
        c.setUpdatedAt(now);

        competitionRepository.save(c);

        broadcastState(c);

        notificationService.notifyAll(
                NotificationType.ROUND_CHANGED,
                "Round II has started. Duration: 60 minutes."
        );

        return toResponse(c);
    }

    // STOP ROUND I
    public synchronized CompetitionStatusResponse stopRoundI() {

        Competition c = get();

        if (c.getStatus() != CompetitionStatus.ROUND_I_ACTIVE
                || c.getActiveRound() != Round.ROUND_I) {

            throw new InvalidStateException(
                    "Round I is not active"
            );
        }

        c.setStatus(CompetitionStatus.STOPPED);
        c.setUpdatedAt(Instant.now());

        competitionRepository.save(c);

        broadcaster.broadcastStopped(Round.ROUND_I.name());

        notificationService.notifyAll(
                NotificationType.COMPETITION_STOPPED,
                "Round I has been stopped by the admin."
        );

        return toResponse(c);
    }

    // STOP ROUND II
    public synchronized CompetitionStatusResponse stopRoundII() {

        Competition c = get();

        if (c.getStatus() != CompetitionStatus.ROUND_II_ACTIVE
                || c.getActiveRound() != Round.ROUND_II) {

            throw new InvalidStateException(
                    "Round II is not active"
            );
        }

        c.setStatus(CompetitionStatus.STOPPED);
        c.setUpdatedAt(Instant.now());

        competitionRepository.save(c);

        broadcaster.broadcastStopped(Round.ROUND_II.name());

        notificationService.notifyAll(
                NotificationType.COMPETITION_STOPPED,
                "Round II has been stopped by the admin."
        );

        return toResponse(c);
    }

    // GET CURRENT COMPETITION STATUS
    public synchronized CompetitionStatusResponse getStatus() {

        Competition c = get();

        if (isActive(c)
                && c.getEndTime() != null
                && !Instant.now().isBefore(c.getEndTime())) {

            completeRound(c);
        }

        return toResponse(c);
    }

    // COMPLETE ROUND WHEN TIMER EXPIRES
    private void completeRound(Competition c) {

        Round completedRound = c.getActiveRound();

        c.setStatus(CompetitionStatus.COMPLETED);
        c.setUpdatedAt(Instant.now());

        competitionRepository.save(c);

        broadcastCompleted(
                completedRound != null
                        ? completedRound.name()
                        : null
        );

        notificationService.notifyAll(
                NotificationType.COMPETITION_STOPPED,
                "The competition round has ended."
        );
    }

    // BROADCAST COMPLETED STATUS
    private void broadcastCompleted(String round) {

        Map<String, Object> payload = new HashMap<>();

        payload.put("type", "COMPETITION_STOPPED");
        payload.put("status", "COMPLETED");
        payload.put("round", round);
        payload.put("activeRound", null);
        payload.put("remainingSeconds", 0);

        broadcaster.broadcastCompetitionState(payload);
    }

    // CONVERT COMPETITION DATA INTO RESPONSE
    private CompetitionStatusResponse toResponse(Competition c) {

        long remaining = 0;

        if (c.getEndTime() != null && isActive(c)) {
            remaining = Math.max(
                    0,
                    c.getEndTime().getEpochSecond()
                            - Instant.now().getEpochSecond()
            );
        }

        return new CompetitionStatusResponse(
                c.getStatus(),
                c.getActiveRound(),
                c.getStartTime(),
                c.getEndTime(),
                remaining
        );
    }

    // BROADCAST CURRENT TIMER STATE
    private void broadcastState(Competition c) {

        Map<String, Object> payload = new HashMap<>();

        payload.put("type", "COMPETITION_STATUS");

        payload.put(
                "round",
                c.getActiveRound() != null
                        ? c.getActiveRound().name()
                        : null
        );

        payload.put("status", c.getStatus().name());

        payload.put(
                "startTime",
                c.getStartTime() != null
                        ? c.getStartTime().toString()
                        : null
        );

        payload.put(
                "endTime",
                c.getEndTime() != null
                        ? c.getEndTime().toString()
                        : null
        );

        payload.put(
                "remainingSeconds",
                c.getEndTime() != null && isActive(c)
                        ? Math.max(
                                0,
                                c.getEndTime().getEpochSecond()
                                        - Instant.now().getEpochSecond()
                        )
                        : 0
        );

        System.out.println(
                "BROADCASTING COMPETITION: " + payload
        );

        broadcaster.broadcastCompetitionState(payload);
    }

    // BROADCAST AUTHORITATIVE COUNTDOWN EVERY SECOND
    @Scheduled(fixedRate = 1000)
    public synchronized void tick() {

        Competition c = get();

        if (!isActive(c)) {
            return;
        }

        if (c.getEndTime() != null
                && !Instant.now().isBefore(c.getEndTime())) {

            completeRound(c);
            return;
        }

        broadcastState(c);
    }

    // CHECK WHETHER REQUESTED ROUND IS ACTIVE
    public boolean isRoundActive(Round round) {

        Competition c = get();

        return c.getActiveRound() == round && isActive(c);
    }

    // THROWS IF THE GIVEN ROUND IS NOT CURRENTLY RUNNING
    // (used by submit / run so the backend - not the browser - decides access)
    public void assertRoundActive(Round round) {

        Competition c = get();

        boolean roundMatches =
                c.getActiveRound() == round && isActive(c);

        boolean timeExpired =
                c.getEndTime() != null
                        && !Instant.now().isBefore(c.getEndTime());

        if (!roundMatches || timeExpired) {

            String label = round == Round.ROUND_I ? "Round 1" : "Round 2";

            throw new IllegalStateException(
                    label + " is not active. The admin has not started it "
                            + "or it has already ended."
            );
        }
    }

    // RETURN RAW COMPETITION DATA
    public Competition raw() {
        return get();
    }
}
