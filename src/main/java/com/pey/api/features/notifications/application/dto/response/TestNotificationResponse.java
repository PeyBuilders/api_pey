package com.pey.api.features.notifications.application.dto.response;

public record TestNotificationResponse(boolean sent, String detail) {
    public static TestNotificationResponse of(boolean sent) {
        String detail = sent
                ? "Aviso de prueba enviado a Telegram"
                : "No se envió a Telegram: revisa tu telegramChatId y TELEGRAM_BOT_TOKEN. El aviso quedó en el log";
        return new TestNotificationResponse(sent, detail);
    }
}
