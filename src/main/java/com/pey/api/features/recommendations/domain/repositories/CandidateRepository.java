package com.pey.api.features.recommendations.domain.repositories;

import com.pey.api.features.recommendations.domain.entities.Candidate;

import java.time.LocalDateTime;
import java.util.List;

public interface CandidateRepository {
    List<Candidate> findSellableByMachineId(Long machineId, int hour, LocalDateTime salesSince);
}
