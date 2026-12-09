package com.pey.api.features.dashboard.domain.repositories;

import com.pey.api.features.dashboard.domain.entities.DailySales;
import com.pey.api.features.dashboard.domain.entities.DateRange;
import com.pey.api.features.dashboard.domain.entities.DetailLimit;
import com.pey.api.features.dashboard.domain.entities.ProductSales;
import com.pey.api.features.dashboard.domain.entities.SaleDetail;

import java.util.List;

public interface SalesReportRepository {
    List<DailySales> findDailySales(Long machineId, DateRange range);

    List<ProductSales> findProductSales(Long machineId);

    List<SaleDetail> findSalesDetail(Long machineId, DetailLimit limit);
}
