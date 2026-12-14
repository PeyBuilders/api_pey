package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.machines.domain.services.DeviceIds;
import com.pey.api.features.sales.application.dto.response.DeviceSaleResponse;
import com.pey.api.features.sales.domain.entities.DeviceSaleState;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.exceptions.SaleNotFoundException;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

public class GetDeviceSale {

    private final DeviceAccess deviceAccess;
    private final SaleRepository saleRepository;
    private final CodiChargeRepository codiChargeRepository;
    private final Clock clock;
    private final Duration expirationMargin;

    public GetDeviceSale(DeviceAccess deviceAccess, SaleRepository saleRepository,
                         CodiChargeRepository codiChargeRepository, Clock clock, Duration expirationMargin) {
        this.deviceAccess = deviceAccess;
        this.saleRepository = saleRepository;
        this.codiChargeRepository = codiChargeRepository;
        this.clock = clock;
        this.expirationMargin = expirationMargin;
    }

    public DeviceSaleResponse execute(String machineKey, String machineId, String saleId) {
        Machine machine = deviceAccess.open(machineKey, machineId);
        Sale sale = DeviceIds.parse(saleId)
                .flatMap(id -> saleRepository.findByIdAndMachineId(id, machine.getId()))
                .orElseThrow(SaleNotFoundException::new);
        return DeviceSaleResponse.from(state(sale));
    }

    private DeviceSaleState state(Sale sale) {
        DeviceSaleState state = sale.status().deviceState();
        if (state != DeviceSaleState.PENDING) {
            return state;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        boolean expired = codiChargeRepository.findBySaleId(sale.id())
                .filter(charge -> now.isAfter(charge.expiresAt().plus(expirationMargin)))
                .isPresent();
        return expired ? DeviceSaleState.EXPIRED : state;
    }
}
