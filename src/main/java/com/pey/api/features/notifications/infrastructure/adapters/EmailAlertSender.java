package com.pey.api.features.notifications.infrastructure.adapters;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.Delivery;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;

@Slf4j
@RequiredArgsConstructor
public class EmailAlertSender implements AlertSender {

    private static final String SUBJECT = "Aviso de tu máquina expendedora";

    private final MailSender mailSender;
    private final String from;
    private final UserRepository userRepository;
    private final AlertSender next;

    @Override
    public Delivery send(Alert alert, NotificationSettings settings) {
        if (!settings.isNotifyEmail()) {
            return next.send(alert, settings);
        }
        Delivery email = email(alert);
        Delivery other = next.send(alert, settings);
        return email == Delivery.DELIVERED || other == Delivery.DELIVERED ? Delivery.DELIVERED : email;
    }

    private Delivery email(Alert alert) {
        try {
            userRepository.findById(alert.getUserId())
                    .map(User::getEmail)
                    .ifPresent(to -> mailSender.send(message(to, alert)));
            return Delivery.DELIVERED;
        } catch (MailException e) {
            log.warn("No se pudo enviar el correo al usuario {}: {}. Se reintentará", alert.getUserId(),
                    e.getClass().getSimpleName());
            return Delivery.FAILED;
        }
    }

    private SimpleMailMessage message(String to, Alert alert) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(SUBJECT);
        message.setText(alert.getText());
        return message;
    }
}
