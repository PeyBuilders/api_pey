package com.pey.api.features.webhooks.application.services;

import com.pey.api.features.webhooks.application.dto.request.PeyWebhookRequest;

public interface PeyNotificationParser {
    PeyWebhookRequest parse(String rawBody);
}
