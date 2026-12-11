package com.pey.api.features.recommendations.infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.groq")
public record GroqProperties(String baseUrl, String apiKey, String model) {

    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }
}
