package com.pey.api.features.sales.application.dto.response;

import java.time.LocalDateTime;

public record StartSaleResponse(Long saleId, String qrString, LocalDateTime expiresAt) {
}
