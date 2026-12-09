package com.pey.api.features.webhooks.infrastructure.adapters;

import com.pey.api.features.webhooks.application.dto.request.PeyWebhookRequest;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JacksonPeyNotificationParserTest {

    private static final String BODY = """
            {"type":"codi.qr.payment_received","data":{"transactionId":"01ABC","amount":15.5,
            "datePaid":1796817600,"codiQrId":"IDC1","metadata":{"trackingKey":"TK1"}}}
            """;

    private JacksonPeyNotificationParser parser(String zone) {
        return new JacksonPeyNotificationParser(JsonMapper.builder().build(),
                Clock.fixed(Instant.parse("2026-12-09T12:00:00Z"), ZoneId.of(zone)));
    }

    @Test
    void leeLosCamposDelAviso() {
        PeyWebhookRequest request = parser("UTC").parse(BODY);

        assertEquals("codi.qr.payment_received", request.type());
        assertEquals("01ABC", request.transactionId());
        assertEquals("IDC1", request.codiQrId());
        assertEquals("TK1", request.trackingKey());
    }

    @Test
    void laHoraDelPagoSeConvierteALaZonaDelServidor() {
        assertEquals(LocalDateTime.of(2026, 12, 9, 6, 0), parser("America/Mexico_City").parse(BODY).paidAt());
        assertEquals(LocalDateTime.of(2026, 12, 9, 12, 0), parser("UTC").parse(BODY).paidAt());
    }

    @Test
    void aceptaLaHoraComoTextoIso() {
        String body = BODY.replace("1796817600", "\"2026-12-09T12:00:00Z\"");

        assertEquals(LocalDateTime.of(2026, 12, 9, 6, 0), parser("America/Mexico_City").parse(body).paidAt());
    }

    @Test
    void jsonInvalidoOSinDataDevuelveNulo() {
        assertNull(parser("UTC").parse("no es json"));
        assertNull(parser("UTC").parse("{\"type\":\"x\"}"));
    }
}
