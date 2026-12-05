package com.pey.api.features.transactions.infrastructure.dependencies;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import com.pey.api.features.transactions.application.usecases.CreateTransaction;
import com.pey.api.features.transactions.application.usecases.GetTransactionById;
import com.pey.api.features.transactions.application.usecases.GetTransactionsByWallet;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import com.pey.api.features.transactions.infrastructure.adapters.MySQLTransactionRepository;
import com.pey.api.features.transactions.infrastructure.adapters.TransactionJpaRepository;
import com.pey.api.features.transactions.infrastructure.controllers.TransactionController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionDependencies {

    @Bean
    public TransactionRepository transactionRepository(TransactionJpaRepository jpaRepository) {
        return new MySQLTransactionRepository(jpaRepository);
    }

    @Bean
    public CreateTransaction createTransaction(TransactionRepository transactionRepository,
                                               WalletRepository walletRepository,
                                               TransactionRunner transactionRunner) {
        return new CreateTransaction(transactionRepository, walletRepository, transactionRunner);
    }

    @Bean
    public GetTransactionById getTransactionById(TransactionRepository transactionRepository,
                                                 WalletRepository walletRepository) {
        return new GetTransactionById(transactionRepository, walletRepository);
    }

    @Bean
    public GetTransactionsByWallet getTransactionsByWallet(TransactionRepository transactionRepository,
                                                           WalletRepository walletRepository) {
        return new GetTransactionsByWallet(transactionRepository, walletRepository);
    }

    @Bean
    public TransactionController transactionController(CreateTransaction createTransaction,
                                                       GetTransactionById getTransactionById,
                                                       GetTransactionsByWallet getTransactionsByWallet,
                                                       RequestReader reader) {
        return new TransactionController(createTransaction, getTransactionById, getTransactionsByWallet, reader);
    }
}
