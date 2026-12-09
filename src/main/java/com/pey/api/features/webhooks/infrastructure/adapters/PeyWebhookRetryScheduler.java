package com.pey.api.features.webhooks.infrastructure.adapters;

import com.pey.api.features.webhooks.application.usecases.RetryPendingPeyWebhooks;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.util.concurrent.ScheduledFuture;

@RequiredArgsConstructor
public class PeyWebhookRetryScheduler {
    private final ThreadPoolTaskScheduler scheduler;
    private final RetryPendingPeyWebhooks retryPendingPeyWebhooks;
    private final Duration delay;
    private ScheduledFuture<?> task;

    public void start() {
        task = scheduler.scheduleWithFixedDelay(retryPendingPeyWebhooks::execute, delay);
    }

    public void stop() {
        if (task != null) {
            task.cancel(false);
        }
    }
}
