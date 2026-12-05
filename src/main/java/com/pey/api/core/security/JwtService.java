package com.pey.api.core.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.pey.api.core.exception.UnauthorizedException;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

@Component
public class JwtService implements TokenIssuer, TokenVerifier {

    private static final String TYPE_CLAIM = "type";
    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";

    private final SecretKey key;
    private final JwtProperties properties;
    private final JwtEncoder encoder;
    private final JwtDecoder refreshDecoder;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.key = new SecretKeySpec(properties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.refreshDecoder = buildDecoder(REFRESH);
    }

    @Override
    public String generateAccessToken(Long userId) {
        return generate(userId, ACCESS, properties.accessTtl());
    }

    @Override
    public String generateRefreshToken(Long userId) {
        return generate(userId, REFRESH, properties.refreshTtl());
    }

    @Override
    public Long parseRefreshToken(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("Sesión no encontrada");
        }
        try {
            return Long.valueOf(refreshDecoder.decode(token).getSubject());
        } catch (JwtException | NumberFormatException e) {
            throw new UnauthorizedException("Sesión inválida o expirada");
        }
    }

    public JwtDecoder accessTokenDecoder() {
        return buildDecoder(ACCESS);
    }

    private String generate(Long userId, String type, Duration ttl) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .claim(TYPE_CLAIM, type)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private JwtDecoder buildDecoder(String expectedType) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefault(),
                new JwtClaimValidator<String>(TYPE_CLAIM, expectedType::equals)
        ));
        return decoder;
    }
}
