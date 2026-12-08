package com.pey.api.features.inventory.infrastructure.adapters;

import java.math.BigDecimal;

public interface LaneStockView {
    Long getLaneId();

    Long getMachineId();

    Integer getLaneNumber();

    Long getProductId();

    String getProductName();

    BigDecimal getPrice();

    Integer getCapacity();

    Integer getLowStockThreshold();

    Boolean getEnabled();

    Long getStock();

    Long getReserved();

    Long getAvailable();

    String getStockStatus();
}
