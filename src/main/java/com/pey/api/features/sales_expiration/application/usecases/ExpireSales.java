package com.pey.api.features.sales_expiration.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.sales_expiration.domain.repositories.SaleExpirationRepository;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class ExpireSales {
    private final SaleExpirationRepository repository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;
    private final Duration margin;

    public int execute() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime expirationCutoff = now.minus(margin);
        return transactionRunner.run(() -> repository.expireQrShownBefore(expirationCutoff, now));
    }
}
