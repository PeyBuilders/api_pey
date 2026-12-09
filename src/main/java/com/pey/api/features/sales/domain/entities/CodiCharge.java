package com.pey.api.features.sales.domain.entities;

import java.time.LocalDateTime;

public record CodiCharge(Long saleId, String externalId, String qrContent, LocalDateTime expiresAt) {
}
