package com.pey.api.features.auth.infrastructure.cookies;

import com.pey.api.core.security.CookieProperties;
import com.pey.api.core.security.JwtProperties;
import com.pey.api.core.security.SessionCookie;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

public class AuthCookies {

    public static final String REFRESH_COOKIE = "refresh_token";

    private final CookieProperties cookieProperties;
    private final JwtProperties jwtProperties;
    private final String refreshPath;

    public AuthCookies(CookieProperties cookieProperties, JwtProperties jwtProperties, String refreshPath) {
        this.cookieProperties = cookieProperties;
        this.jwtProperties = jwtProperties;
        this.refreshPath = refreshPath;
    }

    public ResponseCookie access(String token) {
        return build(SessionCookie.ACCESS, token, "/", jwtProperties.accessTtl());
    }

    public ResponseCookie refresh(String token) {
        return build(REFRESH_COOKIE, token, refreshPath, jwtProperties.refreshTtl());
    }

    public ResponseCookie clearAccess() {
        return build(SessionCookie.ACCESS, "", "/", Duration.ZERO);
    }

    public ResponseCookie clearRefresh() {
        return build(REFRESH_COOKIE, "", refreshPath, Duration.ZERO);
    }

    private ResponseCookie build(String name, String value, String path, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(cookieProperties.secure())
                .sameSite(cookieProperties.sameSite())
                .path(path)
                .maxAge(maxAge)
                .build();
    }
}
