package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.Delivery;
import com.pey.api.features.notifications.domain.entities.LaneSnapshot;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.entities.PendingRefund;
import com.pey.api.features.notifications.domain.entities.StockLevel;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import com.pey.api.features.notifications.domain.repositories.AlertSourceRepository;
import com.pey.api.features.notifications.domain.repositories.AlertStateRepository;
import com.pey.api.features.notifications.domain.repositories.NotificationSettingsRepository;
import com.pey.api.features.notifications.domain.services.AlertDetector;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
public class CheckAlerts {

    private final AlertSourceRepository sourceRepository;
    private final AlertStateRepository stateRepository;
    private final NotificationSettingsRepository settingsRepository;
    private final AlertDetector detector;
    private final AlertSender sender;

    public int execute() {
        int sent = checkLanes();
        return sent + checkRefunds();
    }

    private int checkLanes() {
        int sent = 0;
        Map<Long, StockLevel> known = stateRepository.findLaneLevels();
        Map<Long, StockLevel> toSave = new HashMap<>();
        for (LaneSnapshot lane : sourceRepository.findLaneSnapshots()) {
            Optional<Alert> alert = detector.laneAlert(lane, known.get(lane.getLaneId()));
            if (alert.isPresent()) {
                if (deliver(alert.get()) == Delivery.FAILED) {
                    continue;
                }
                sent++;
            }
            toSave.put(lane.getLaneId(), lane.getLevel());
        }
        stateRepository.saveLaneLevels(toSave);
        return sent;
    }

    private int checkRefunds() {
        int sent = 0;
        Set<Long> notified = stateRepository.findNotifiedRefunds();
        for (PendingRefund refund : sourceRepository.findPendingRefunds()) {
            if (notified.contains(refund.getPaymentId())) {
                continue;
            }
            if (deliver(Alert.forRefund(refund)) == Delivery.FAILED) {
                continue;
            }
            stateRepository.markRefundNotified(refund.getPaymentId());
            sent++;
        }
        return sent;
    }

    private Delivery deliver(Alert alert) {
        NotificationSettings settings = settingsRepository.findByUserId(alert.getUserId())
                .orElseGet(() -> NotificationSettings.empty(alert.getUserId()));
        return sender.send(alert, settings);
    }
}
