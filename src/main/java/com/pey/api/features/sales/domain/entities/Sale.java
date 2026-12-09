package com.pey.api.features.sales.domain.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Sale(
        Long id,
        Long laneId,
        Long productId,
        BigDecimal amount,
        SaleStatus status,
        LocalDateTime qrShownAt,
        LocalDateTime paidAt,
        LocalDateTime closedAt,
        LocalDateTime createdAt
) {
    public static Sale create(Long laneId, Long productId, BigDecimal amount) {
        if (laneId == null || productId == null || amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("La venta requiere un carril, producto e importe válido");
        }
        return new Sale(null, laneId, productId, amount, SaleStatus.CREATED, null, null, null, null);
    }

    public Sale showQr(LocalDateTime shownAt) {
        if (status != SaleStatus.CREATED) {
            throw new IllegalStateException("Solo se puede mostrar el QR de una venta creada");
        }
        return new Sale(id, laneId, productId, amount, SaleStatus.QR_SHOWN, shownAt, paidAt, closedAt, createdAt);
    }

    public Sale withId(Long saleId) {
        return new Sale(saleId, laneId, productId, amount, status, qrShownAt, paidAt, closedAt, createdAt);
    }
}
