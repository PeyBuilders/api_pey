package com.pey.api.features.notifications.infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.telegram")
public record TelegramProperties(String botToken, String baseUrl) {

    public boolean hasToken() {
        return botToken != null && !botToken.isBlank();
    }
}
