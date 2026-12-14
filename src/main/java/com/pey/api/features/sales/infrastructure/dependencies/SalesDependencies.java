package com.pey.api.features.sales.infrastructure.dependencies;

import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.sales.application.services.SaleDeliveryRecorder;
import com.pey.api.features.sales.application.usecases.ReportDeviceDelivery;
import com.pey.api.features.sales.application.usecases.GetActiveMachineSale;
import com.pey.api.features.sales.application.usecases.ConfirmMachineSaleDelivery;
import com.pey.api.features.sales.domain.repositories.MachineSaleRepository;
import com.pey.api.features.sales.infrastructure.adapters.MySQLMachineSaleRepository;
import com.pey.api.features.sales.infrastructure.controllers.DeviceDeliveryController;
import com.pey.api.features.sales.infrastructure.controllers.MachineSaleDeviceController;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import com.pey.api.features.sales.application.services.SaleReserver;
import com.pey.api.features.sales.application.usecases.CancelDeviceSale;
import com.pey.api.features.sales.application.usecases.GetDeviceConfig;
import com.pey.api.features.sales.application.usecases.GetDeviceSale;
import com.pey.api.features.sales.infrastructure.controllers.DeviceSaleController;
import org.springframework.beans.factory.annotation.Value;
import java.time.Duration;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.sales.application.usecases.StartSale;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import com.pey.api.features.sales.domain.repositories.MachineSaleLock;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import com.pey.api.features.sales.infrastructure.adapters.MySQLCodiChargeRepository;
import com.pey.api.features.sales.infrastructure.adapters.MySQLMachineSaleLock;
import com.pey.api.features.sales.infrastructure.adapters.MySQLSaleRepository;
import com.pey.api.features.sales.infrastructure.controllers.SalesDeviceController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;

@Configuration
public class SalesDependencies {
    @Bean
    public SaleRepository saleRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLSaleRepository(jdbcTemplate);
    }

    @Bean
    public CodiChargeRepository codiChargeRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLCodiChargeRepository(jdbcTemplate);
    }

    @Bean
    public MachineSaleLock machineSaleLock(JdbcTemplate jdbcTemplate) {
        return new MySQLMachineSaleLock(jdbcTemplate);
    }

    @Bean
    public SaleReserver saleReserver(
            MachineSaleLock machineSaleLock,
            SaleRepository saleRepository,
            CodiChargeRepository codiChargeRepository,
            LaneRepository laneRepository,
            LaneStockRepository laneStockRepository,
            ProductRepository productRepository,
            Clock clock
    ) {
        return new SaleReserver(machineSaleLock, saleRepository, codiChargeRepository, laneRepository,
                laneStockRepository, productRepository, clock);
    }

    @Bean
    public StartSale startSale(
            DeviceAccess deviceAccess,
            SaleReserver saleReserver,
            SaleRepository saleRepository,
            CodiChargeRepository codiChargeRepository,
            CodiGateway codiGateway,
            TransactionRunner transactionRunner,
            Clock clock
    ) {
        return new StartSale(deviceAccess, saleReserver, saleRepository, codiChargeRepository, codiGateway,
                transactionRunner, clock);
    }

    @Bean
    public GetDeviceConfig getDeviceConfig(DeviceAccess deviceAccess, LaneStockRepository laneStockRepository,
                                           ProductRepository productRepository) {
        return new GetDeviceConfig(deviceAccess, laneStockRepository, productRepository);
    }

    @Bean
    public GetDeviceSale getDeviceSale(
            DeviceAccess deviceAccess,
            SaleRepository saleRepository,
            CodiChargeRepository codiChargeRepository,
            Clock clock,
            @Value("${app.sales.expiration.margin-seconds:15}") long marginSeconds
    ) {
        return new GetDeviceSale(deviceAccess, saleRepository, codiChargeRepository, clock,
                Duration.ofSeconds(marginSeconds));
    }

    @Bean
    public CancelDeviceSale cancelDeviceSale(DeviceAccess deviceAccess, SaleRepository saleRepository,
                                             TransactionRunner transactionRunner, Clock clock) {
        return new CancelDeviceSale(deviceAccess, saleRepository, transactionRunner, clock);
    }

    @Bean
    public SalesDeviceController salesDeviceController(StartSale startSale, RequestReader reader) {
        return new SalesDeviceController(startSale, reader);
    }

    @Bean
    public DeviceSaleController deviceSaleController(GetDeviceConfig getDeviceConfig, StartSale startSale,
                                                     GetDeviceSale getDeviceSale, CancelDeviceSale cancelDeviceSale,
                                                     RequestReader reader) {
        return new DeviceSaleController(getDeviceConfig, startSale, getDeviceSale, cancelDeviceSale, reader);
    }

    @Bean
    public MachineSaleRepository machineSaleRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLMachineSaleRepository(jdbcTemplate);
    }

    @Bean
    public SaleDeliveryRecorder saleDeliveryRecorder(MachineSaleRepository saleRepository,
                                                     TransactionRunner transactionRunner, Clock clock) {
        return new SaleDeliveryRecorder(saleRepository, transactionRunner, clock);
    }

    @Bean
    public ReportDeviceDelivery reportDeviceDelivery(DeviceAccess deviceAccess, SaleDeliveryRecorder recorder) {
        return new ReportDeviceDelivery(deviceAccess, recorder);
    }

    @Bean
    public DeviceDeliveryController deviceDeliveryController(ReportDeviceDelivery reportDeviceDelivery,
                                                             RequestReader reader) {
        return new DeviceDeliveryController(reportDeviceDelivery, reader);
    }

    @Bean
    public GetActiveMachineSale getActiveMachineSale(DeviceAccess deviceAccess, MachineSaleRepository saleRepository) {
        return new GetActiveMachineSale(deviceAccess, saleRepository);
    }

    @Bean
    public ConfirmMachineSaleDelivery confirmMachineSaleDelivery(MachineAuthenticator authenticator,
                                                                 SaleDeliveryRecorder recorder) {
        return new ConfirmMachineSaleDelivery(authenticator, recorder);
    }

    @Bean
    public MachineSaleDeviceController machineSaleDeviceController(GetActiveMachineSale getActiveMachineSale,
                                                                   ConfirmMachineSaleDelivery confirmDelivery,
                                                                   RequestReader reader) {
        return new MachineSaleDeviceController(getActiveMachineSale, confirmDelivery, reader);
    }
}
