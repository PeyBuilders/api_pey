package com.pey.api.features.notifications.application.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateNotificationSettingsRequest(
        Boolean notifyEmail,

        @Size(max = 40, message = "El chat de Telegram no puede exceder 40 caracteres")
        @Pattern(regexp = "^(-?[0-9]+)?$", message = "El chat de Telegram debe ser un número (ej. 123456789) o estar vacío para quitarlo")
        String telegramChatId
) {
}
