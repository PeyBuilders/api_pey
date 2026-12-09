package com.pey.api.features.notifications.infrastructure;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.Delivery;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.infrastructure.adapters.LogAlertSender;
import com.pey.api.features.notifications.infrastructure.adapters.TelegramAlertSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TelegramAlertSenderTest {

    private MockRestServiceServer server;
    private TelegramAlertSender sender;
    private NotificationSettings withChat;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://telegram.test");
        server = MockRestServiceServer.bindTo(builder).build();
        sender = new TelegramAlertSender(builder.build(), "TOKEN", new LogAlertSender());
        withChat = NotificationSettings.empty(1L);
        withChat.configure(false, "123");
    }

    @Test
    void enviaElAvisoAlChatConfigurado() {
        server.expect(requestTo("http://telegram.test/botTOKEN/sendMessage"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.chat_id").value("123"))
                .andRespond(withSuccess());
        assertEquals(Delivery.DELIVERED, sender.send(Alert.test(1L), withChat));
        server.verify();
    }

    @Test
    void sinChatSoloLoEscribeEnElLogYNoLlamaATelegram() {
        assertEquals(Delivery.LOGGED, sender.send(Alert.test(1L), NotificationSettings.empty(1L)));
        server.verify();
    }

    @Test
    void siTelegramRechazaElChatSeDejaEnElLogSinReintentar() {
        server.expect(requestTo("http://telegram.test/botTOKEN/sendMessage"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));
        assertEquals(Delivery.LOGGED, sender.send(Alert.test(1L), withChat));
    }

    @Test
    void unErrorDeTelegramOUnLimiteDeUsoSeReintenta() {
        server.expect(requestTo("http://telegram.test/botTOKEN/sendMessage"))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));
        server.expect(requestTo("http://telegram.test/botTOKEN/sendMessage"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));
        assertEquals(Delivery.FAILED, sender.send(Alert.test(1L), withChat));
        assertEquals(Delivery.FAILED, sender.send(Alert.test(1L), withChat));
    }
}
