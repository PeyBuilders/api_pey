package com.pey.api.features.webhooks.domain.entities;

public record PendingWebhookEvent(String eventId, String rawBody) {
}
