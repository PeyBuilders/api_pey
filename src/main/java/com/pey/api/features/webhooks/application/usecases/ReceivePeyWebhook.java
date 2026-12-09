package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.gateways.WebhookSignatureVerifier;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;

import java.time.Clock;

public class ReceivePeyWebhook {
    private static final int REJECTED_BODY_LIMIT = 2000;

    private final WebhookSignatureVerifier signatureVerifier;
    private final PeyWebhookRepository repository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public ReceivePeyWebhook(
            WebhookSignatureVerifier signatureVerifier,
            PeyWebhookRepository repository,
            TransactionRunner transactionRunner,
            Clock clock
    ) {
        this.signatureVerifier = signatureVerifier;
        this.repository = repository;
        this.transactionRunner = transactionRunner;
        this.clock = clock;
    }

    public void execute(String eventId, String timestamp, String signature, String rawBody) {
        long sentAt = parseTimestamp(timestamp);
        if (!signatureVerifier.isValid(eventId, timestamp, signature, rawBody)) {
            repository.saveRejected(eventId, sentAt, signature, abbreviate(rawBody));
            throw new UnauthorizedException("La firma del webhook de Pey no es válida");
        }

        transactionRunner.run(() -> {
            repository.saveReceived(eventId, sentAt, signature, rawBody);
            return null;
        });
    }

    private long parseTimestamp(String timestamp) {
        try {
            return Long.parseLong(timestamp);
        } catch (NumberFormatException | NullPointerException exception) {
            return clock.instant().getEpochSecond();
        }
    }

    private String abbreviate(String rawBody) {
        if (rawBody == null || rawBody.length() <= REJECTED_BODY_LIMIT) {
            return rawBody;
        }
        return rawBody.substring(0, REJECTED_BODY_LIMIT);
    }
}
