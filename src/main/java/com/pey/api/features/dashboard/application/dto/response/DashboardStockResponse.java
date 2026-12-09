package com.pey.api.features.dashboard.application.dto.response;

import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.entities.StockStatus;

import java.math.BigDecimal;

public record DashboardStockResponse(Long laneId, int laneNumber, Long productId, String productName,
                                     BigDecimal price, int capacity, int lowStockThreshold, boolean enabled,
                                     int stock, int reserved, int available, StockStatus status) {
    public static DashboardStockResponse from(LaneStock stock) {
        return new DashboardStockResponse(stock.getLaneId(), stock.getLaneNumber(), stock.getProductId(),
                stock.getProductName(), stock.getPrice(), stock.getCapacity(), stock.getLowStockThreshold(),
                stock.isEnabled(), stock.getStock(), stock.getReserved(), stock.getAvailable(), stock.getStatus());
    }
}
