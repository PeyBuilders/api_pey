package com.pey.api.features.dashboard.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductSales {

    private Long productId;
    private String productName;
    private long unitsSold;
    private BigDecimal revenue;
}
