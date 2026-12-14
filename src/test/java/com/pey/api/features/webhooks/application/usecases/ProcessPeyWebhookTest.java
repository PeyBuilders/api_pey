package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.exceptions.PaymentProviderException;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.webhooks.application.dto.request.PeyWebhookRequest;
import com.pey.api.features.webhooks.domain.entities.PaymentOutcome;
import com.pey.api.features.webhooks.domain.entities.SalePayment;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProcessPeyWebhookTest {
    @Test
    void unMontoDistintoNoMarcaLaVentaComoPagada() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("20.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-1", notification());

        assertEquals(PaymentOutcome.AMOUNT_MISMATCH, repository.outcome);
        assertNull(repository.appliedOutcome);
        assertEquals("PROCESSED", repository.eventStatus);
    }

    @Test
    void unPagoConMontoCorrectoMarcaLaVentaComoPagada() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-applied", notification());

        assertEquals(PaymentOutcome.APPLIED, repository.outcome);
        assertEquals(PaymentOutcome.APPLIED, repository.appliedOutcome);
    }

    @Test
    void unPagoPosteriorAlVencimientoSeClasificaComoTardio() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("EXPIRED", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-2", notification(LocalDateTime.of(2026, 12, 9, 12, 1)));

        assertEquals(PaymentOutcome.LATE, repository.outcome);
        assertEquals(PaymentOutcome.LATE, repository.appliedOutcome);
    }

    @Test
    void unPagoHechoAntesDelLimiteSigueAplicandoseAunqueElJobYaVencioLaVenta() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("EXPIRED", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-timely", notification(LocalDateTime.of(2026, 12, 9, 12, 0, 10)));

        assertEquals(PaymentOutcome.APPLIED, repository.outcome);
        assertEquals(PaymentOutcome.APPLIED, repository.appliedOutcome);
    }

    @Test
    void unReenvioDelMismoEventoNoProcesaDosVeces() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-3", notification());
        useCase.execute("evt-3", notification());

        assertEquals(1, repository.paymentWrites);
        assertEquals(PaymentOutcome.APPLIED, repository.outcome);
    }

    @Test
    void siPeyFallaAlConfirmarElEventoQuedaEnErrorParaReintentar() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createFailingUseCase(repository);

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-fail", notification());

        assertEquals("ERROR", repository.eventStatus);
        assertEquals("Pey no responde", repository.errorMessage);
        assertNull(repository.appliedOutcome);
    }

    @Test
    void unEventoEnErrorSePuedeProcesarDeNuevo() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("QR_SHOWN", new BigDecimal("15.00"));
        repository.eventStatus = "RECEIVED";
        createFailingUseCase(repository).execute("evt-retry", notification());

        createUseCase(repository, new BigDecimal("15.00")).execute("evt-retry", notification());

        assertEquals("PROCESSED", repository.eventStatus);
        assertEquals(PaymentOutcome.APPLIED, repository.appliedOutcome);
    }

    @Test
    void laVentaSeMarcaPagadaConLaHoraDelPagoDePey() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));
        LocalDateTime paidAt = LocalDateTime.of(2026, 12, 9, 11, 58);

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-paid-at", notification(paidAt));

        assertEquals(paidAt, repository.appliedPaidAt);
    }

    @Test
    void unPagoDeUnaVentaCanceladaQuedaComoDevolucionPendiente() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("CANCELLED", new BigDecimal("15.00"));
        repository.machineBusy = false;
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-cancelled", notification(LocalDateTime.of(2026, 12, 9, 11, 59)));

        assertEquals(PaymentOutcome.LATE, repository.appliedOutcome);
    }

    @Test
    void unPagoATiempoSeDevuelveSiLaMaquinaYaEstaEnOtraVenta() {
        InMemoryPeyWebhookRepository repository = new InMemoryPeyWebhookRepository("EXPIRED", new BigDecimal("15.00"));
        repository.machineBusy = true;
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-expired", notification(LocalDateTime.of(2026, 12, 9, 11, 59)));

        assertEquals(PaymentOutcome.LATE, repository.appliedOutcome);
    }

    private ProcessPeyWebhook createFailingUseCase(InMemoryPeyWebhookRepository repository) {
        CodiGateway gateway = new CodiGateway() {
            @Override
            public com.pey.api.features.charges.domain.entities.CodiQr createQr(
                    BigDecimal amount, String concept, int expirationSeconds, java.util.Map<String, String> metadata) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Optional<CodiTransaction> findTransaction(String transactionId) {
                throw new PaymentProviderException("Pey no responde");
            }
        };
        return new ProcessPeyWebhook(gateway, repository, new DirectTransactionRunner(), Duration.ofSeconds(15));
    }

    private ProcessPeyWebhook createUseCase(InMemoryPeyWebhookRepository repository, BigDecimal confirmedAmount) {
        CodiGateway gateway = new CodiGateway() {
            @Override
            public com.pey.api.features.charges.domain.entities.CodiQr createQr(
                    BigDecimal amount, String concept, int expirationSeconds, java.util.Map<String, String> metadata) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Optional<CodiTransaction> findTransaction(String transactionId) {
                return Optional.of(new CodiTransaction(transactionId, "PAID", confirmedAmount, confirmedAmount));
            }
        };
        TransactionRunner transactions = new TransactionRunner() {
            @Override
            public <T> T run(Supplier<T> action) {
                return action.get();
            }
        };
        return new ProcessPeyWebhook(gateway, repository, transactions, Duration.ofSeconds(15));
    }

    private PeyWebhookRequest notification() {
        return notification(LocalDateTime.of(2026, 12, 9, 11, 59));
    }

    private PeyWebhookRequest notification(LocalDateTime paidAt) {
        return new PeyWebhookRequest("codi.qr.payment_received", "txn-1", "qr-1", paidAt, null);
    }
}
