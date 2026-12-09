package com.pey.api.features.notifications.infrastructure.adapters;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TelegramMessage(@JsonProperty("chat_id") String chatId, String text) {
}
