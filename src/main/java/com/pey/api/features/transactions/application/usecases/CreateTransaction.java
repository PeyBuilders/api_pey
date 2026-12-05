package com.pey.api.features.transactions.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.transactions.application.dto.request.CreateTransactionRequest;
import com.pey.api.features.transactions.application.dto.response.TransactionResponse;
import com.pey.api.features.transactions.domain.entities.Transaction;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateTransaction {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final TransactionRunner transactionRunner;

    public TransactionResponse execute(Long userId, CreateTransactionRequest request) {
        return transactionRunner.run(() -> {
            Wallet wallet = walletRepository.findByIdForUpdate(request.walletId())
                    .orElseThrow(WalletNotFoundException::new);
            wallet.ensureOwnedBy(userId);

            request.type().applyTo(wallet, request.amount());
            walletRepository.save(wallet);

            Transaction transaction = Transaction.builder()
                    .walletId(wallet.getId())
                    .type(request.type())
                    .amount(request.amount())
                    .description(request.description())
                    .build();
            return TransactionResponse.from(transactionRepository.save(transaction));
        });
    }
}
