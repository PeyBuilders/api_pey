package com.pey.api.features.charges.application.usecases;

import com.pey.api.features.charges.application.dto.request.CreateQrRequest;
import com.pey.api.features.charges.application.dto.response.QrResponse;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public class CreateQr {

    public static final int EXPIRATION_SECONDS = 360;

    private final CodiGateway codiGateway;

    public QrResponse execute(Long userId, CreateQrRequest request) {
        String concept = request.concept() == null || request.concept().isBlank() ? null : request.concept().trim();
        return QrResponse.from(codiGateway.createQr(request.amount(), concept, EXPIRATION_SECONDS, Map.of()));
    }
}
