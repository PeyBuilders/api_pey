package com.pey.api.features.sales.application.dto.response;

import com.pey.api.features.sales.domain.entities.DeviceSaleState;

public record DeviceSaleResponse(String estado) {

    public static DeviceSaleResponse from(DeviceSaleState state) {
        return new DeviceSaleResponse(state.code());
    }
}
