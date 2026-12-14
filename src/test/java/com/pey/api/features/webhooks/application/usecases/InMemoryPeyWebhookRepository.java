package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.features.webhooks.domain.entities.PaymentOutcome;
import com.pey.api.features.webhooks.domain.entities.PendingWebhookEvent;
import com.pey.api.features.webhooks.domain.entities.SalePayment;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class InMemoryPeyWebhookRepository implements PeyWebhookRepository {

    boolean machineBusy;
    private final String saleStatus;
    private final BigDecimal saleAmount;
    String eventStatus;
    String errorMessage;
    String rejectedBody;
    PaymentOutcome outcome;
    PaymentOutcome appliedOutcome;
    LocalDateTime appliedPaidAt;
    int paymentWrites;
    final List<PendingWebhookEvent> pending = new ArrayList<>();

    InMemoryPeyWebhookRepository(String saleStatus, BigDecimal saleAmount) {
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
        rejectedBody = rawBody;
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
    public void applyPayment(Long saleId, PaymentOutcome paymentOutcome, LocalDateTime paidAt, LocalDateTime closedAt) {
        appliedOutcome = paymentOutcome;
        appliedPaidAt = paidAt;
    }

    @Override
    public void completeEvent(String eventId, String status, String message) {
        eventStatus = status;
        errorMessage = message;
    }

    @Override
    public void failEvent(String eventId, String message) {
        eventStatus = "ERROR";
        errorMessage = message;
    }

    @Override
    public List<PendingWebhookEvent> findRetryable(int limit) {
        return pending;
    }

    @Override
    public boolean machineHasActiveSale(Long saleId) {
        return machineBusy;
    }
}
