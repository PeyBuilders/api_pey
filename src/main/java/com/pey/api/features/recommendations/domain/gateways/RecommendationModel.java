package com.pey.api.features.recommendations.domain.gateways;

import com.pey.api.features.recommendations.domain.entities.Candidate;
import com.pey.api.features.recommendations.domain.entities.ModelChoice;

import java.util.List;
import java.util.Optional;

public interface RecommendationModel {
    Optional<ModelChoice> choose(List<Candidate> candidates, int hour, String question);
}
