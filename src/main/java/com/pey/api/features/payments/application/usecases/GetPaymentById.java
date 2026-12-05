package com.pey.api.features.payments.application.usecases;

import com.pey.api.core.exception.NotFoundException;
import com.pey.api.features.payments.application.dto.response.PaymentResponse;
import com.pey.api.features.payments.domain.entities.Payment;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetPaymentById {

    private final PaymentRepository paymentRepository;
    private final WalletRepository walletRepository;

    public PaymentResponse execute(Long userId, Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .filter(p -> ownsWallet(userId, p.getFromWalletId()) || ownsWallet(userId, p.getToWalletId()))
                .orElseThrow(() -> new NotFoundException("Pago no encontrado"));
        return PaymentResponse.from(payment);
    }

    private boolean ownsWallet(Long userId, Long walletId) {
        return walletRepository.findById(walletId)
                .map(wallet -> wallet.isOwnedBy(userId))
                .orElse(false);
    }
}
