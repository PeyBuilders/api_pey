package com.pey.api.features.charges.infrastructure.adapters;

import com.pey.api.features.charges.domain.gateways.WebhookSignatureVerifier;
import lombok.RequiredArgsConstructor;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.Base64;

@RequiredArgsConstructor
public class StandardWebhookVerifier implements WebhookSignatureVerifier {

    private static final String SECRET_PREFIX = "whsec_";
    private static final String HMAC = "HmacSHA256";
    private static final long TOLERANCE_SECONDS = 300;

    private final String secret;
    private final Clock clock;

    @Override
    public boolean isValid(String webhookId, String timestamp, String signature, String rawBody) {
        if (secret == null || secret.isBlank() || webhookId == null || timestamp == null
                || signature == null || rawBody == null) {
            return false;
        }

        long sentAt;
        try {
            sentAt = Long.parseLong(timestamp);
        } catch (NumberFormatException e) {
            return false;
        }
        if (Math.abs(clock.instant().getEpochSecond() - sentAt) > TOLERANCE_SECONDS) {
            return false;
        }

        byte[] expected = sign(webhookId + "." + timestamp + "." + rawBody);
        for (String candidate : signature.split(" ")) {
            String[] parts = candidate.split(",", 2);
            if (parts.length == 2 && parts[0].equals("v1") && matches(expected, parts[1])) {
                return true;
            }
        }
        return false;
    }

    private boolean matches(byte[] expected, String encoded) {
        try {
            return MessageDigest.isEqual(expected, Base64.getDecoder().decode(encoded));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] sign(String content) {
        try {
            Mac mac = Mac.getInstance(HMAC);
            mac.init(new SecretKeySpec(key(), HMAC));
            return mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular la firma del webhook", e);
        }
    }

    private byte[] key() {
        String raw = secret.startsWith(SECRET_PREFIX) ? secret.substring(SECRET_PREFIX.length()) : secret;
        return Base64.getDecoder().decode(raw);
    }
}
