package com.pey.api.features.inventory.infrastructure.dependencies;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import com.pey.api.features.inventory.application.services.OwnedLaneChecker;
import com.pey.api.features.inventory.application.usecases.GetLaneMovements;
import com.pey.api.features.inventory.application.usecases.GetMachineStock;
import com.pey.api.features.inventory.application.usecases.RecordStockMovement;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.inventory.domain.repositories.StockMovementRepository;
import com.pey.api.features.inventory.infrastructure.adapters.MySQLLaneStockRepository;
import com.pey.api.features.inventory.infrastructure.adapters.MySQLStockMovementRepository;
import com.pey.api.features.inventory.infrastructure.adapters.StockMovementJpaRepository;
import com.pey.api.features.inventory.infrastructure.controllers.InventoryController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryDependencies {

    @Bean
    public StockMovementRepository stockMovementRepository(StockMovementJpaRepository jpaRepository) {
        return new MySQLStockMovementRepository(jpaRepository);
    }

    @Bean
    public LaneStockRepository laneStockRepository(StockMovementJpaRepository jpaRepository) {
        return new MySQLLaneStockRepository(jpaRepository);
    }

    @Bean
    public OwnedLaneChecker ownedLaneChecker(MachineRepository machineRepository, LaneRepository laneRepository) {
        return new OwnedLaneChecker(machineRepository, laneRepository);
    }

    @Bean
    public RecordStockMovement recordStockMovement(OwnedLaneChecker checker, LaneStockRepository laneStockRepository,
                                                   StockMovementRepository movementRepository) {
        return new RecordStockMovement(checker, laneStockRepository, movementRepository);
    }

    @Bean
    public GetMachineStock getMachineStock(OwnedLaneChecker checker, LaneStockRepository laneStockRepository) {
        return new GetMachineStock(checker, laneStockRepository);
    }

    @Bean
    public GetLaneMovements getLaneMovements(OwnedLaneChecker checker, StockMovementRepository movementRepository) {
        return new GetLaneMovements(checker, movementRepository);
    }

    @Bean
    public InventoryController inventoryController(RecordStockMovement recordStockMovement,
                                                   GetMachineStock getMachineStock,
                                                   GetLaneMovements getLaneMovements, RequestReader reader) {
        return new InventoryController(recordStockMovement, getMachineStock, getLaneMovements, reader);
    }
}
