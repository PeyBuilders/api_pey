package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.charges.domain.gateways.WebhookSignatureVerifier;
import com.pey.api.features.webhooks.application.dto.PeyPaymentNotification;
import com.pey.api.features.webhooks.domain.entities.PaymentOutcome;
import com.pey.api.features.webhooks.domain.entities.SalePayment;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

public class ProcessPeyWebhook {
    private static final String PAYMENT_RECEIVED = "codi.qr.payment_received";

    private final WebhookSignatureVerifier signatureVerifier;
    private final CodiGateway codiGateway;
    private final PeyWebhookRepository repository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public ProcessPeyWebhook(
            WebhookSignatureVerifier signatureVerifier,
            CodiGateway codiGateway,
            PeyWebhookRepository repository,
            TransactionRunner transactionRunner,
            Clock clock
    ) {
        this.signatureVerifier = signatureVerifier;
        this.codiGateway = codiGateway;
        this.repository = repository;
        this.transactionRunner = transactionRunner;
        this.clock = clock;
    }

    public void receive(String eventId, String timestamp, String signature, String rawBody) {
        long sentAt = parseTimestamp(timestamp);
        if (!signatureVerifier.isValid(eventId, timestamp, signature, rawBody)) {
            repository.saveRejected(eventId, sentAt, signature, rawBody);
            throw new UnauthorizedException("La firma del webhook de Pey no es válida");
        }

        transactionRunner.run(() -> {
            repository.saveReceived(eventId, sentAt, signature, rawBody);
            return null;
        });
    }

    public void processStored(String eventId, PeyPaymentNotification notification) {
        transactionRunner.run(() -> {
            if (repository.lockEventForProcessing(eventId)) {
                process(eventId, notification);
            }
            return null;
        });
    }

    private void process(String eventId, PeyPaymentNotification notification) {
        if (notification == null || !PAYMENT_RECEIVED.equals(notification.type())
                || isBlank(notification.transactionId()) || isBlank(notification.codiQrId())
                || notification.paidAt() == null) {
            repository.completeEvent(eventId, "IGNORED", "El aviso no corresponde a un pago CoDi válido");
            return;
        }

        Optional<Long> chargeId = repository.findChargeId(notification.codiQrId());
        if (chargeId.isEmpty()) {
            repository.completeEvent(eventId, "IGNORED", "No se encontró el cobro CoDi asociado");
            return;
        }

        repository.linkEventToCharge(eventId, chargeId.get());
        Optional<CodiTransaction> confirmed = codiGateway.findTransaction(notification.transactionId());
        if (confirmed.isEmpty() || !confirmed.get().isPaid()) {
            repository.completeEvent(eventId, "IGNORED", "Pey no confirmó la transacción como pagada");
            return;
        }

        CodiTransaction transaction = confirmed.get();
        SalePayment sale = repository.lockSaleByChargeId(chargeId.get()).orElse(null);
        if (sale == null) {
            repository.completeEvent(eventId, "IGNORED", "No se encontró la venta asociada al cobro");
            return;
        }

        PaymentOutcome outcome;
        if (transaction.baseAmount() == null || transaction.baseAmount().compareTo(sale.saleAmount()) != 0) {
            outcome = PaymentOutcome.AMOUNT_MISMATCH;
        } else if (repository.hasMainPayment(chargeId.get())) {
            outcome = PaymentOutcome.DUPLICATE;
        } else if ("EXPIRED".equals(sale.saleStatus())) {
            outcome = PaymentOutcome.LATE;
        } else if ("QR_SHOWN".equals(sale.saleStatus())) {
            outcome = PaymentOutcome.APPLIED;
        } else {
            outcome = PaymentOutcome.DUPLICATE;
        }

        BigDecimal totalAmount = transaction.totalAmount() == null
                ? transaction.baseAmount() : transaction.totalAmount();
        boolean saved = repository.savePayment(chargeId.get(), transaction.id(),
                transaction.baseAmount(), totalAmount, notification.trackingKey(),
                notification.paidAt(), outcome);

        if (!saved) {
            repository.completeEvent(eventId, "PROCESSED", "La transacción ya había sido registrada");
            return;
        }

        if (outcome == PaymentOutcome.APPLIED || outcome == PaymentOutcome.LATE) {
            repository.applyPayment(sale.saleId(), outcome);
        }
        repository.completeEvent(eventId, "PROCESSED", null);
    }

    private long parseTimestamp(String timestamp) {
        try {
            return Long.parseLong(timestamp);
        } catch (NumberFormatException | NullPointerException exception) {
            return clock.instant().getEpochSecond();
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
