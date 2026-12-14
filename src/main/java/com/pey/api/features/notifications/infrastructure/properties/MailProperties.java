package com.pey.api.features.notifications.infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(String host, int port, String username, String password, String from) {

    public boolean hasHost() {
        return host != null && !host.isBlank();
    }

    public String sender() {
        return from == null || from.isBlank() ? username : from;
    }
}
