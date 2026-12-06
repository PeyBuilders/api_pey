package com.pey.api.features.charges.infrastructure.adapters;

import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.exceptions.PaymentProviderException;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.charges.infrastructure.properties.PeyProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class PeyCodiGateway implements CodiGateway {

    private final RestClient restClient;
    private final PeyProperties properties;
    private final Clock clock;

    @Override
    public CodiQr createQr(BigDecimal amount, String concept, int expirationSeconds, Map<String, String> metadata) {
        if (!properties.hasApiKey()) {
            throw new PaymentProviderException("Pey no está configurado en el servidor");
        }

        LocalDateTime expiresAt = LocalDateTime.now(clock).plusSeconds(expirationSeconds);
        PeyQrRequest body = new PeyQrRequest(amount, concept, expirationSeconds, metadata.isEmpty() ? null : metadata);

        try {
            PeyQrResponse response = restClient.post()
                    .uri("/codi/qr")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(PeyQrResponse.class);

            if (response == null || response.id() == null || response.qrString() == null) {
                throw new PaymentProviderException("Pey devolvió una respuesta incompleta");
            }
            return new CodiQr(response.id(), response.qrString(), expiresAt);
        } catch (RestClientResponseException e) {
            log.error("Pey rechazó la creación del QR: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new PaymentProviderException("Pey no pudo crear el cobro", e);
        } catch (RuntimeException e) {
            if (e instanceof PaymentProviderException) {
                throw e;
            }
            log.error("No se pudo contactar a Pey", e);
            throw new PaymentProviderException("No se pudo contactar a Pey", e);
        }
    }
}
