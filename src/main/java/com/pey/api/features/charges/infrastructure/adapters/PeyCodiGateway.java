package com.pey.api.features.charges.infrastructure.adapters;

import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.exceptions.PaymentProviderException;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.charges.infrastructure.properties.PeyProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class PeyCodiGateway implements CodiGateway {

    private final RestClient restClient;
    private final PeyProperties properties;
    private final Clock clock;

    @Override
    public CodiQr createQr(BigDecimal amount, String concept, int expirationSeconds, Map<String, String> metadata) {
        ensureConfigured();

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
        } catch (PaymentProviderException e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("No se pudo contactar a Pey", e);
            throw new PaymentProviderException("No se pudo contactar a Pey", e);
        }
    }

    @Override
    public Optional<CodiTransaction> findTransaction(String transactionId) {
        ensureConfigured();

        try {
            PeyTransactionResponse response = restClient.get()
                    .uri("/transaction/{id}", transactionId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
                    .retrieve()
                    .body(PeyTransactionResponse.class);

            if (response == null || response.id() == null || response.amountBreakdown() == null
                    || response.amountBreakdown().base() == null) {
                throw new PaymentProviderException("Pey devolvió una transacción incompleta");
            }
            return Optional.of(new CodiTransaction(response.id(), response.status(),
                    response.amountBreakdown().base(), response.amount()));
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                return Optional.empty();
            }
            log.error("Pey rechazó la consulta de la transacción: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new PaymentProviderException("Pey no pudo consultar el pago", e);
        } catch (PaymentProviderException e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("No se pudo contactar a Pey", e);
            throw new PaymentProviderException("No se pudo contactar a Pey", e);
        }
    }

    private void ensureConfigured() {
        if (!properties.hasApiKey()) {
            throw new PaymentProviderException("Pey no está configurado en el servidor");
        }
    }
}
