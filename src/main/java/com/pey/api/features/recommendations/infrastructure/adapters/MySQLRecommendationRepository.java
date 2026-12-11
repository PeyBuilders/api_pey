package com.pey.api.features.recommendations.infrastructure.adapters;

import com.pey.api.features.recommendations.domain.entities.Recommendation;
import com.pey.api.features.recommendations.domain.repositories.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
public class MySQLRecommendationRepository implements RecommendationRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void save(Recommendation recommendation) {
        jdbcTemplate.update("""
                INSERT INTO ai_recommendations (lane_id, product_id, user_prompt, model_response)
                VALUES (?, ?, ?, ?)
                """,
                recommendation.getCandidate().getLaneId(),
                recommendation.getCandidate().getProductId(),
                recommendation.getQuestion(),
                recommendation.getMessage());
    }
}
