package com.pey.api.features.recommendations.application.dto.response;

import com.pey.api.features.recommendations.domain.entities.Recommendation;

import java.math.BigDecimal;

public record RecommendationResponse(
        int laneNumber,
        String productName,
        BigDecimal price,
        String message,
        String source
) {
    public static RecommendationResponse from(Recommendation recommendation) {
        return new RecommendationResponse(
                recommendation.getCandidate().getLaneNumber(),
                recommendation.getCandidate().getProductName(),
                recommendation.getCandidate().getPrice(),
                recommendation.getMessage(),
                recommendation.getSource().name()
        );
    }
}
