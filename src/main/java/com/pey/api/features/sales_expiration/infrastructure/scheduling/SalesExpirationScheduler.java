package com.pey.api.features.sales_expiration.infrastructure.scheduling;

import com.pey.api.features.sales_expiration.application.usecases.ExpireSales;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;

@RequiredArgsConstructor
public class SalesExpirationScheduler {
    private final ExpireSales expireSales;

    @Scheduled(fixedDelayString = "${app.sales.expiration.poll-interval:5000}")
    public void expireSales() {
        expireSales.execute();
    }
}
