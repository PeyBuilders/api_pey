package com.pey.api.core.security;

public interface TokenIssuer {
    String generateAccessToken(Long userId);

    String generateRefreshToken(Long userId);
}
