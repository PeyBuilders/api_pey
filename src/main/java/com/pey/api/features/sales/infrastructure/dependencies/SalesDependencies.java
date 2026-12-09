package com.pey.api.features.sales.infrastructure.dependencies;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.sales.application.usecases.StartSale;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import com.pey.api.features.sales.domain.repositories.MachineSaleLock;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import com.pey.api.features.sales.infrastructure.adapters.MySQLSalesRepository;
import com.pey.api.features.sales.infrastructure.controllers.SalesDeviceController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;

@Configuration
public class SalesDependencies {
    @Bean
    public MySQLSalesRepository mySQLSalesRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLSalesRepository(jdbcTemplate);
    }

    @Bean
    public SaleRepository saleRepository(MySQLSalesRepository repository) {
        return repository;
    }

    @Bean
    public CodiChargeRepository codiChargeRepository(MySQLSalesRepository repository) {
        return repository;
    }

    @Bean
    public MachineSaleLock machineSaleLock(MySQLSalesRepository repository) {
        return repository;
    }

    @Bean
    public StartSale startSale(
            MachineAuthenticator machineAuthenticator,
            MachineSaleLock machineSaleLock,
            SaleRepository saleRepository,
            CodiChargeRepository codiChargeRepository,
            LaneRepository laneRepository,
            LaneStockRepository laneStockRepository,
            CodiGateway codiGateway,
            TransactionRunner transactionRunner,
            Clock clock
    ) {
        return new StartSale(machineAuthenticator, machineSaleLock, saleRepository, codiChargeRepository,
                laneRepository, laneStockRepository, codiGateway, transactionRunner, clock);
    }

    @Bean
    public SalesDeviceController salesDeviceController(StartSale startSale, RequestReader reader) {
        return new SalesDeviceController(startSale, reader);
    }
}
