package com.pey.api.features.charges.infrastructure.dependencies;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.charges.application.usecases.CreateQr;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.charges.domain.gateways.WebhookSignatureVerifier;
import com.pey.api.features.charges.infrastructure.adapters.PeyCodiGateway;
import com.pey.api.features.charges.infrastructure.adapters.StandardWebhookVerifier;
import com.pey.api.features.charges.infrastructure.controllers.ChargeController;
import com.pey.api.features.charges.infrastructure.properties.PeyProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

@Configuration
@EnableConfigurationProperties(PeyProperties.class)
public class ChargeDependencies {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public CodiGateway codiGateway(PeyProperties properties, Clock clock) {
        HttpClient httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(15));
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
        return new PeyCodiGateway(restClient, properties, clock);
    }

    @Bean
    public WebhookSignatureVerifier webhookSignatureVerifier(PeyProperties properties, Clock clock) {
        return new StandardWebhookVerifier(properties.webhookSecret(), clock);
    }

    @Bean
    public CreateQr createQr(CodiGateway codiGateway) {
        return new CreateQr(codiGateway);
    }

    @Bean
    public ChargeController chargeController(CreateQr createQr, RequestReader reader) {
        return new ChargeController(createQr, reader);
    }
}
