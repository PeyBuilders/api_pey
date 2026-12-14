package com.pey.api.features.sales.application.services;

import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import com.pey.api.features.sales.domain.entities.CodiCharge;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.entities.SaleStatus;
import com.pey.api.features.sales.domain.exceptions.ActiveSaleException;
import com.pey.api.features.sales.domain.exceptions.SaleUnavailableException;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import com.pey.api.features.sales.domain.repositories.MachineSaleLock;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import lombok.RequiredArgsConstructor;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

@RequiredArgsConstructor
public class SaleReserver {

    private final MachineSaleLock machineSaleLock;
    private final SaleRepository saleRepository;
    private final CodiChargeRepository codiChargeRepository;
    private final LaneRepository laneRepository;
    private final LaneStockRepository laneStockRepository;
    private final ProductRepository productRepository;
    private final Clock clock;

    public SaleReservation reserve(Machine machine, int laneNumber) {
        machineSaleLock.lock(machine.getId());
        Optional<Sale> active = saleRepository.findActiveByMachineId(machine.getId());
        Lane lane = laneRepository.findByMachineIdAndLaneNumber(machine.getId(), laneNumber)
                .orElseThrow(LaneNotFoundException::new);
        return active.map(sale -> resume(sale, lane)).orElseGet(() -> create(lane));
    }

    private SaleReservation resume(Sale sale, Lane lane) {
        if (sale.status() != SaleStatus.QR_SHOWN || !sale.laneId().equals(lane.getId())) {
            throw new ActiveSaleException();
        }
        CodiCharge charge = codiChargeRepository.findBySaleId(sale.id())
                .filter(found -> found.expiresAt().isAfter(LocalDateTime.now(clock)))
                .orElseThrow(ActiveSaleException::new);
        return new SaleReservation(sale, null, charge);
    }

    private SaleReservation create(Lane lane) {
        LaneStock stock = laneStockRepository.findByLaneId(lane.getId())
                .filter(LaneStock::canSell)
                .orElseThrow(SaleUnavailableException::new);
        productRepository.findById(lane.getProductId())
                .filter(Product::isActive)
                .orElseThrow(SaleUnavailableException::new);
        Sale sale = saleRepository.save(Sale.create(lane.getId(), lane.getProductId(), lane.getPrice()));
        return new SaleReservation(sale, stock.getProductName(), null);
    }
}
