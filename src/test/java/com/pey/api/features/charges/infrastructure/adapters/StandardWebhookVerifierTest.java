package com.pey.api.features.charges.infrastructure.adapters;

import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StandardWebhookVerifierTest {

    private static final byte[] KEY = "clave-secreta-de-prueba-0123456789".getBytes(StandardCharsets.UTF_8);
    private static final String SECRET = "whsec_" + Base64.getEncoder().encodeToString(KEY);
    private static final long NOW = 1_800_000_000L;
    private static final Clock CLOCK = Clock.fixed(Instant.ofEpochSecond(NOW), ZoneOffset.UTC);
    private static final String ID = "msg_123";
    private static final String BODY = "{\"type\":\"codi.qr.payment_received\",\"transactionId\":\"T1\"}";

    private final StandardWebhookVerifier verifier = new StandardWebhookVerifier(SECRET, CLOCK);

    private String sign(String id, long timestamp, String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(KEY, "HmacSHA256"));
        byte[] signature = mac.doFinal((id + "." + timestamp + "." + body).getBytes(StandardCharsets.UTF_8));
        return "v1," + Base64.getEncoder().encodeToString(signature);
    }

    @Test
    void aceptaUnaFirmaValida() throws Exception {
        assertTrue(verifier.isValid(ID, String.valueOf(NOW), sign(ID, NOW, BODY), BODY));
    }

    @Test
    void aceptaVariasFirmasSiUnaEsValida() throws Exception {
        String signature = "v1,AAAA " + sign(ID, NOW, BODY);
        assertTrue(verifier.isValid(ID, String.valueOf(NOW), signature, BODY));
    }

    @Test
    void rechazaUnCuerpoAlterado() throws Exception {
        String signature = sign(ID, NOW, BODY);
        assertFalse(verifier.isValid(ID, String.valueOf(NOW), signature, BODY.replace("T1", "T2")));
    }

    @Test
    void rechazaUnIdDistinto() throws Exception {
        String signature = sign(ID, NOW, BODY);
        assertFalse(verifier.isValid("msg_999", String.valueOf(NOW), signature, BODY));
    }

    @Test
    void rechazaUnTimestampFueraDeTolerancia() throws Exception {
        long old = NOW - 301;
        assertFalse(verifier.isValid(ID, String.valueOf(old), sign(ID, old, BODY), BODY));
    }

    @Test
    void rechazaUnTimestampNoNumerico() throws Exception {
        assertFalse(verifier.isValid(ID, "abc", sign(ID, NOW, BODY), BODY));
    }

    @Test
    void rechazaUnaFirmaConOtroSecreto() throws Exception {
        StandardWebhookVerifier other = new StandardWebhookVerifier(
                "whsec_" + Base64.getEncoder().encodeToString("otra-clave".getBytes(StandardCharsets.UTF_8)), CLOCK);
        assertFalse(other.isValid(ID, String.valueOf(NOW), sign(ID, NOW, BODY), BODY));
    }

    @Test
    void rechazaTodoSiNoHaySecreto() throws Exception {
        StandardWebhookVerifier empty = new StandardWebhookVerifier("", CLOCK);
        assertFalse(empty.isValid(ID, String.valueOf(NOW), sign(ID, NOW, BODY), BODY));
    }

    @Test
    void rechazaFirmasMalformadas() {
        assertFalse(verifier.isValid(ID, String.valueOf(NOW), "basura", BODY));
        assertFalse(verifier.isValid(ID, String.valueOf(NOW), "v1,no-es-base64!!", BODY));
        assertFalse(verifier.isValid(null, String.valueOf(NOW), "v1,AAAA", BODY));
    }
}
