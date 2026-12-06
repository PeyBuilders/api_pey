package com.pey.api.features.charges.infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.pey")
public record PeyProperties(String baseUrl, String apiKey, String webhookSecret) {

    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }
}
