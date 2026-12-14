package com.pey.api.features.notifications.application.dto.response;

import com.pey.api.features.notifications.domain.entities.Delivery;

public record TestNotificationResponse(boolean sent, String detail) {

    public static TestNotificationResponse of(Delivery delivery) {
        return switch (delivery) {
            case DELIVERED -> new TestNotificationResponse(true, "Aviso de prueba enviado");
            case LOGGED -> new TestNotificationResponse(false,
                    "No se envió: activa el correo o revisa tu telegramChatId y la configuración del servidor. El aviso quedó en el log");
            case FAILED -> new TestNotificationResponse(false,
                    "El envío falló. Inténtalo de nuevo en un momento");
        };
    }
}
