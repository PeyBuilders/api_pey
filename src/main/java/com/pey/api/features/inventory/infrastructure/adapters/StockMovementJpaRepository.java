package com.pey.api.features.inventory.infrastructure.adapters;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockMovementJpaRepository extends JpaRepository<StockMovementJpaEntity, Long> {

    String LANE_STOCK_COLUMNS = "SELECT lane_id AS laneId, machine_id AS machineId, lane_number AS laneNumber, "
            + "product_id AS productId, product_name AS productName, price, capacity, "
            + "low_stock_threshold AS lowStockThreshold, is_enabled AS enabled, stock, reserved, available, "
            + "stock_status AS stockStatus FROM v_lane_stock ";

    List<StockMovementJpaEntity> findByLaneIdOrderByIdDesc(Long laneId, Pageable pageable);

    @Query(value = LANE_STOCK_COLUMNS + "WHERE lane_id = :laneId", nativeQuery = true)
    Optional<LaneStockView> findLaneStock(@Param("laneId") Long laneId);

    @Query(value = LANE_STOCK_COLUMNS + "WHERE machine_id = :machineId ORDER BY lane_number", nativeQuery = true)
    List<LaneStockView> findMachineStock(@Param("machineId") Long machineId);
}
