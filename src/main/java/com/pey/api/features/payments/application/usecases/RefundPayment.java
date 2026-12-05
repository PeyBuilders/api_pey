package com.pey.api.features.payments.application.usecases;

import com.pey.api.core.exception.NotFoundException;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.payments.application.dto.response.PaymentResponse;
import com.pey.api.features.payments.application.services.WalletTransfer;
import com.pey.api.features.payments.domain.entities.Payment;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RefundPayment {

    private final PaymentRepository paymentRepository;
    private final WalletRepository walletRepository;
    private final WalletTransfer walletTransfer;
    private final TransactionRunner transactionRunner;

    public PaymentResponse execute(Long userId, Long paymentId) {
        return transactionRunner.run(() -> {
            Payment payment = paymentRepository.findById(paymentId)
                    .filter(p -> walletRepository.findById(p.getToWalletId())
                            .map(wallet -> wallet.isOwnedBy(userId))
                            .orElse(false))
                    .orElseThrow(() -> new NotFoundException("Pago no encontrado"));

            payment.refund();
            walletTransfer.move(userId, payment.getToWalletId(), payment.getFromWalletId(), payment.getAmount());
            return PaymentResponse.from(paymentRepository.save(payment));
        });
    }
}
