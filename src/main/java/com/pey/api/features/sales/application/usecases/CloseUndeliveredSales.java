package com.pey.api.features.sales.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.sales.domain.repositories.SaleExpirationRepository;
import lombok.RequiredArgsConstructor;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class CloseUndeliveredSales {

    private final SaleExpirationRepository repository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;
    private final Duration timeout;

    public int execute() {
        LocalDateTime now = LocalDateTime.now(clock);
        return transactionRunner.run(() -> repository.failUndeliveredPaidBefore(now.minus(timeout), now));
    }
}
