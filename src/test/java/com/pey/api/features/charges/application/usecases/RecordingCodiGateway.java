package com.pey.api.features.charges.application.usecases;

import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.gateways.CodiGateway;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

class RecordingCodiGateway implements CodiGateway {

    BigDecimal amount;
    String concept;
    int expiration;

    @Override
    public CodiQr createQr(BigDecimal amount, String concept, int expirationSeconds, Map<String, String> metadata) {
        this.amount = amount;
        this.concept = concept;
        this.expiration = expirationSeconds;
        return new CodiQr("IDC1", "qr-string", LocalDateTime.of(2030, 1, 1, 0, 0));
    }

    @Override
    public Optional<CodiTransaction> findTransaction(String transactionId) {
        return Optional.empty();
    }
}
