package com.pey.api.features.charges.domain.entities;

import java.math.BigDecimal;

public record CodiTransaction(String id, String status, BigDecimal baseAmount, BigDecimal totalAmount) {

    public boolean isPaid() {
        return "PAID".equals(status);
    }
}
