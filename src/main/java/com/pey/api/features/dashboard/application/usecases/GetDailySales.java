package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.application.dto.response.DailySalesResponse;
import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.dashboard.domain.entities.DateRange;
import com.pey.api.features.dashboard.domain.repositories.SalesReportRepository;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
public class GetDailySales {

    private final MachineAccess machineAccess;
    private final SalesReportRepository reportRepository;
    private final Clock clock;

    public List<DailySalesResponse> execute(Long userId, Long machineId, String from, String to) {
        machineAccess.ensureCanView(userId, machineId);
        DateRange range = DateRange.of(from, to, LocalDate.now(clock));
        return reportRepository.findDailySales(machineId, range).stream().map(DailySalesResponse::from).toList();
    }
}
