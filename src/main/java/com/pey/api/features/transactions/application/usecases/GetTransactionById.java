package com.pey.api.features.transactions.application.usecases;

import com.pey.api.core.exception.NotFoundException;
import com.pey.api.features.transactions.application.dto.response.TransactionResponse;
import com.pey.api.features.transactions.domain.entities.Transaction;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetTransactionById {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public TransactionResponse execute(Long userId, Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .filter(t -> walletRepository.findById(t.getWalletId())
                        .map(wallet -> wallet.isOwnedBy(userId))
                        .orElse(false))
                .orElseThrow(() -> new NotFoundException("Transacción no encontrada"));
        return TransactionResponse.from(transaction);
    }
}
