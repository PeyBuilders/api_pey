package com.pey.api.features.dashboard.infrastructure.adapters;

import com.pey.api.features.dashboard.domain.entities.DailySales;
import com.pey.api.features.dashboard.domain.entities.DateRange;
import com.pey.api.features.dashboard.domain.entities.DetailLimit;
import com.pey.api.features.dashboard.domain.entities.ProductSales;
import com.pey.api.features.dashboard.domain.entities.SaleDetail;
import com.pey.api.features.dashboard.domain.repositories.SalesReportRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class MySQLSalesReportRepository implements SalesReportRepository {

    private final MachineViewerJpaRepository jpaRepository;

    @Override
    public List<DailySales> findDailySales(Long machineId, DateRange range) {
        return jpaRepository.findDailySales(machineId, range.from(), range.to()).stream()
                .map(SalesReportMapper::toDomain)
                .toList();
    }

    @Override
    public List<ProductSales> findProductSales(Long machineId) {
        return jpaRepository.findProductSales(machineId).stream().map(SalesReportMapper::toDomain).toList();
    }

    @Override
    public List<SaleDetail> findSalesDetail(Long machineId, DetailLimit limit) {
        return jpaRepository.findSalesDetail(machineId, limit.value()).stream()
                .map(SalesReportMapper::toDomain)
                .toList();
    }
}
