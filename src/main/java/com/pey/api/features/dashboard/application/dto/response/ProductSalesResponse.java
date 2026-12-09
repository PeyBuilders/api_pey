package com.pey.api.features.dashboard.application.dto.response;

import com.pey.api.features.dashboard.domain.entities.ProductSales;

import java.math.BigDecimal;

public record ProductSalesResponse(Long productId, String productName, long unitsSold, BigDecimal revenue) {
    public static ProductSalesResponse from(ProductSales sales) {
        return new ProductSalesResponse(sales.getProductId(), sales.getProductName(), sales.getUnitsSold(),
                sales.getRevenue());
    }
}
