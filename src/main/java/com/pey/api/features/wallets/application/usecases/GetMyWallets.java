package com.pey.api.features.wallets.application.usecases;

import com.pey.api.features.wallets.application.dto.response.WalletResponse;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMyWallets {

    private final WalletRepository walletRepository;

    public List<WalletResponse> execute(Long userId) {
        return walletRepository.findByUserId(userId).stream()
                .map(WalletResponse::from)
                .toList();
    }
}
