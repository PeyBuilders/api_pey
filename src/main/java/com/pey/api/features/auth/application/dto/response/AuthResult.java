package com.pey.api.features.auth.application.dto.response;

public record AuthResult(AuthUserResponse user, String accessToken, String refreshToken) {
}
