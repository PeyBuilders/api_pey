package com.pey.api.features.wallets.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.features.wallets.application.dto.request.CreateWalletRequest;
import com.pey.api.features.wallets.application.dto.response.WalletResponse;
import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class CreateWallet {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    public WalletResponse execute(Long userId, CreateWalletRequest request) {
        if (!userRepository.existsById(userId)) {
            throw new UnauthorizedException("Sesión inválida");
        }
        Wallet wallet = Wallet.builder()
                .userId(userId)
                .currency(request.currency().trim().toUpperCase())
                .balance(BigDecimal.ZERO)
                .build();
        return WalletResponse.from(walletRepository.save(wallet));
    }
}
