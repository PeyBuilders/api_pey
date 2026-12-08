package com.pey.api.features.lanes.application.dto.response;

import com.pey.api.features.lanes.domain.entities.Lane;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LaneResponse(Long id, Long machineId, int laneNumber, Long productId, String productName,
                           BigDecimal price, int capacity, int lowStockThreshold, boolean enabled,
                           LocalDateTime createdAt) {
    public static LaneResponse from(Lane lane, String productName) {
        return new LaneResponse(lane.getId(), lane.getMachineId(), lane.getLaneNumber(), lane.getProductId(),
                productName, lane.getPrice(), lane.getCapacity(), lane.getLowStockThreshold(), lane.isEnabled(),
                lane.getCreatedAt());
    }
}
