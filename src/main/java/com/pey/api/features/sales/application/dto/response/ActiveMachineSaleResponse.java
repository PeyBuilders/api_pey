package com.pey.api.features.sales.application.dto.response;

import com.pey.api.features.sales.domain.entities.PendingMachineSale;

public record ActiveMachineSaleResponse(Long saleId, String status, int laneNumber) {
    public static ActiveMachineSaleResponse from(PendingMachineSale sale) {
        return new ActiveMachineSaleResponse(sale.saleId(), sale.status(), sale.laneNumber());
    }
}
