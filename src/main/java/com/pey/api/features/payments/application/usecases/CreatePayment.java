package com.pey.api.features.payments.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.payments.application.dto.request.CreatePaymentRequest;
import com.pey.api.features.payments.application.dto.response.PaymentResponse;
import com.pey.api.features.payments.application.services.WalletTransfer;
import com.pey.api.features.payments.domain.entities.Payment;
import com.pey.api.features.payments.domain.entities.PaymentStatus;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreatePayment {

    private final PaymentRepository paymentRepository;
    private final WalletTransfer walletTransfer;
    private final TransactionRunner transactionRunner;

    public PaymentResponse execute(Long userId, CreatePaymentRequest request) {
        return transactionRunner.run(() -> {
            walletTransfer.move(userId, request.fromWalletId(), request.toWalletId(), request.amount());

            Payment payment = Payment.builder()
                    .fromWalletId(request.fromWalletId())
                    .toWalletId(request.toWalletId())
                    .amount(request.amount())
                    .concept(request.concept())
                    .status(PaymentStatus.COMPLETED)
                    .build();
            return PaymentResponse.from(paymentRepository.save(payment));
        });
    }
}
