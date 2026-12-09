package com.pey.api.features.notifications.infrastructure.scheduling;

import com.pey.api.features.notifications.application.usecases.CheckAlerts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;

@Slf4j
@RequiredArgsConstructor
public class AlertScheduler {

    private final CheckAlerts checkAlerts;

    @Scheduled(fixedDelayString = "${app.notifications.poll-interval:15000}",
            initialDelayString = "${app.notifications.initial-delay:5000}")
    public void checkAlerts() {
        try {
            checkAlerts.execute();
        } catch (RuntimeException e) {
            log.error("Falló la revisión de avisos", e);
        }
    }
}
