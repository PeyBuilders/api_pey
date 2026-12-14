package com.pey.api.features.sales.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.sales.application.dto.request.StartSaleRequest;
import com.pey.api.features.sales.application.dto.response.StartSaleResponse;
import com.pey.api.features.sales.application.services.SaleReservation;
import com.pey.api.features.sales.application.services.SaleReserver;
import com.pey.api.features.sales.domain.entities.CodiCharge;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import lombok.RequiredArgsConstructor;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
public class StartSale {

    private static final int QR_EXPIRATION_SECONDS = 360;
    private static final int CONCEPT_MAX_LENGTH = 40;
    private static final String CONCEPT_PREFIX = "Venta ";

    private final DeviceAccess deviceAccess;
    private final SaleReserver saleReserver;
    private final SaleRepository saleRepository;
    private final CodiChargeRepository codiChargeRepository;
    private final CodiGateway codiGateway;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public StartSaleResponse execute(String machineKey, StartSaleRequest request) {
        return start(deviceAccess.open(machineKey), request.laneNumber());
    }

    public StartSaleResponse execute(String machineKey, String machineId, StartSaleRequest request) {
        return start(deviceAccess.open(machineKey, machineId), request.laneNumber());
    }

    private StartSaleResponse start(Machine machine, int laneNumber) {
        SaleReservation reservation = transactionRunner.run(() -> saleReserver.reserve(machine, laneNumber));
        CodiCharge charge = Optional.ofNullable(reservation.shownCharge())
                .orElseGet(() -> charge(reservation));
        long remaining = Duration.between(LocalDateTime.now(clock), charge.expiresAt()).toSeconds();
        return new StartSaleResponse(reservation.sale().id(), charge.qrContent(), charge.expiresAt(),
                reservation.sale().amount(), Math.max(0, remaining));
    }

    private CodiCharge charge(SaleReservation reservation) {
        Sale sale = reservation.sale();
        CodiQr qr = createQr(sale, reservation.productName());
        return transactionRunner.run(() -> {
            saleRepository.save(sale.showQr(LocalDateTime.now(clock)));
            return codiChargeRepository.save(new CodiCharge(sale.id(), qr.id(), qr.qrString(), qr.expiresAt()));
        });
    }

    private CodiQr createQr(Sale sale, String productName) {
        try {
            return codiGateway.createQr(sale.amount(), concept(productName), QR_EXPIRATION_SECONDS,
                    Map.of("saleId", sale.id().toString()));
        } catch (RuntimeException exception) {
            transactionRunner.run(() -> {
                saleRepository.discardCreated(sale.id());
                return null;
            });
            throw exception;
        }
    }

    private String concept(String productName) {
        String concept = CONCEPT_PREFIX + productName.trim();
        return concept.length() <= CONCEPT_MAX_LENGTH ? concept : concept.substring(0, CONCEPT_MAX_LENGTH).trim();
    }
}
