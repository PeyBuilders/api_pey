package com.pey.api.features.notifications.application;

import com.pey.api.features.notifications.application.dto.request.UpdateNotificationSettingsRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateNotificationSettingsRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private int violations(String chat) {
        return validator.validate(new UpdateNotificationSettingsRequest(true, chat)).size();
    }

    @Test
    void aceptaUnChatNumericoUnGrupoNegativoYElVacioParaQuitarlo() {
        assertEquals(0, violations("123456789"));
        assertEquals(0, violations("-100123"));
        assertEquals(0, violations(""));
        assertEquals(0, violations(null));
    }

    @Test
    void rechazaTextoYChatsDemasiadoLargos() {
        assertTrue(violations("abc") > 0);
        assertTrue(violations(" 123 ") > 0);
        assertTrue(violations("1".repeat(41)) > 0);
    }
}
