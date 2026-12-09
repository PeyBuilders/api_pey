package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.application.dto.response.ProductSalesResponse;
import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.dashboard.domain.repositories.SalesReportRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetProductSales {

    private final MachineAccess machineAccess;
    private final SalesReportRepository reportRepository;

    public List<ProductSalesResponse> execute(Long userId, Long machineId) {
        machineAccess.ensureCanView(userId, machineId);
        return reportRepository.findProductSales(machineId).stream().map(ProductSalesResponse::from).toList();
    }
}
