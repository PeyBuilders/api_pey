package com.pey.api.features.inventory.infrastructure.adapters;

import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.entities.StockStatus;

public final class LaneStockMapper {

    private LaneStockMapper() {
    }

    public static LaneStock toDomain(LaneStockView view) {
        return LaneStock.builder()
                .laneId(view.getLaneId())
                .machineId(view.getMachineId())
                .laneNumber(view.getLaneNumber())
                .productId(view.getProductId())
                .productName(view.getProductName())
                .price(view.getPrice())
                .capacity(view.getCapacity())
                .lowStockThreshold(view.getLowStockThreshold())
                .enabled(Boolean.TRUE.equals(view.getEnabled()))
                .stock(view.getStock().intValue())
                .reserved(view.getReserved().intValue())
                .available(view.getAvailable().intValue())
                .status(StockStatus.valueOf(view.getStockStatus()))
                .build();
    }
}
