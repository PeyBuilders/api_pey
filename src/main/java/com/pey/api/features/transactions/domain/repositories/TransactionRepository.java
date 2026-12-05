package com.pey.api.features.transactions.domain.repositories;

import com.pey.api.features.transactions.domain.entities.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    Transaction save(Transaction transaction);

    Optional<Transaction> findById(Long id);

    List<Transaction> findByWalletId(Long walletId);
}
