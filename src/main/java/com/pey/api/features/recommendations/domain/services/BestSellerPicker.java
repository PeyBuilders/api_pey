package com.pey.api.features.recommendations.domain.services;

import com.pey.api.features.recommendations.domain.entities.Candidate;
import com.pey.api.features.recommendations.domain.exceptions.NoProductsAvailableException;

import java.util.Comparator;
import java.util.List;

public class BestSellerPicker {

    private static final Comparator<Candidate> BEST_SELLER_FIRST = Comparator
            .comparingInt(Candidate::getSoldThisHour)
            .thenComparingInt(Candidate::getSoldTotal)
            .thenComparing(Candidate::getLaneNumber, Comparator.reverseOrder());

    public Candidate pick(List<Candidate> candidates) {
        return candidates.stream()
                .max(BEST_SELLER_FIRST)
                .orElseThrow(NoProductsAvailableException::new);
    }
}
