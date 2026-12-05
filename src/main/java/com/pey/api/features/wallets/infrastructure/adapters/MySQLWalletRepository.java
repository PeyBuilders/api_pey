package com.pey.api.features.wallets.infrastructure.adapters;

import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLWalletRepository implements WalletRepository {

    private final WalletJpaRepository jpaRepository;

    @Override
    public Wallet save(Wallet wallet) {
        return WalletMapper.toDomain(jpaRepository.save(WalletMapper.toEntity(wallet)));
    }

    @Override
    public Optional<Wallet> findById(Long id) {
        return jpaRepository.findById(id).map(WalletMapper::toDomain);
    }

    @Override
    public Optional<Wallet> findByIdForUpdate(Long id) {
        return jpaRepository.findByIdForUpdate(id).map(WalletMapper::toDomain);
    }

    @Override
    public List<Wallet> findByUserId(Long userId) {
        return jpaRepository.findByUserId(userId).stream().map(WalletMapper::toDomain).toList();
    }
}
