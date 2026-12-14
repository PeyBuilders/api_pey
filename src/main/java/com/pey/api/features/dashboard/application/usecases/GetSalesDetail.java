package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.domain.entities.MachineRole;
import com.pey.api.features.dashboard.application.dto.response.SaleDetailResponse;
import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.dashboard.domain.entities.DetailLimit;
import com.pey.api.features.dashboard.domain.repositories.SalesReportRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetSalesDetail {

    private final MachineAccess machineAccess;
    private final SalesReportRepository reportRepository;

    public List<SaleDetailResponse> execute(Long userId, Long machineId, String limit) {
        MachineRole role = machineAccess.ensureCanView(userId, machineId);
        return reportRepository.findSalesDetail(machineId, DetailLimit.of(limit)).stream()
                .map(role::visible)
                .map(SaleDetailResponse::from)
                .toList();
    }
}
