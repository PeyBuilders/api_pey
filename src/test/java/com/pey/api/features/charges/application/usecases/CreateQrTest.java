package com.pey.api.features.charges.application.usecases;

import com.pey.api.features.charges.application.dto.request.CreateQrRequest;
import com.pey.api.features.charges.application.dto.response.QrResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CreateQrTest {

    private final RecordingCodiGateway gateway = new RecordingCodiGateway();
    private final CreateQr createQr = new CreateQr(gateway);

    @Test
    void siempreEnviaLaExpiracionMinimaDePey() {
        createQr.execute(1L, new CreateQrRequest(new BigDecimal("15.50"), "Refresco"));

        assertEquals(360, gateway.expiration);
        assertEquals(new BigDecimal("15.50"), gateway.amount);
        assertEquals("Refresco", gateway.concept);
    }

    @Test
    void conceptoEnBlancoSeEnviaComoNulo() {
        createQr.execute(1L, new CreateQrRequest(new BigDecimal("10"), "   "));

        assertNull(gateway.concept);
    }

    @Test
    void devuelveElQrDelProveedor() {
        QrResponse response = createQr.execute(1L, new CreateQrRequest(new BigDecimal("10"), null));

        assertEquals("IDC1", response.id());
        assertEquals("qr-string", response.qrString());
    }
}
