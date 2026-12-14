package com.pey.api.features.recommendations.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Optional;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Recommendation {

    public static final int MESSAGE_MAX_LENGTH = 200;

    private Candidate candidate;
    private String message;
    private String question;
    private RecommendationSource source;

    public static Optional<Recommendation> fromModel(ModelChoice choice, List<Candidate> candidates, String question) {
        if (choice.message() == null || choice.message().isBlank()) {
            return Optional.empty();
        }
        return candidates.stream()
                .filter(candidate -> candidate.getLaneNumber() == choice.laneNumber())
                .findFirst()
                .map(candidate -> Recommendation.builder()
                        .candidate(candidate)
                        .message(shorten(choice.message().trim()))
                        .question(question)
                        .source(RecommendationSource.AI)
                        .build());
    }

    public static Recommendation fromSales(Candidate candidate, String question) {
        return Recommendation.builder()
                .candidate(candidate)
                .message(candidate.salesPitch())
                .question(question)
                .source(RecommendationSource.SALES)
                .build();
    }

    private static String shorten(String message) {
        return message.length() <= MESSAGE_MAX_LENGTH ? message : message.substring(0, MESSAGE_MAX_LENGTH);
    }
}
