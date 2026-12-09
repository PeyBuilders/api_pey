package com.pey.api.features.sales.domain.repositories;

import com.pey.api.features.sales.domain.entities.Sale;

public interface SaleRepository {
    Sale save(Sale sale);

    boolean existsActiveByMachineId(Long machineId);
}
