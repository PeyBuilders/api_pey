package com.pey.api.features.recommendations.application.usecases;

import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.recommendations.application.dto.request.RecommendProductRequest;
import com.pey.api.features.recommendations.application.dto.response.RecommendationResponse;
import com.pey.api.features.recommendations.domain.entities.Candidate;
import com.pey.api.features.recommendations.domain.entities.Recommendation;
import com.pey.api.features.recommendations.domain.exceptions.NoProductsAvailableException;
import com.pey.api.features.recommendations.domain.gateways.RecommendationModel;
import com.pey.api.features.recommendations.domain.repositories.CandidateRepository;
import com.pey.api.features.recommendations.domain.repositories.RecommendationRepository;
import com.pey.api.features.recommendations.domain.services.BestSellerPicker;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
public class RecommendProduct {
    private static final int SALES_HISTORY_DAYS = 30;

    private final MachineAuthenticator machineAuthenticator;
    private final MachineRepository machineRepository;
    private final CandidateRepository candidateRepository;
    private final RecommendationModel recommendationModel;
    private final RecommendationRepository recommendationRepository;
    private final BestSellerPicker bestSellerPicker;
    private final Clock clock;

    public RecommendationResponse execute(String machineKey, RecommendProductRequest request) {
        return recommend(machineAuthenticator.authenticate(machineKey), request);
    }

    public RecommendationResponse execute(Long userId, Long machineId, RecommendProductRequest request) {
        Machine machine = machineRepository.findById(machineId).orElseThrow(MachineNotFoundException::new);
        machine.ensureOwnedBy(userId);
        return recommend(machine, request);
    }

    private RecommendationResponse recommend(Machine machine, RecommendProductRequest request) {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Candidate> candidates = candidateRepository.findSellableByMachineId(
                machine.getId(), now.getHour(), now.minusDays(SALES_HISTORY_DAYS));
        if (candidates.isEmpty()) {
            throw new NoProductsAvailableException();
        }

        String question = normalize(request);
        Recommendation recommendation = recommendationModel.choose(candidates, now.getHour(), question)
                .flatMap(choice -> Recommendation.fromModel(choice, candidates, question))
                .map(this::save)
                .orElseGet(() -> Recommendation.fromSales(bestSellerPicker.pick(candidates), question));
        return RecommendationResponse.from(recommendation);
    }

    private Recommendation save(Recommendation recommendation) {
        recommendationRepository.save(recommendation);
        return recommendation;
    }

    private String normalize(RecommendProductRequest request) {
        if (request == null || request.question() == null || request.question().isBlank()) {
            return null;
        }
        return request.question().trim();
    }
}
