package com.pey.api.features.recommendations.domain;

import com.pey.api.features.recommendations.domain.entities.Candidate;

import java.math.BigDecimal;

public final class CandidateFixtures {

    private CandidateFixtures() {
    }

    public static Candidate candidate(int laneNumber, String name, int soldThisHour, int soldTotal) {
        return Candidate.builder()
                .laneId((long) laneNumber * 10)
                .laneNumber(laneNumber)
                .productId((long) laneNumber * 100)
                .productName(name)
                .price(new BigDecimal("20.00"))
                .soldThisHour(soldThisHour)
                .soldTotal(soldTotal)
                .build();
    }
}
