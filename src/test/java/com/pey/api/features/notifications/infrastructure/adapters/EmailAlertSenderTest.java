package com.pey.api.features.notifications.infrastructure.adapters;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.Delivery;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EmailAlertSenderTest {

    private final MailSender mail = mock(MailSender.class);
    private final UserRepository users = mock(UserRepository.class);
    private final AlertSender next = (alert, settings) -> Delivery.LOGGED;
    private final EmailAlertSender sender = new EmailAlertSender(mail, "avisos@example.test", users, next);

    @Test
    void enviaAlCorreoDeLaCuenta() {
        when(users.findById(1L)).thenReturn(Optional.of(User.builder().id(1L).email("dueno@example.test").build()));

        assertEquals(Delivery.DELIVERED, sender.send(Alert.test(1L), settings(true)));

        ArgumentCaptor<SimpleMailMessage> message = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(message.capture());
        assertArrayEquals(new String[]{"dueno@example.test"}, message.getValue().getTo());
    }

    @Test
    void sinCorreoActivadoSoloUsaElSiguienteCanal() {
        assertEquals(Delivery.LOGGED, sender.send(Alert.test(1L), settings(false)));
        verifyNoInteractions(mail);
    }

    @Test
    void siElServidorDeCorreoFallaSeReintenta() {
        when(users.findById(1L)).thenReturn(Optional.of(User.builder().id(1L).email("dueno@example.test").build()));
        doThrow(new MailSendException("caído")).when(mail).send(any(SimpleMailMessage.class));

        assertEquals(Delivery.FAILED, sender.send(Alert.test(1L), settings(true)));
    }

    private NotificationSettings settings(boolean email) {
        return NotificationSettings.builder().userId(1L).notifyEmail(email).build();
    }
}
