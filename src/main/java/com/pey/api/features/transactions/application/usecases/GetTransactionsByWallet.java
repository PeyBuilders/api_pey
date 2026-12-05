package com.pey.api.features.transactions.application.usecases;

import com.pey.api.features.transactions.application.dto.response.TransactionResponse;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetTransactionsByWallet {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public List<TransactionResponse> execute(Long userId, Long walletId) {
        walletRepository.findById(walletId)
                .orElseThrow(WalletNotFoundException::new)
                .ensureOwnedBy(userId);
        return transactionRepository.findByWalletId(walletId).stream()
                .map(TransactionResponse::from)
                .toList();
    }
}
