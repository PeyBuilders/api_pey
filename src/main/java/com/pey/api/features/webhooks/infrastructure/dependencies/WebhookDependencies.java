package com.pey.api.features.webhooks.infrastructure.dependencies;

import tools.jackson.databind.ObjectMapper;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.charges.domain.gateways.WebhookSignatureVerifier;
import com.pey.api.features.webhooks.application.usecases.ProcessPeyWebhook;
import com.pey.api.features.webhooks.application.usecases.ReceivePeyWebhook;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;
import com.pey.api.features.webhooks.infrastructure.adapters.MySQLPeyWebhookRepository;
import com.pey.api.features.webhooks.infrastructure.controllers.PeyWebhookController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class WebhookDependencies {
    @Bean
    public MySQLPeyWebhookRepository mySQLPeyWebhookRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLPeyWebhookRepository(jdbcTemplate);
    }

    @Bean
    public PeyWebhookRepository peyWebhookRepository(MySQLPeyWebhookRepository repository) {
        return repository;
    }

    @Bean
    public ReceivePeyWebhook receivePeyWebhook(
            WebhookSignatureVerifier signatureVerifier,
            PeyWebhookRepository repository,
            TransactionRunner transactionRunner,
            Clock clock
    ) {
        return new ReceivePeyWebhook(signatureVerifier, repository, transactionRunner, clock);
    }

    @Bean
    public ProcessPeyWebhook processPeyWebhook(
            CodiGateway codiGateway,
            PeyWebhookRepository repository,
            TransactionRunner transactionRunner,
            @Value("${app.sales.expiration.margin-seconds:15}") long marginSeconds
    ) {
        return new ProcessPeyWebhook(codiGateway, repository, transactionRunner, Duration.ofSeconds(marginSeconds));
    }

    @Bean
    public TaskExecutor webhookTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("pey-webhook-");
        return executor;
    }

    @Bean
    public PeyWebhookController peyWebhookController(
            ReceivePeyWebhook receivePeyWebhook,
            ProcessPeyWebhook processPeyWebhook,
            ObjectMapper objectMapper,
            TaskExecutor webhookTaskExecutor
    ) {
        return new PeyWebhookController(receivePeyWebhook, processPeyWebhook, objectMapper, webhookTaskExecutor);
    }
}
