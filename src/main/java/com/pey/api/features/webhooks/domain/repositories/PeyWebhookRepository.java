package com.pey.api.features.webhooks.domain.repositories;

import com.pey.api.features.webhooks.domain.entities.PaymentOutcome;
import com.pey.api.features.webhooks.domain.entities.PendingWebhookEvent;
import com.pey.api.features.webhooks.domain.entities.SalePayment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PeyWebhookRepository {
    boolean saveReceived(String eventId, long timestamp, String signature, String rawBody);

    void saveRejected(String eventId, long timestamp, String signature, String rawBody);

    boolean lockEventForProcessing(String eventId);

    Optional<Long> findChargeId(String codiQrId);

    void linkEventToCharge(String eventId, Long chargeId);

    Optional<SalePayment> lockSaleByChargeId(Long chargeId);

    boolean hasMainPayment(Long chargeId);

    boolean machineHasActiveSale(Long saleId);

    boolean savePayment(Long chargeId, String transactionId, BigDecimal amount, BigDecimal totalAmount,
                        String trackingKey, LocalDateTime paidAt, PaymentOutcome outcome);

    void applyPayment(Long saleId, PaymentOutcome outcome, LocalDateTime paidAt, LocalDateTime closedAt);

    void completeEvent(String eventId, String status, String errorMessage);

    void failEvent(String eventId, String errorMessage);

    List<PendingWebhookEvent> findRetryable(int limit);
}
