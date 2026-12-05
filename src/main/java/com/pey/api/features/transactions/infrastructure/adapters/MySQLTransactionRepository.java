package com.pey.api.features.transactions.infrastructure.adapters;

import com.pey.api.features.transactions.domain.entities.Transaction;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLTransactionRepository implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;

    @Override
    public Transaction save(Transaction transaction) {
        return TransactionMapper.toDomain(jpaRepository.save(TransactionMapper.toEntity(transaction)));
    }

    @Override
    public Optional<Transaction> findById(Long id) {
        return jpaRepository.findById(id).map(TransactionMapper::toDomain);
    }

    @Override
    public List<Transaction> findByWalletId(Long walletId) {
        return jpaRepository.findByWalletIdOrderByCreatedAtDesc(walletId).stream()
                .map(TransactionMapper::toDomain)
                .toList();
    }
}
