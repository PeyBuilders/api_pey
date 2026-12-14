package com.pey.api.features.sales.infrastructure.dependencies;

import com.pey.api.features.sales.application.usecases.CloseUndeliveredSales;
import com.pey.api.features.sales.application.usecases.DiscardAbandonedSales;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.sales.application.usecases.ExpireSales;
import com.pey.api.features.sales.domain.repositories.SaleExpirationRepository;
import com.pey.api.features.sales.infrastructure.adapters.MySQLSaleExpirationRepository;
import com.pey.api.features.sales.infrastructure.adapters.SalesExpirationScheduler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Clock;
import java.time.Duration;

@Configuration
public class SalesExpirationDependencies {

    private static final Duration ABANDONED_AFTER = Duration.ofSeconds(60);
    @Bean
    public SaleExpirationRepository saleExpirationRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLSaleExpirationRepository(jdbcTemplate);
    }

    @Bean
    public ExpireSales expireSales(
            SaleExpirationRepository repository,
            TransactionRunner transactionRunner,
            Clock clock,
            @Value("${app.sales.expiration.margin-seconds:15}") long marginSeconds
    ) {
        return new ExpireSales(repository, transactionRunner, clock, Duration.ofSeconds(marginSeconds));
    }

    @Bean
    public DiscardAbandonedSales discardAbandonedSales(
            SaleExpirationRepository repository,
            TransactionRunner transactionRunner,
            Clock clock
    ) {
        return new DiscardAbandonedSales(repository, transactionRunner, clock, ABANDONED_AFTER);
    }

    @Bean
    public CloseUndeliveredSales closeUndeliveredSales(
            SaleExpirationRepository repository,
            TransactionRunner transactionRunner,
            Clock clock,
            @Value("${app.sales.delivery.timeout-seconds:300}") long timeoutSeconds
    ) {
        return new CloseUndeliveredSales(repository, transactionRunner, clock, Duration.ofSeconds(timeoutSeconds));
    }

    @Bean
    public ThreadPoolTaskScheduler salesExpirationTaskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("sales-expiration-");
        return scheduler;
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public SalesExpirationScheduler salesExpirationScheduler(
            ThreadPoolTaskScheduler salesExpirationTaskScheduler,
            ExpireSales expireSales,
            DiscardAbandonedSales discardAbandonedSales,
            CloseUndeliveredSales closeUndeliveredSales,
            @Value("${app.sales.expiration.poll-interval:5000}") long pollIntervalMillis
    ) {
        return new SalesExpirationScheduler(salesExpirationTaskScheduler, () -> {
            expireSales.execute();
            discardAbandonedSales.execute();
            closeUndeliveredSales.execute();
        }, Duration.ofMillis(pollIntervalMillis));
    }
}
