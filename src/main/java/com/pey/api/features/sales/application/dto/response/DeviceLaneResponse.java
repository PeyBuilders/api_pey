package com.pey.api.features.sales.application.dto.response;

import com.pey.api.features.inventory.domain.entities.LaneStock;
import java.math.BigDecimal;

public record DeviceLaneResponse(int carril, String nombre, BigDecimal precio, int existencias) {

    public static DeviceLaneResponse from(LaneStock lane) {
        return new DeviceLaneResponse(
                lane.getLaneNumber(), lane.getProductName(), lane.getPrice(), Math.max(0, lane.getAvailable()));
    }
}
