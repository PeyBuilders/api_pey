package com.pey.api.features.machines.application.usecases;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.machines.application.dto.request.ConfirmMachineSaleRequest;
import com.pey.api.features.machines.application.dto.response.ConfirmMachineSaleResponse;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.SaleDeliveryConfirmation;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.machines.domain.repositories.MachineSaleRepository;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class ConfirmMachineSaleDelivery {
    private final MachineAuthenticator authenticator;
    private final MachineSaleRepository saleRepository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public ConfirmMachineSaleResponse execute(String machineKey, ConfirmMachineSaleRequest request) {
        Machine machine = authenticator.authenticate(machineKey);
        return transactionRunner.run(() -> {
            SaleDeliveryConfirmation result = saleRepository.confirmDelivery(
                    machine.getId(),
                    request.saleId(),
                    request.delivered(),
                    LocalDateTime.now(clock)
            );
            if (result == SaleDeliveryConfirmation.NOT_AVAILABLE) {
                throw new BusinessException("La venta no está pendiente para esta máquina");
            }
            String status = request.delivered() ? "DELIVERED" : "DELIVERY_FAILED";
            return new ConfirmMachineSaleResponse(
                    request.saleId(),
                    status,
                    result == SaleDeliveryConfirmation.CONFIRMED
            );
        });
    }
}
