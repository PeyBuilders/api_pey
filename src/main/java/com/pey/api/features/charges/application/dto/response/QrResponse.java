package com.pey.api.features.charges.application.dto.response;

import com.pey.api.features.charges.domain.entities.CodiQr;

import java.time.LocalDateTime;

public record QrResponse(String id, String qrString, LocalDateTime expiresAt) {
    public static QrResponse from(CodiQr qr) {
        return new QrResponse(qr.id(), qr.qrString(), qr.expiresAt());
    }
}
