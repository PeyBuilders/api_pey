package com.pey.api.features.sales.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.sales.application.dto.request.StartSaleRequest;
import com.pey.api.features.sales.application.dto.response.StartSaleResponse;
import com.pey.api.features.sales.domain.entities.CodiCharge;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.exceptions.ActiveSaleException;
import com.pey.api.features.sales.domain.exceptions.SaleUnavailableException;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import com.pey.api.features.sales.domain.repositories.MachineSaleLock;
import com.pey.api.features.sales.domain.repositories.SaleRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

public class StartSale {
    private static final int QR_EXPIRATION_SECONDS = 360;
    private static final int CONCEPT_MAX_LENGTH = 40;
    private static final String CONCEPT_PREFIX = "Venta ";

    private final MachineAuthenticator machineAuthenticator;
    private final MachineSaleLock machineSaleLock;
    private final SaleRepository saleRepository;
    private final CodiChargeRepository codiChargeRepository;
    private final LaneRepository laneRepository;
    private final LaneStockRepository laneStockRepository;
    private final CodiGateway codiGateway;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public StartSale(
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
        this.machineAuthenticator = machineAuthenticator;
        this.machineSaleLock = machineSaleLock;
        this.saleRepository = saleRepository;
        this.codiChargeRepository = codiChargeRepository;
        this.laneRepository = laneRepository;
        this.laneStockRepository = laneStockRepository;
        this.codiGateway = codiGateway;
        this.transactionRunner = transactionRunner;
        this.clock = clock;
    }

    public StartSaleResponse execute(String machineKey, StartSaleRequest request) {
        Machine machine = machineAuthenticator.authenticate(machineKey);
        return transactionRunner.run(() -> start(machine, request));
    }

    private StartSaleResponse start(Machine machine, StartSaleRequest request) {
        machineSaleLock.lock(machine.getId());
        if (saleRepository.existsActiveByMachineId(machine.getId())) {
            throw new ActiveSaleException();
        }

        Lane lane = laneRepository.findByMachineIdAndLaneNumber(machine.getId(), request.laneNumber())
                .orElseThrow(LaneNotFoundException::new);
        LaneStock stock = laneStockRepository.findByLaneId(lane.getId())
                .orElseThrow(SaleUnavailableException::new);
        if (!stock.canSell()) {
            throw new SaleUnavailableException();
        }

        Sale createdSale = saleRepository.save(Sale.create(lane.getId(), lane.getProductId(), lane.getPrice()));
        CodiQr qr = codiGateway.createQr(
                createdSale.amount(),
                concept(stock.getProductName()),
                QR_EXPIRATION_SECONDS,
                Map.of("saleId", createdSale.id().toString())
        );

        Sale qrShownSale = createdSale.showQr(LocalDateTime.now(clock));
        saleRepository.save(qrShownSale);
        codiChargeRepository.save(new CodiCharge(createdSale.id(), qr.id(), qr.qrString(), qr.expiresAt()));

        return new StartSaleResponse(createdSale.id(), qr.qrString(), qr.expiresAt());
    }

    private String concept(String productName) {
        String concept = CONCEPT_PREFIX + productName.trim();
        return concept.length() <= CONCEPT_MAX_LENGTH ? concept : concept.substring(0, CONCEPT_MAX_LENGTH).trim();
    }
}
