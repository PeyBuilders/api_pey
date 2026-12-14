package com.pey.api.features.machines.application.services;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.machines.application.dto.response.ConfirmMachineSaleResponse;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.SaleDeliveryConfirmation;
import com.pey.api.features.machines.domain.repositories.MachineSaleRepository;
import lombok.RequiredArgsConstructor;
import java.time.Clock;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class SaleDeliveryRecorder {

    private final MachineSaleRepository saleRepository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public ConfirmMachineSaleResponse record(Machine machine, Long saleId, boolean delivered) {
        return transactionRunner.run(() -> {
            SaleDeliveryConfirmation result = saleRepository.confirmDelivery(
                    machine.getId(), saleId, delivered, LocalDateTime.now(clock));
            result.ensureAccepted();
            String status = delivered ? "DELIVERED" : "DELIVERY_FAILED";
            return new ConfirmMachineSaleResponse(saleId, status, result == SaleDeliveryConfirmation.CONFIRMED);
        });
    }
}
