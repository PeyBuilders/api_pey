package com.pey.api.features.sales.application.dto.response;

import java.math.BigDecimal;

public record DeviceStartSaleResponse(String ventaId, String qr, BigDecimal monto, long expiraEnSeg) {

    public static DeviceStartSaleResponse from(StartSaleResponse sale) {
        return new DeviceStartSaleResponse(
                sale.saleId().toString(), sale.qrString(), sale.amount(), sale.expiresInSeconds());
    }
}
