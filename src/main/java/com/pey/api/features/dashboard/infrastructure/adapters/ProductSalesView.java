package com.pey.api.features.dashboard.infrastructure.adapters;

import java.math.BigDecimal;

public interface ProductSalesView {
    Long getProductId();

    String getProductName();

    Long getUnitsSold();

    BigDecimal getRevenue();
}
