package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.webhooks.application.dto.request.PeyWebhookRequest;
import com.pey.api.features.webhooks.domain.entities.PaymentOutcome;
import com.pey.api.features.webhooks.domain.entities.SalePayment;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.time.Duration;
import java.time.LocalDateTime;

public class ProcessPeyWebhook {
    private static final String PAYMENT_RECEIVED = "codi.qr.payment_received";

    private final CodiGateway codiGateway;
    private final PeyWebhookRepository repository;
    private final TransactionRunner transactionRunner;
    private final Duration expirationMargin;

    public ProcessPeyWebhook(
            CodiGateway codiGateway,
            PeyWebhookRepository repository,
            TransactionRunner transactionRunner,
            Duration expirationMargin
    ) {
        this.codiGateway = codiGateway;
        this.repository = repository;
        this.transactionRunner = transactionRunner;
        this.expirationMargin = expirationMargin;
    }

    public void execute(String eventId, PeyWebhookRequest notification) {
        try {
            transactionRunner.run(() -> {
                if (repository.lockEventForProcessing(eventId)) {
                    process(eventId, notification);
                }
                return null;
            });
        } catch (RuntimeException exception) {
            String reason = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
            transactionRunner.run(() -> {
                repository.failEvent(eventId, reason);
                return null;
            });
        }
    }

    private void process(String eventId, PeyWebhookRequest notification) {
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
        if (confirmed.isEmpty() || !confirmed.get().isPaid()
                || !notification.transactionId().equals(confirmed.get().id())) {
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
        } else if ("CANCELLED".equals(sale.saleStatus())) {
            outcome = PaymentOutcome.LATE;
        } else if ("EXPIRED".equals(sale.saleStatus()) || "QR_SHOWN".equals(sale.saleStatus())) {
            LocalDateTime expirationDeadline = sale.expiresAt().plus(expirationMargin);
            boolean tooLate = notification.paidAt().isAfter(expirationDeadline)
                    || "EXPIRED".equals(sale.saleStatus()) && repository.machineHasActiveSale(sale.saleId());
            outcome = tooLate ? PaymentOutcome.LATE : PaymentOutcome.APPLIED;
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
            LocalDateTime closedAt = outcome == PaymentOutcome.LATE
                    ? sale.expiresAt().plus(expirationMargin) : null;
            repository.applyPayment(sale.saleId(), outcome, notification.paidAt(), closedAt);
        }
        repository.completeEvent(eventId, "PROCESSED", null);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
