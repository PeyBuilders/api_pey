package com.pey.api.features.sales.infrastructure.adapters;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.util.concurrent.ScheduledFuture;

@RequiredArgsConstructor
public class SalesExpirationScheduler {
    private final ThreadPoolTaskScheduler scheduler;
    private final Runnable job;
    private final Duration delay;
    private ScheduledFuture<?> task;

    public void start() {
        task = scheduler.scheduleWithFixedDelay(job, delay);
    }

    public void stop() {
        if (task != null) {
            task.cancel(false);
        }
    }
}
