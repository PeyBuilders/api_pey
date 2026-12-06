package com.pey.api.features.charges.application.usecases;

import com.pey.api.features.charges.application.dto.request.CreateQrRequest;
import com.pey.api.features.charges.application.dto.response.QrResponse;
import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CreateQrTest {

    private BigDecimal amount;
    private String concept;
    private int expiration;

    private final CodiGateway gateway = (amount, concept, expirationSeconds, metadata) -> {
        this.amount = amount;
        this.concept = concept;
        this.expiration = expirationSeconds;
        return new CodiQr("IDC1", "qr-string", LocalDateTime.of(2030, 1, 1, 0, 0));
    };

    private final CreateQr createQr = new CreateQr(gateway);

    @Test
    void siempreEnviaLaExpiracionMinimaDePey() {
        createQr.execute(1L, new CreateQrRequest(new BigDecimal("15.50"), "Refresco"));

        assertEquals(360, expiration);
        assertEquals(new BigDecimal("15.50"), amount);
        assertEquals("Refresco", concept);
    }

    @Test
    void conceptoEnBlancoSeEnviaComoNulo() {
        createQr.execute(1L, new CreateQrRequest(new BigDecimal("10"), "   "));

        assertNull(concept);
    }

    @Test
    void devuelveElQrDelProveedor() {
        QrResponse response = createQr.execute(1L, new CreateQrRequest(new BigDecimal("10"), null));

        assertEquals("IDC1", response.id());
        assertEquals("qr-string", response.qrString());
    }
}
