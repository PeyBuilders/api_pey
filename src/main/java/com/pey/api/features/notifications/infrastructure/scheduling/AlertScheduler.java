package com.pey.api.features.notifications.infrastructure.scheduling;

import com.pey.api.features.notifications.application.usecases.CheckAlerts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@RequiredArgsConstructor
public class AlertScheduler {

    private final ThreadPoolTaskScheduler scheduler;
    private final CheckAlerts checkAlerts;
    private final Duration delay;
    private ScheduledFuture<?> task;

    public void start() {
        task = scheduler.scheduleWithFixedDelay(this::run, delay);
    }

    public void stop() {
        if (task != null) {
            task.cancel(false);
        }
    }

    private void run() {
        try {
            checkAlerts.execute();
        } catch (RuntimeException e) {
            log.error("Falló la revisión de avisos", e);
        }
    }
}
