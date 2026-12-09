package com.pey.api.features.webhooks.application.dto.request;

import java.time.LocalDateTime;

public record PeyWebhookRequest(
        String type,
        String transactionId,
        String codiQrId,
        LocalDateTime paidAt,
        String trackingKey
) {
}
