package com.pey.api.features.charges.domain.entities;

import java.time.LocalDateTime;

public record CodiQr(String id, String qrString, LocalDateTime expiresAt) {
}
