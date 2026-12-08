package com.pey.api.features.inventory.application.dto.response;

import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.entities.StockStatus;

import java.math.BigDecimal;

public record LaneStockResponse(Long laneId, int laneNumber, Long productId, String productName, BigDecimal price,
                                int capacity, int lowStockThreshold, boolean enabled, int stock, int reserved,
                                int available, StockStatus status) {
    public static LaneStockResponse from(LaneStock stock) {
        return new LaneStockResponse(stock.getLaneId(), stock.getLaneNumber(), stock.getProductId(),
                stock.getProductName(), stock.getPrice(), stock.getCapacity(), stock.getLowStockThreshold(),
                stock.isEnabled(), stock.getStock(), stock.getReserved(), stock.getAvailable(), stock.getStatus());
    }
}
