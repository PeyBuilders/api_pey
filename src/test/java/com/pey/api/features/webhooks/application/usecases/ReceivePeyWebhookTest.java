package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReceivePeyWebhookTest {

    private final InMemoryPeyWebhookRepository repository =
            new InMemoryPeyWebhookRepository("QR_SHOWN", new BigDecimal("15.00"));
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-09T12:00:00Z"), ZoneOffset.UTC);

    private ReceivePeyWebhook receive(boolean validSignature) {
        return new ReceivePeyWebhook((id, timestamp, signature, body) -> validSignature, repository,
                new DirectTransactionRunner(), clock);
    }

    @Test
    void conFirmaValidaGuardaElEventoComoRecibido() {
        receive(true).execute("evt-1", "1796817600", "v1,abc", "{}");

        assertEquals("RECEIVED", repository.eventStatus);
    }

    @Test
    void conFirmaInvalidaRechazaYNoGuardaComoRecibido() {
        assertThrows(UnauthorizedException.class, () -> receive(false).execute("evt-1", "1796817600", "v1,x", "{}"));

        assertEquals("REJECTED", repository.eventStatus);
    }

    @Test
    void unBodyRechazadoMuyGrandeSeGuardaRecortado() {
        String huge = "x".repeat(50_000);

        assertThrows(UnauthorizedException.class, () -> receive(false).execute("evt-1", "1796817600", "v1,x", huge));

        assertEquals(2000, repository.rejectedBody.length());
    }

    @Test
    void conTimestampInvalidoUsaLaHoraDelServidor() {
        receive(true).execute("evt-1", "no-es-numero", "v1,abc", "{}");

        assertEquals("RECEIVED", repository.eventStatus);
    }
}
