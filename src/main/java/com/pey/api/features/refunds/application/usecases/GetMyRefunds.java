package com.pey.api.features.refunds.application.usecases;

import com.pey.api.features.refunds.application.dto.response.RefundResponse;
import com.pey.api.features.refunds.domain.entities.RefundStatus;
import com.pey.api.features.refunds.domain.repositories.RefundRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMyRefunds {

    private final RefundRepository refundRepository;

    public List<RefundResponse> execute(Long userId, String status) {
        return refundRepository.findByOwner(userId, RefundStatus.fromParam(status)).stream()
                .map(RefundResponse::from)
                .toList();
    }
}
