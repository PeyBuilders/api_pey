package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.features.webhooks.application.services.PeyNotificationParser;
import com.pey.api.features.webhooks.domain.entities.PendingWebhookEvent;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;

public class RetryPendingPeyWebhooks {
    private static final int BATCH_SIZE = 20;

    private final PeyWebhookRepository repository;
    private final PeyNotificationParser parser;
    private final ProcessPeyWebhook processPeyWebhook;

    public RetryPendingPeyWebhooks(
            PeyWebhookRepository repository,
            PeyNotificationParser parser,
            ProcessPeyWebhook processPeyWebhook
    ) {
        this.repository = repository;
        this.parser = parser;
        this.processPeyWebhook = processPeyWebhook;
    }

    public void execute() {
        for (PendingWebhookEvent event : repository.findRetryable(BATCH_SIZE)) {
            processPeyWebhook.execute(event.eventId(), parser.parse(event.rawBody()));
        }
    }
}
