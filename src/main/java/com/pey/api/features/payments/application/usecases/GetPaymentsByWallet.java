package com.pey.api.features.payments.application.usecases;

import com.pey.api.features.payments.application.dto.response.PaymentResponse;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetPaymentsByWallet {

    private final PaymentRepository paymentRepository;
    private final WalletRepository walletRepository;

    public List<PaymentResponse> execute(Long userId, Long walletId) {
        walletRepository.findById(walletId)
                .orElseThrow(WalletNotFoundException::new)
                .ensureOwnedBy(userId);
        return paymentRepository.findByWalletId(walletId).stream()
                .map(PaymentResponse::from)
                .toList();
    }
}
