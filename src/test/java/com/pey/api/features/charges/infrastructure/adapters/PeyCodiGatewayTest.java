package com.pey.api.features.charges.infrastructure.adapters;

import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.exceptions.PaymentProviderException;
import com.pey.api.features.charges.infrastructure.properties.PeyProperties;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeyCodiGatewayTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC);

    private HttpServer server;
    private String lastAuthorization;
    private String lastBody;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/codi/qr", exchange -> {
            lastAuthorization = exchange.getRequestHeaders().getFirst("Authorization");
            lastBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            reply(exchange, 201, "{\"id\":\"IDC9\",\"qrString\":\"000201abc\",\"qrImage\":null}");
        });
        server.createContext("/transaction/", exchange -> {
            lastAuthorization = exchange.getRequestHeaders().getFirst("Authorization");
            String path = exchange.getRequestURI().getPath();
            if (path.endsWith("/T404")) {
                reply(exchange, 404, "{\"type\":\"NOT_FOUND\"}");
            } else if (path.endsWith("/T500")) {
                reply(exchange, 500, "{}");
            } else {
                reply(exchange, 200, "{\"id\":\"T1\",\"status\":\"PAID\",\"amount\":10.58,"
                        + "\"amountBreakdown\":{\"base\":10.00,\"tip\":0,\"fee\":0.58},\"currency\":\"MXN\"}");
            }
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void reply(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private PeyCodiGateway gateway(String apiKey) {
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        RestClient restClient = RestClient.builder().baseUrl(baseUrl).build();
        return new PeyCodiGateway(restClient, new PeyProperties(baseUrl, apiKey, ""), CLOCK);
    }

    @Test
    void creaElQrConBearerYExpiracion() {
        CodiQr qr = gateway("key-1").createQr(new BigDecimal("15.50"), "Refresco", 360, Map.of());

        assertEquals("IDC9", qr.id());
        assertEquals("000201abc", qr.qrString());
        assertEquals("Bearer key-1", lastAuthorization);
        assertTrue(lastBody.contains("\"expiration\":360"));
        assertTrue(lastBody.contains("\"concept\":\"Refresco\""));
        assertTrue(!lastBody.contains("metadata"));
    }

    @Test
    void consultaLaTransaccionYTomaElMontoBase() {
        Optional<CodiTransaction> tx = gateway("key-1").findTransaction("T1");

        assertTrue(tx.isPresent());
        assertTrue(tx.get().isPaid());
        assertEquals(0, new BigDecimal("10.00").compareTo(tx.get().baseAmount()));
        assertEquals(0, new BigDecimal("10.58").compareTo(tx.get().totalAmount()));
        assertEquals("Bearer key-1", lastAuthorization);
    }

    @Test
    void transaccionInexistenteDevuelveVacio() {
        assertTrue(gateway("key-1").findTransaction("T404").isEmpty());
    }

    @Test
    void errorDePeySeConvierteEnExcepcionDeProveedor() {
        assertThrows(PaymentProviderException.class, () -> gateway("key-1").findTransaction("T500"));
    }

    @Test
    void sinApiKeyNoLlamaAPey() {
        assertThrows(PaymentProviderException.class,
                () -> gateway("").createQr(BigDecimal.TEN, null, 360, Map.of()));
    }
}
