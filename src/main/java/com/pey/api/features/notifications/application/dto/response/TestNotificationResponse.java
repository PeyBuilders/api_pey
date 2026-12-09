package com.pey.api.features.notifications.application.dto.response;

import com.pey.api.features.notifications.domain.entities.Delivery;

public record TestNotificationResponse(boolean sent, String detail) {

    public static TestNotificationResponse of(Delivery delivery) {
        return switch (delivery) {
            case DELIVERED -> new TestNotificationResponse(true, "Aviso de prueba enviado a Telegram");
            case LOGGED -> new TestNotificationResponse(false,
                    "No se envió a Telegram: revisa tu telegramChatId y TELEGRAM_BOT_TOKEN. El aviso quedó en el log");
            case FAILED -> new TestNotificationResponse(false,
                    "Telegram no respondió. Inténtalo de nuevo en un momento");
        };
    }
}
