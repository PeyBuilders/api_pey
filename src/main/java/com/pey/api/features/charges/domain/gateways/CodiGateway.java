package com.pey.api.features.charges.domain.gateways;

import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.entities.CodiTransaction;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

public interface CodiGateway {
    CodiQr createQr(BigDecimal amount, String concept, int expirationSeconds, Map<String, String> metadata);

    Optional<CodiTransaction> findTransaction(String transactionId);
}
