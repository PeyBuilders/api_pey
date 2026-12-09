package com.pey.api.features.notifications.domain;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.AlertType;
import com.pey.api.features.notifications.domain.entities.LaneSnapshot;
import com.pey.api.features.notifications.domain.entities.StockLevel;
import com.pey.api.features.notifications.domain.services.AlertDetector;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlertDetectorTest {

    private final AlertDetector detector = new AlertDetector();

    private LaneSnapshot lane(StockLevel level, int stock) {
        return LaneSnapshot.builder().laneId(1L).ownerId(7L).machineName("Máquina 1").laneNumber(3)
                .productName("Agua").stock(stock).level(level).build();
    }

    @Test
    void unCarrilSinHistorialNoAvisa() {
        assertTrue(detector.laneAlert(lane(StockLevel.EMPTY, 0), null).isEmpty());
    }

    @Test
    void avisaAlPasarDeOkAPocasExistencias() {
        Optional<Alert> alert = detector.laneAlert(lane(StockLevel.LOW, 2), StockLevel.OK);
        assertTrue(alert.isPresent());
        assertEquals(AlertType.LOW_STOCK, alert.get().getType());
        assertEquals(7L, alert.get().getUserId());
        assertTrue(alert.get().getText().contains("Quedan 2"));
    }

    @Test
    void avisaUnaSolaVezAlPasarDeOkAVacio() {
        Optional<Alert> alert = detector.laneAlert(lane(StockLevel.EMPTY, 0), StockLevel.OK);
        assertEquals(AlertType.EMPTY, alert.orElseThrow().getType());
    }

    @Test
    void avisaAlPasarDePocasExistenciasAVacio() {
        Optional<Alert> alert = detector.laneAlert(lane(StockLevel.EMPTY, 0), StockLevel.LOW);
        assertEquals(AlertType.EMPTY, alert.orElseThrow().getType());
    }

    @Test
    void noRepiteMientrasElNivelNoEmpeore() {
        assertTrue(detector.laneAlert(lane(StockLevel.LOW, 2), StockLevel.LOW).isEmpty());
        assertTrue(detector.laneAlert(lane(StockLevel.EMPTY, 0), StockLevel.EMPTY).isEmpty());
    }

    @Test
    void noAvisaAlRecuperarseElStock() {
        assertTrue(detector.laneAlert(lane(StockLevel.OK, 8), StockLevel.EMPTY).isEmpty());
        assertTrue(detector.laneAlert(lane(StockLevel.LOW, 2), StockLevel.EMPTY).isEmpty());
    }
}
