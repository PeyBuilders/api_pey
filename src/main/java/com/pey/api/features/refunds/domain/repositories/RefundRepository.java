package com.pey.api.features.refunds.domain.repositories;

import com.pey.api.features.refunds.domain.entities.Refund;
import com.pey.api.features.refunds.domain.entities.RefundStatus;

import java.util.List;
import java.util.Optional;

public interface RefundRepository {
    List<Refund> findByOwner(Long userId, RefundStatus status);

    Optional<Refund> findByPaymentIdForUpdate(Long paymentId);

    void saveRefund(Refund refund);
}
