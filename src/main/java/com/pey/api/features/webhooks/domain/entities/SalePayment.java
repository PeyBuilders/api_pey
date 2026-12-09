package com.pey.api.features.webhooks.domain.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SalePayment(Long saleId, Long chargeId, BigDecimal saleAmount, String saleStatus, LocalDateTime expiresAt) {
}
