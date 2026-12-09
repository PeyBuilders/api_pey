package com.pey.api.features.webhooks.domain.entities;

import java.math.BigDecimal;

public record SalePayment(Long saleId, Long chargeId, BigDecimal saleAmount, String saleStatus) {
}
