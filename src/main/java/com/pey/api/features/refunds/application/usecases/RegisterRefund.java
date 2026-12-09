package com.pey.api.features.refunds.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.refunds.application.dto.request.RegisterRefundRequest;
import com.pey.api.features.refunds.application.dto.response.RefundResponse;
import com.pey.api.features.refunds.domain.entities.Refund;
import com.pey.api.features.refunds.domain.exceptions.RefundNotFoundException;
import com.pey.api.features.refunds.domain.repositories.RefundRepository;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class RegisterRefund {

    private final RefundRepository refundRepository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public RefundResponse execute(Long userId, Long paymentId, RegisterRefundRequest request) {
        return transactionRunner.run(() -> {
            Refund refund = refundRepository.findByPaymentIdForUpdate(paymentId)
                    .orElseThrow(RefundNotFoundException::new);
            refund.ensureOwnedBy(userId);
            refund.register(request.reference(), LocalDateTime.now(clock));
            refundRepository.saveRefund(refund);
            return RefundResponse.from(refund);
        });
    }
}
