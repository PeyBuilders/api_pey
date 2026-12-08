package com.pey.api.features.charges.infrastructure.adapters;

import java.math.BigDecimal;

public record PeyAmountBreakdown(BigDecimal base, BigDecimal tip, BigDecimal fee) {
}
