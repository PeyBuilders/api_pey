package com.pey.api.features.webhooks.infrastructure.controllers;

import com.pey.api.features.webhooks.application.dto.request.PeyWebhookRequest;
import com.pey.api.features.webhooks.application.services.PeyNotificationParser;
import com.pey.api.features.webhooks.application.usecases.ProcessPeyWebhook;
import com.pey.api.features.webhooks.application.usecases.ReceivePeyWebhook;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class PeyWebhookController {
    private final ReceivePeyWebhook receivePeyWebhook;
    private final ProcessPeyWebhook processPeyWebhook;
    private final PeyNotificationParser parser;
    private final TaskExecutor taskExecutor;

    public ServerResponse receive(ServerRequest request) throws Exception {
        String rawBody = request.body(String.class);
        String eventId = request.headers().firstHeader("webhook-id");
        PeyWebhookRequest notification = parser.parse(rawBody);

        receivePeyWebhook.execute(
                eventId,
                request.headers().firstHeader("webhook-timestamp"),
                request.headers().firstHeader("webhook-signature"),
                rawBody
        );
        taskExecutor.execute(() -> processPeyWebhook.execute(eventId, notification));
        return ServerResponse.status(HttpStatus.ACCEPTED).build();
    }
}
