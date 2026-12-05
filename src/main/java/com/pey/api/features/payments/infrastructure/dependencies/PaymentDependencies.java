package com.pey.api.features.payments.infrastructure.dependencies;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import com.pey.api.features.payments.application.usecases.CreatePayment;
import com.pey.api.features.payments.application.usecases.GetPaymentById;
import com.pey.api.features.payments.application.usecases.GetPaymentsByWallet;
import com.pey.api.features.payments.application.usecases.RefundPayment;
import com.pey.api.features.payments.application.services.WalletTransfer;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import com.pey.api.features.payments.infrastructure.adapters.MySQLPaymentRepository;
import com.pey.api.features.payments.infrastructure.adapters.PaymentJpaRepository;
import com.pey.api.features.payments.infrastructure.controllers.PaymentController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentDependencies {

    @Bean
    public PaymentRepository paymentRepository(PaymentJpaRepository jpaRepository) {
        return new MySQLPaymentRepository(jpaRepository);
    }

    @Bean
    public WalletTransfer walletTransfer(WalletRepository walletRepository) {
        return new WalletTransfer(walletRepository);
    }

    @Bean
    public CreatePayment createPayment(PaymentRepository paymentRepository, WalletTransfer walletTransfer,
                                       TransactionRunner transactionRunner) {
        return new CreatePayment(paymentRepository, walletTransfer, transactionRunner);
    }

    @Bean
    public RefundPayment refundPayment(PaymentRepository paymentRepository, WalletRepository walletRepository,
                                       WalletTransfer walletTransfer, TransactionRunner transactionRunner) {
        return new RefundPayment(paymentRepository, walletRepository, walletTransfer, transactionRunner);
    }

    @Bean
    public GetPaymentById getPaymentById(PaymentRepository paymentRepository, WalletRepository walletRepository) {
        return new GetPaymentById(paymentRepository, walletRepository);
    }

    @Bean
    public GetPaymentsByWallet getPaymentsByWallet(PaymentRepository paymentRepository,
                                                   WalletRepository walletRepository) {
        return new GetPaymentsByWallet(paymentRepository, walletRepository);
    }

    @Bean
    public PaymentController paymentController(CreatePayment createPayment, GetPaymentById getPaymentById,
                                               GetPaymentsByWallet getPaymentsByWallet,
                                               RefundPayment refundPayment, RequestReader reader) {
        return new PaymentController(createPayment, getPaymentById, getPaymentsByWallet, refundPayment, reader);
    }
}
