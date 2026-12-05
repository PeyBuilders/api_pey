package com.pey.api.features.payments.application.services;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class WalletTransfer {

    private final WalletRepository walletRepository;

    public void move(Long actorUserId, Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new BusinessException("La wallet de origen y destino no pueden ser la misma");
        }

        Wallet first = lock(Math.min(fromId, toId));
        Wallet second = lock(Math.max(fromId, toId));
        Wallet from = first.getId().equals(fromId) ? first : second;
        Wallet to = from == first ? second : first;

        from.ensureOwnedBy(actorUserId);
        if (!from.getCurrency().equals(to.getCurrency())) {
            throw new BusinessException("Las wallets deben tener la misma moneda");
        }

        from.withdraw(amount);
        to.deposit(amount);
        walletRepository.save(from);
        walletRepository.save(to);
    }

    private Wallet lock(Long id) {
        return walletRepository.findByIdForUpdate(id).orElseThrow(WalletNotFoundException::new);
    }
}
