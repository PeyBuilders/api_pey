package com.pey.api.features.sales.domain.repositories;

import com.pey.api.features.sales.domain.entities.CodiCharge;
import java.util.Optional;

public interface CodiChargeRepository {

    CodiCharge save(CodiCharge charge);

    Optional<CodiCharge> findBySaleId(Long saleId);
}
