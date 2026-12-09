package com.pey.api.features.machines.domain.repositories;

import com.pey.api.features.machines.domain.entities.PendingMachineSale;
import com.pey.api.features.machines.domain.entities.SaleDeliveryConfirmation;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MachineSaleRepository {
    Optional<PendingMachineSale> findPendingByMachineId(Long machineId);

    SaleDeliveryConfirmation confirmDelivery(Long machineId, Long saleId, boolean delivered, LocalDateTime confirmedAt);
}
