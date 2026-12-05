package com.pey.api.features.wallets.application.usecases;

import com.pey.api.features.wallets.application.dto.response.WalletResponse;
import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetWalletById {

    private final WalletRepository walletRepository;

    public WalletResponse execute(Long userId, Long walletId) {
        Wallet wallet = walletRepository.findById(walletId).orElseThrow(WalletNotFoundException::new);
        wallet.ensureOwnedBy(userId);
        return WalletResponse.from(wallet);
    }
}
