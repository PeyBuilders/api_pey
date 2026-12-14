package com.pey.api.features.recommendations.domain.repositories;

import com.pey.api.features.recommendations.domain.entities.Recommendation;

public interface RecommendationRepository {
    void save(Recommendation recommendation);
}
