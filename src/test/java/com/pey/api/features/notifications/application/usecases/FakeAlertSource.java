package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.domain.entities.LaneSnapshot;
import com.pey.api.features.notifications.domain.entities.PendingRefund;
import com.pey.api.features.notifications.domain.entities.StockLevel;
import com.pey.api.features.notifications.domain.repositories.AlertSourceRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class FakeAlertSource implements AlertSourceRepository {

    private final List<LaneSnapshot> lanes = new ArrayList<>();
    private final List<PendingRefund> refunds = new ArrayList<>();

    public void setLane(long laneId, long ownerId, StockLevel level, int stock) {
        lanes.removeIf(lane -> lane.getLaneId() == laneId);
        lanes.add(LaneSnapshot.builder().laneId(laneId).ownerId(ownerId).machineName("Máquina").laneNumber(1)
                .productName("Agua").stock(stock).level(level).build());
    }

    public void addRefund(long paymentId, long ownerId) {
        refunds.add(PendingRefund.builder().paymentId(paymentId).ownerId(ownerId).machineName("Máquina")
                .laneNumber(1).outcome("LATE").amount(new BigDecimal("15.50")).build());
    }

    public void clearRefunds() {
        refunds.clear();
    }

    @Override
    public List<LaneSnapshot> findLaneSnapshots() {
        return List.copyOf(lanes);
    }

    @Override
    public List<PendingRefund> findPendingRefunds() {
        return List.copyOf(refunds);
    }
}
