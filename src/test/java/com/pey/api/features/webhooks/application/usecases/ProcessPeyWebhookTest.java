package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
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
        FakeRepository repository = new FakeRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("20.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-1", notification());

        assertEquals(PaymentOutcome.AMOUNT_MISMATCH, repository.outcome);
        assertNull(repository.appliedOutcome);
        assertEquals("PROCESSED", repository.eventStatus);
    }

    @Test
    void unPagoConMontoCorrectoMarcaLaVentaComoPagada() {
        FakeRepository repository = new FakeRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-applied", notification());

        assertEquals(PaymentOutcome.APPLIED, repository.outcome);
        assertEquals(PaymentOutcome.APPLIED, repository.appliedOutcome);
    }

    @Test
    void unPagoPosteriorAlVencimientoSeClasificaComoTardio() {
        FakeRepository repository = new FakeRepository("EXPIRED", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-2", notification(LocalDateTime.of(2026, 12, 9, 12, 1)));

        assertEquals(PaymentOutcome.LATE, repository.outcome);
        assertEquals(PaymentOutcome.LATE, repository.appliedOutcome);
    }

    @Test
    void unPagoHechoAntesDelLimiteSigueAplicandoseAunqueElJobYaVencioLaVenta() {
        FakeRepository repository = new FakeRepository("EXPIRED", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-timely", notification(LocalDateTime.of(2026, 12, 9, 12, 0, 10)));

        assertEquals(PaymentOutcome.APPLIED, repository.outcome);
        assertEquals(PaymentOutcome.APPLIED, repository.appliedOutcome);
    }

    @Test
    void unReenvioDelMismoEventoNoProcesaDosVeces() {
        FakeRepository repository = new FakeRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        repository.eventStatus = "RECEIVED";
        useCase.execute("evt-3", notification());
        useCase.execute("evt-3", notification());

        assertEquals(1, repository.paymentWrites);
        assertEquals(PaymentOutcome.APPLIED, repository.outcome);
    }

    private ProcessPeyWebhook createUseCase(FakeRepository repository, BigDecimal confirmedAmount) {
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

    private static class FakeRepository implements PeyWebhookRepository {
        private final String saleStatus;
        private final BigDecimal saleAmount;
        private String eventStatus;
        private PaymentOutcome outcome;
        private PaymentOutcome appliedOutcome;
        private int paymentWrites;

        private FakeRepository(String saleStatus, BigDecimal saleAmount) {
            this.saleStatus = saleStatus;
            this.saleAmount = saleAmount;
        }

        @Override
        public boolean saveReceived(String eventId, long timestamp, String signature, String rawBody) {
            if (eventStatus != null) {
                return false;
            }
            eventStatus = "RECEIVED";
            return true;
        }

        @Override
        public void saveRejected(String eventId, long timestamp, String signature, String rawBody) {
            eventStatus = "REJECTED";
        }

        @Override
        public boolean lockEventForProcessing(String eventId) {
            return "RECEIVED".equals(eventStatus) || "ERROR".equals(eventStatus);
        }

        @Override
        public Optional<Long> findChargeId(String codiQrId) {
            return Optional.of(10L);
        }

        @Override
        public void linkEventToCharge(String eventId, Long chargeId) {
        }

        @Override
        public Optional<SalePayment> lockSaleByChargeId(Long chargeId) {
            return Optional.of(new SalePayment(20L, chargeId, saleAmount, saleStatus, LocalDateTime.of(2026, 12, 9, 12, 0)));
        }

        @Override
        public boolean hasMainPayment(Long chargeId) {
            return outcome == PaymentOutcome.APPLIED || outcome == PaymentOutcome.LATE;
        }

        @Override
        public boolean savePayment(Long chargeId, String transactionId, BigDecimal amount, BigDecimal totalAmount,
                                   String trackingKey, LocalDateTime paidAt, PaymentOutcome paymentOutcome) {
            paymentWrites++;
            outcome = paymentOutcome;
            return true;
        }

        @Override
        public void applyPayment(Long saleId, PaymentOutcome paymentOutcome, LocalDateTime closedAt) {
            appliedOutcome = paymentOutcome;
        }

        @Override
        public void completeEvent(String eventId, String status, String errorMessage) {
            eventStatus = status;
        }
    }
}
