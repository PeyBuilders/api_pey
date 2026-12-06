package com.pey.api.features.charges.domain.gateways;

public interface WebhookSignatureVerifier {
    boolean isValid(String webhookId, String timestamp, String signature, String rawBody);
}
