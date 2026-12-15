package com.hackathon.backend.service;

import com.hackathon.backend.model.PlagiarismResult;
import com.hackathon.backend.model.Submission;
import com.hackathon.backend.repository.PlagiarismResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PlagiarismService {

    private static final int SHINGLE_SIZE = 5;
    private static final double FLAG_THRESHOLD = 60.0;

    private final PlagiarismResultRepository plagiarismResultRepository;
    private final SubmissionService submissionService;

    public List<PlagiarismResult> analyzeQuestion(List<Submission> submissions) {

        List<PlagiarismResult> results = new ArrayList<>();

        for (int i = 0; i < submissions.size(); i++) {

            for (int j = i + 1; j < submissions.size(); j++) {

                Submission a = submissions.get(i);
                Submission b = submissions.get(j);

                // Same team submissions are not compared
                if (a.getTeamId() != null &&
                        a.getTeamId().equals(b.getTeamId())) {
                    continue;
                }

                double similarity =
                        jaccardSimilarity(
                                a.getCode(),
                                b.getCode()
                        );

                PlagiarismResult result =
                        new PlagiarismResult();

                result.setSubmissionIdA(a.getId());
                result.setSubmissionIdB(b.getId());

                result.setParticipantIdA(
                        a.getParticipantId()
                );

                result.setParticipantIdB(
                        b.getParticipantId()
                );

                result.setTeamIdA(a.getTeamId());
                result.setTeamIdB(b.getTeamId());

                result.setSimilarityPercentage(
                        Math.round(similarity * 100.0) / 100.0
                );

                result.setStatus(
                        similarity >= FLAG_THRESHOLD
                                ? "Potential similarity detected."
                                : "No significant similarity detected."
                );

                results.add(
                        plagiarismResultRepository.save(result)
                );
            }
        }

        return results;
    }

    private double jaccardSimilarity(
            String codeA,
            String codeB) {

        if (codeA == null ||
                codeB == null ||
                codeA.isBlank() ||
                codeB.isBlank()) {

            return 0.0;
        }

        Set<String> shinglesA =
                shingles(normalize(codeA));

        Set<String> shinglesB =
                shingles(normalize(codeB));

        if (shinglesA.isEmpty() ||
                shinglesB.isEmpty()) {

            return 0.0;
        }

        Set<String> intersection =
                new HashSet<>(shinglesA);

        intersection.retainAll(shinglesB);

        Set<String> union =
                new HashSet<>(shinglesA);

        union.addAll(shinglesB);

        return 100.0 *
                intersection.size() /
                union.size();
    }

    private String normalize(String code) {

        return code
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();
    }

    private Set<String> shingles(String text) {

        Set<String> result = new HashSet<>();

        if (text.length() < SHINGLE_SIZE) {
            result.add(text);
            return result;
        }

        for (int i = 0;
             i <= text.length() - SHINGLE_SIZE;
             i++) {

            result.add(
                    text.substring(
                            i,
                            i + SHINGLE_SIZE
                    )
            );
        }

        return result;
    }

    public List<PlagiarismResult> forQuestion(
            String questionId) {

        // Current Submission model does not contain
        // questionId, so compare all submissions.
        List<Submission> submissions =
                submissionService.listAll();

        return analyzeQuestion(submissions);
    }

    public List<PlagiarismResult> listAll() {

        return plagiarismResultRepository.findAll();
    }
}