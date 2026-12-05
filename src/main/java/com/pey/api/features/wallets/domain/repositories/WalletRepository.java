package com.pey.api.features.wallets.domain.repositories;

import com.pey.api.features.wallets.domain.entities.Wallet;

import java.util.List;
import java.util.Optional;

public interface WalletRepository {
    Wallet save(Wallet wallet);

    Optional<Wallet> findById(Long id);

    Optional<Wallet> findByIdForUpdate(Long id);

    List<Wallet> findByUserId(Long userId);
}
