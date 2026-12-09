package com.pey.api.features.sales_expiration.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.sales_expiration.domain.repositories.SaleExpirationRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ExpireSalesTest {
    private final SaleExpirationRepository repository = mock(SaleExpirationRepository.class);
    private final TransactionRunner transactionRunner = new TransactionRunner() {
        @Override
        public <T> T run(java.util.function.Supplier<T> action) {
            return action.get();
        }
    };
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-09T08:00:00Z"), ZoneOffset.UTC);
    private final ExpireSales useCase = new ExpireSales(repository, transactionRunner, clock, Duration.ofSeconds(15));

    @Test
    void venceSoloQrQueSuperoLaFechaMasElMargen() {
        LocalDateTime now = LocalDateTime.now(clock);
        when(repository.expireQrShownBefore(now.minusSeconds(15), now)).thenReturn(3);

        int expired = useCase.execute();

        assertEquals(3, expired);
        verify(repository).expireQrShownBefore(now.minusSeconds(15), now);
    }
}
