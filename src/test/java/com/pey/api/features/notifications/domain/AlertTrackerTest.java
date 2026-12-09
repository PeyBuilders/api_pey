package com.pey.api.features.notifications.domain;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.AlertType;
import com.pey.api.features.notifications.domain.entities.LaneSnapshot;
import com.pey.api.features.notifications.domain.entities.PendingRefund;
import com.pey.api.features.notifications.domain.entities.StockLevel;
import com.pey.api.features.notifications.domain.services.AlertTracker;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlertTrackerTest {

    private final AlertTracker tracker = new AlertTracker();

    private LaneSnapshot lane(StockLevel level, int stock) {
        return LaneSnapshot.builder().laneId(1L).ownerId(7L).machineName("Maquina 1").laneNumber(3)
                .productName("Gomitas").stock(stock).level(level).build();
    }

    private PendingRefund refund(Long paymentId) {
        return PendingRefund.builder().paymentId(paymentId).ownerId(7L).machineName("Maquina 1").laneNumber(3)
                .outcome("DUPLICATE").amount(new BigDecimal("15.50")).build();
    }

    private List<Alert> scan(StockLevel level, int stock, PendingRefund... refunds) {
        return tracker.detect(List.of(lane(level, stock)), List.of(refunds));
    }

    @Test
    void laPrimeraRevisionNoAvisaLoQueYaEstaba() {
        assertTrue(scan(StockLevel.LOW, 2, refund(1L)).isEmpty());
    }

    @Test
    void avisaUnaSolaVezAlCruzarElUmbral() {
        scan(StockLevel.OK, 5);
        List<Alert> alerts = scan(StockLevel.LOW, 2);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.LOW_STOCK, alerts.get(0).getType());
        assertTrue(scan(StockLevel.LOW, 1).isEmpty());
    }

    @Test
    void avisaCuandoElCarrilSeVacia() {
        scan(StockLevel.OK, 5);
        scan(StockLevel.LOW, 1);
        List<Alert> alerts = scan(StockLevel.EMPTY, 0);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.EMPTY, alerts.get(0).getType());
        assertTrue(scan(StockLevel.EMPTY, 0).isEmpty());
    }

    @Test
    void deOkAVacioSoloMandaUnAviso() {
        scan(StockLevel.OK, 1);
        List<Alert> alerts = scan(StockLevel.EMPTY, 0);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.EMPTY, alerts.get(0).getType());
    }

    @Test
    void trasRecargarVuelveAAvisar() {
        scan(StockLevel.OK, 5);
        scan(StockLevel.LOW, 2);
        assertTrue(scan(StockLevel.OK, 10).isEmpty());
        assertEquals(1, scan(StockLevel.LOW, 2).size());
    }

    @Test
    void avisaCadaDevolucionPendienteUnaSolaVez() {
        scan(StockLevel.OK, 5);
        List<Alert> alerts = scan(StockLevel.OK, 5, refund(9L));
        assertEquals(1, alerts.size());
        assertEquals(AlertType.REFUND_PENDING, alerts.get(0).getType());
        assertTrue(alerts.get(0).getText().contains("#9"));
        assertTrue(scan(StockLevel.OK, 5, refund(9L)).isEmpty());
    }
}
