package com.pey.api.features.sales_expiration.infrastructure.dependencies;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.sales_expiration.application.usecases.ExpireSales;
import com.pey.api.features.sales_expiration.domain.repositories.SaleExpirationRepository;
import com.pey.api.features.sales_expiration.infrastructure.adapters.MySQLSaleExpirationRepository;
import com.pey.api.features.sales_expiration.infrastructure.scheduling.SalesExpirationScheduler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.Duration;

@Configuration
@EnableScheduling
public class SalesExpirationDependencies {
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
    public SalesExpirationScheduler salesExpirationScheduler(ExpireSales expireSales) {
        return new SalesExpirationScheduler(expireSales);
    }
}
