package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.charges.domain.gateways.WebhookSignatureVerifier;
import com.pey.api.features.webhooks.application.dto.PeyPaymentNotification;
import com.pey.api.features.webhooks.domain.entities.PaymentOutcome;
import com.pey.api.features.webhooks.domain.entities.SalePayment;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProcessPeyWebhookTest {
    private static final Clock CLOCK = Clock.fixed(
            LocalDateTime.of(2026, 12, 9, 12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @Test
    void unMontoDistintoNoMarcaLaVentaComoPagada() {
        FakeRepository repository = new FakeRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("20.00"));

        useCase.receive("evt-1", "1796817600", "signature", "{}");
        useCase.processStored("evt-1", notification());

        assertEquals(PaymentOutcome.AMOUNT_MISMATCH, repository.outcome);
        assertNull(repository.appliedOutcome);
        assertEquals("PROCESSED", repository.eventStatus);
    }

    @Test
    void unPagoPosteriorAlVencimientoSeClasificaComoTardio() {
        FakeRepository repository = new FakeRepository("EXPIRED", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        useCase.receive("evt-2", "1796817600", "signature", "{}");
        useCase.processStored("evt-2", notification());

        assertEquals(PaymentOutcome.LATE, repository.outcome);
        assertEquals(PaymentOutcome.LATE, repository.appliedOutcome);
    }

    @Test
    void unReenvioDelMismoEventoNoProcesaDosVeces() {
        FakeRepository repository = new FakeRepository("QR_SHOWN", new BigDecimal("15.00"));
        ProcessPeyWebhook useCase = createUseCase(repository, new BigDecimal("15.00"));

        useCase.receive("evt-3", "1796817600", "signature", "{}");
        useCase.processStored("evt-3", notification());
        useCase.receive("evt-3", "1796817600", "signature", "{}");
        useCase.processStored("evt-3", notification());

        assertEquals(1, repository.paymentWrites);
        assertEquals(PaymentOutcome.APPLIED, repository.outcome);
    }

    private ProcessPeyWebhook createUseCase(FakeRepository repository, BigDecimal confirmedAmount) {
        WebhookSignatureVerifier verifier = (id, timestamp, signature, body) -> true;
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
        return new ProcessPeyWebhook(verifier, gateway, repository, transactions, CLOCK);
    }

    private PeyPaymentNotification notification() {
        return new PeyPaymentNotification("codi.qr.payment_received", "txn-1", "qr-1",
                LocalDateTime.of(2026, 12, 9, 11, 59), null);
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
            return Optional.of(new SalePayment(20L, chargeId, saleAmount, saleStatus));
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
        public void applyPayment(Long saleId, PaymentOutcome paymentOutcome) {
            appliedOutcome = paymentOutcome;
        }

        @Override
        public void completeEvent(String eventId, String status, String errorMessage) {
            eventStatus = status;
        }
    }
}
