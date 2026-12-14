package com.pey.api.features.sales.domain.repositories;

import java.time.LocalDateTime;

public interface SaleExpirationRepository {

    int expireQrShownBefore(LocalDateTime expirationCutoff, LocalDateTime closedAt);

    int discardCreatedBefore(LocalDateTime createdCutoff);

    int failUndeliveredPaidBefore(LocalDateTime paidCutoff, LocalDateTime closedAt);
}
