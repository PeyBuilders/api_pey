package com.pey.api.features.notifications.domain.repositories;

import com.pey.api.features.notifications.domain.entities.LaneSnapshot;
import com.pey.api.features.notifications.domain.entities.PendingRefund;

import java.util.List;

public interface AlertSourceRepository {
    List<LaneSnapshot> findLaneSnapshots();

    List<PendingRefund> findPendingRefunds();
}
