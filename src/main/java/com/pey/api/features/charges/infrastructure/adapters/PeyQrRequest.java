package com.pey.api.features.charges.infrastructure.adapters;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PeyQrRequest(BigDecimal amount, String concept, int expiration, Map<String, String> metadata) {
}
