package com.pey.api.features.dashboard.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.dashboard.application.usecases.GetDailySales;
import com.pey.api.features.dashboard.application.usecases.GetDashboardMachines;
import com.pey.api.features.dashboard.application.usecases.GetDashboardStock;
import com.pey.api.features.dashboard.application.usecases.GetProductSales;
import com.pey.api.features.dashboard.application.usecases.GetSalesDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class DashboardController {

    private final GetDashboardMachines getDashboardMachines;
    private final GetDailySales getDailySales;
    private final GetProductSales getProductSales;
    private final GetSalesDetail getSalesDetail;
    private final GetDashboardStock getDashboardStock;
    private final RequestReader reader;

    public ServerResponse machines(ServerRequest request) {
        return ServerResponse.ok().body(getDashboardMachines.execute(reader.userId(request)));
    }

    public ServerResponse dailySales(ServerRequest request) {
        String from = request.param("from").orElse(null);
        String to = request.param("to").orElse(null);
        return ServerResponse.ok().body(getDailySales.execute(reader.userId(request), machineId(request), from, to));
    }

    public ServerResponse productSales(ServerRequest request) {
        return ServerResponse.ok().body(getProductSales.execute(reader.userId(request), machineId(request)));
    }

    public ServerResponse salesDetail(ServerRequest request) {
        String limit = request.param("limit").orElse(null);
        return ServerResponse.ok().body(getSalesDetail.execute(reader.userId(request), machineId(request), limit));
    }

    public ServerResponse stock(ServerRequest request) {
        return ServerResponse.ok().body(getDashboardStock.execute(reader.userId(request), machineId(request)));
    }

    private Long machineId(ServerRequest request) {
        return reader.pathId(request, "machineId");
    }
}
