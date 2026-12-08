package com.pey.api.features.charges.infrastructure.adapters;

import java.math.BigDecimal;

public record PeyTransactionResponse(String id, String status, BigDecimal amount, PeyAmountBreakdown amountBreakdown) {
}
