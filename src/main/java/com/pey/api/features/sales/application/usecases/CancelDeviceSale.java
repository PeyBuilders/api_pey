package com.pey.api.features.sales.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.machines.domain.services.DeviceIds;
import com.pey.api.features.sales.application.dto.response.DeviceCancelResponse;
import com.pey.api.features.sales.domain.entities.DeviceSaleState;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.exceptions.SaleAlreadyPaidException;
import com.pey.api.features.sales.domain.exceptions.SaleNotFoundException;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import lombok.RequiredArgsConstructor;
import java.time.Clock;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class CancelDeviceSale {

    private final DeviceAccess deviceAccess;
    private final SaleRepository saleRepository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public DeviceCancelResponse execute(String machineKey, String machineId, String saleId) {
        Machine machine = deviceAccess.open(machineKey, machineId);
        Long id = find(saleId, machine).id();
        return transactionRunner.run(() -> {
            saleRepository.cancelUnpaid(id, LocalDateTime.now(clock));
            if (find(saleId, machine).status().deviceState() == DeviceSaleState.PAID) {
                throw new SaleAlreadyPaidException();
            }
            return new DeviceCancelResponse(true);
        });
    }

    private Sale find(String saleId, Machine machine) {
        return DeviceIds.parse(saleId)
                .flatMap(id -> saleRepository.findByIdAndMachineId(id, machine.getId()))
                .orElseThrow(SaleNotFoundException::new);
    }
}
