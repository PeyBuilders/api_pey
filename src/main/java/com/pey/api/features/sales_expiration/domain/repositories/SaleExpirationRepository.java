package com.pey.api.features.sales_expiration.domain.repositories;

import java.time.LocalDateTime;

public interface SaleExpirationRepository {
    int expireQrShownBefore(LocalDateTime expirationCutoff, LocalDateTime closedAt);
}
