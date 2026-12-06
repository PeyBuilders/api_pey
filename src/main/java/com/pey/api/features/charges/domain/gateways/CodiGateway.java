package com.pey.api.features.charges.domain.gateways;

import com.pey.api.features.charges.domain.entities.CodiQr;

import java.math.BigDecimal;
import java.util.Map;

public interface CodiGateway {
    CodiQr createQr(BigDecimal amount, String concept, int expirationSeconds, Map<String, String> metadata);
}
