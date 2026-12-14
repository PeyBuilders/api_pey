package com.pey.api.features.sales.domain.repositories;

import com.pey.api.features.sales.domain.entities.Sale;
import java.time.LocalDateTime;
import java.util.Optional;

public interface SaleRepository {

    Sale save(Sale sale);

    Optional<Sale> findActiveByMachineId(Long machineId);

    Optional<Sale> findByIdAndMachineId(Long saleId, Long machineId);

    void discardCreated(Long saleId);

    void cancelUnpaid(Long saleId, LocalDateTime cancelledAt);
}
