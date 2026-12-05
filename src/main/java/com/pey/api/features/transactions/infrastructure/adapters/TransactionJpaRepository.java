package com.pey.api.features.transactions.infrastructure.adapters;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionJpaRepository extends JpaRepository<TransactionJpaEntity, Long> {
    List<TransactionJpaEntity> findByWalletIdOrderByCreatedAtDesc(Long walletId);
}
