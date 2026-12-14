package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.request.ReportDeviceDeliveryRequest;
import com.pey.api.features.machines.application.dto.response.DeviceDeliveryResponse;
import com.pey.api.features.machines.application.services.SaleDeliveryRecorder;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.MachineSaleNotFoundException;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.machines.domain.services.DeviceIds;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ReportDeviceDelivery {

    private final DeviceAccess deviceAccess;
    private final SaleDeliveryRecorder recorder;

    public DeviceDeliveryResponse execute(String machineKey, String machineId, String saleId,
                                          ReportDeviceDeliveryRequest request) {
        Machine machine = deviceAccess.open(machineKey, machineId);
        Long id = DeviceIds.parse(saleId).orElseThrow(MachineSaleNotFoundException::new);
        recorder.record(machine, id, request.delivered());
        return new DeviceDeliveryResponse(true);
    }
}
