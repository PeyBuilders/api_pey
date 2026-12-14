package com.pey.api.features.dashboard.infrastructure.dependencies;

import com.pey.api.features.dashboard.infrastructure.adapters.SalesReportJpaRepository;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.dashboard.application.usecases.AddMachineViewer;
import com.pey.api.features.dashboard.application.usecases.GetDailySales;
import com.pey.api.features.dashboard.application.usecases.GetDashboardMachines;
import com.pey.api.features.dashboard.application.usecases.GetDashboardStock;
import com.pey.api.features.dashboard.application.usecases.GetMachineViewers;
import com.pey.api.features.dashboard.application.usecases.GetProductSales;
import com.pey.api.features.dashboard.application.usecases.GetSalesDetail;
import com.pey.api.features.dashboard.application.usecases.RemoveMachineViewer;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import com.pey.api.features.dashboard.domain.repositories.SalesReportRepository;
import com.pey.api.features.dashboard.infrastructure.adapters.MachineViewerJpaRepository;
import com.pey.api.features.dashboard.infrastructure.adapters.MySQLMachineViewerRepository;
import com.pey.api.features.dashboard.infrastructure.adapters.MySQLSalesReportRepository;
import com.pey.api.features.dashboard.infrastructure.controllers.DashboardController;
import com.pey.api.features.dashboard.infrastructure.controllers.MachineViewerController;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import com.pey.api.features.machines.domain.repositories.MachineStatusRepository;
import com.pey.api.features.users.domain.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class DashboardDependencies {

    @Bean
    public MachineViewerRepository machineViewerRepository(MachineViewerJpaRepository jpaRepository) {
        return new MySQLMachineViewerRepository(jpaRepository);
    }

    @Bean
    public SalesReportRepository salesReportRepository(SalesReportJpaRepository jpaRepository) {
        return new MySQLSalesReportRepository(jpaRepository);
    }

    @Bean
    public MachineAccess machineAccess(MachineRepository machineRepository,
                                       MachineViewerRepository viewerRepository) {
        return new MachineAccess(machineRepository, viewerRepository);
    }

    @Bean
    public GetDashboardMachines getDashboardMachines(MachineRepository machineRepository,
                                                     MachineViewerRepository viewerRepository,
                                                     MachineStatusRepository statusRepository, Clock clock) {
        return new GetDashboardMachines(machineRepository, viewerRepository, statusRepository, clock);
    }

    @Bean
    public GetDailySales getDailySales(MachineAccess machineAccess, SalesReportRepository reportRepository,
                                       Clock clock) {
        return new GetDailySales(machineAccess, reportRepository, clock);
    }

    @Bean
    public GetProductSales getProductSales(MachineAccess machineAccess, SalesReportRepository reportRepository) {
        return new GetProductSales(machineAccess, reportRepository);
    }

    @Bean
    public GetSalesDetail getSalesDetail(MachineAccess machineAccess, SalesReportRepository reportRepository) {
        return new GetSalesDetail(machineAccess, reportRepository);
    }

    @Bean
    public GetDashboardStock getDashboardStock(MachineAccess machineAccess, LaneStockRepository laneStockRepository) {
        return new GetDashboardStock(machineAccess, laneStockRepository);
    }

    @Bean
    public AddMachineViewer addMachineViewer(MachineAccess machineAccess, MachineViewerRepository viewerRepository,
                                             UserRepository userRepository) {
        return new AddMachineViewer(machineAccess, viewerRepository, userRepository);
    }

    @Bean
    public RemoveMachineViewer removeMachineViewer(MachineAccess machineAccess,
                                                   MachineViewerRepository viewerRepository) {
        return new RemoveMachineViewer(machineAccess, viewerRepository);
    }

    @Bean
    public GetMachineViewers getMachineViewers(MachineAccess machineAccess, MachineViewerRepository viewerRepository,
                                               UserRepository userRepository) {
        return new GetMachineViewers(machineAccess, viewerRepository, userRepository);
    }

    @Bean
    public DashboardController dashboardController(GetDashboardMachines getDashboardMachines,
                                                   GetDailySales getDailySales, GetProductSales getProductSales,
                                                   GetSalesDetail getSalesDetail,
                                                   GetDashboardStock getDashboardStock, RequestReader reader) {
        return new DashboardController(getDashboardMachines, getDailySales, getProductSales, getSalesDetail,
                getDashboardStock, reader);
    }

    @Bean
    public MachineViewerController machineViewerController(AddMachineViewer addMachineViewer,
                                                           RemoveMachineViewer removeMachineViewer,
                                                           GetMachineViewers getMachineViewers,
                                                           RequestReader reader) {
        return new MachineViewerController(addMachineViewer, removeMachineViewer, getMachineViewers, reader);
    }
}
