package com.pey.api.features.webhooks.application.dto;

import java.time.LocalDateTime;

public record PeyPaymentNotification(
        String type,
        String transactionId,
        String codiQrId,
        LocalDateTime paidAt,
        String trackingKey
) {
}
