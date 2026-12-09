package com.pey.api.features.sales.infrastructure.adapters;

import com.pey.api.features.sales.application.usecases.ExpireSales;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.util.concurrent.ScheduledFuture;

@RequiredArgsConstructor
public class SalesExpirationScheduler {
    private final ThreadPoolTaskScheduler scheduler;
    private final ExpireSales expireSales;
    private final Duration delay;
    private ScheduledFuture<?> task;

    public void start() {
        task = scheduler.scheduleWithFixedDelay(expireSales::execute, delay);
    }

    public void stop() {
        if (task != null) {
            task.cancel(false);
        }
    }
}
