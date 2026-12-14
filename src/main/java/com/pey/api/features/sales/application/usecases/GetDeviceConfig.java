package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import com.pey.api.features.sales.application.dto.response.DeviceConfigResponse;
import com.pey.api.features.sales.application.dto.response.DeviceLaneResponse;
import lombok.RequiredArgsConstructor;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class GetDeviceConfig {

    private final DeviceAccess deviceAccess;
    private final LaneStockRepository laneStockRepository;
    private final ProductRepository productRepository;

    public DeviceConfigResponse execute(String machineKey, String machineId) {
        Machine machine = deviceAccess.open(machineKey, machineId);
        Set<Long> activeProducts = productRepository.findByUserId(machine.getUserId()).stream()
                .filter(Product::isActive)
                .map(Product::getId)
                .collect(Collectors.toSet());
        return new DeviceConfigResponse(laneStockRepository.findByMachineId(machine.getId()).stream()
                .filter(LaneStock::isEnabled)
                .filter(lane -> activeProducts.contains(lane.getProductId()))
                .map(DeviceLaneResponse::from)
                .toList());
    }
}
