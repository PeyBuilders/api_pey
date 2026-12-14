package com.pey.api.features.sales.application.dto.response;

public record ConfirmMachineSaleResponse(Long saleId, String status, boolean confirmed) {
}
