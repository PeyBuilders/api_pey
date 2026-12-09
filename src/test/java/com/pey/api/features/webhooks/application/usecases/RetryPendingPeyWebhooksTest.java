package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.webhooks.application.dto.request.PeyWebhookRequest;
import com.pey.api.features.webhooks.domain.entities.PaymentOutcome;
import com.pey.api.features.webhooks.domain.entities.PendingWebhookEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RetryPendingPeyWebhooksTest {

    private final InMemoryPeyWebhookRepository repository =
            new InMemoryPeyWebhookRepository("QR_SHOWN", new BigDecimal("15.00"));

    private RetryPendingPeyWebhooks retry() {
        CodiGateway gateway = new CodiGateway() {
            @Override
            public CodiQr createQr(BigDecimal amount, String concept, int expirationSeconds, Map<String, String> metadata) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Optional<CodiTransaction> findTransaction(String transactionId) {
                return Optional.of(new CodiTransaction(transactionId, "PAID", new BigDecimal("15.00"),
                        new BigDecimal("15.00")));
            }
        };
        ProcessPeyWebhook process = new ProcessPeyWebhook(gateway, repository, new DirectTransactionRunner(),
                Duration.ofSeconds(15));
        return new RetryPendingPeyWebhooks(repository, rawBody -> new PeyWebhookRequest("codi.qr.payment_received",
                "txn-1", "qr-1", LocalDateTime.of(2026, 12, 9, 11, 59), null), process);
    }

    @Test
    void reprocesaLosEventosQueQuedaronPendientes() {
        repository.eventStatus = "ERROR";
        repository.pending.add(new PendingWebhookEvent("evt-1", "{}"));

        retry().execute();

        assertEquals("PROCESSED", repository.eventStatus);
        assertEquals(PaymentOutcome.APPLIED, repository.appliedOutcome);
    }

    @Test
    void sinPendientesNoHaceNada() {
        retry().execute();

        assertNull(repository.eventStatus);
        assertNull(repository.appliedOutcome);
    }
}
