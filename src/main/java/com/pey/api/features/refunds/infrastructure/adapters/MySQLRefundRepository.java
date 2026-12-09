package com.pey.api.features.refunds.infrastructure.adapters;

import com.pey.api.features.refunds.domain.entities.Refund;
import com.pey.api.features.refunds.domain.entities.RefundStatus;
import com.pey.api.features.refunds.domain.exceptions.RefundAlreadyDoneException;
import com.pey.api.features.refunds.domain.repositories.RefundRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLRefundRepository implements RefundRepository {

    private final RefundJpaRepository jpaRepository;

    @Override
    public List<Refund> findByOwner(Long userId, RefundStatus status) {
        String filter = status == null ? null : status.name();
        return jpaRepository.findByOwner(userId, filter).stream().map(RefundMapper::toDomain).toList();
    }

    @Override
    public Optional<Refund> findByPaymentIdForUpdate(Long paymentId) {
        return jpaRepository.findByPaymentIdForUpdate(paymentId).map(RefundMapper::toDomain);
    }

    @Override
    public void saveRefund(Refund refund) {
        int updated = jpaRepository.markRefunded(refund.getPaymentId(), refund.getRefundedAt(),
                refund.getRefundReference());
        if (updated == 0) {
            throw new RefundAlreadyDoneException();
        }
    }
}
