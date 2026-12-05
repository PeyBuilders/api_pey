package com.pey.api.core.security;

public interface TokenVerifier {
    Long parseRefreshToken(String token);
}
