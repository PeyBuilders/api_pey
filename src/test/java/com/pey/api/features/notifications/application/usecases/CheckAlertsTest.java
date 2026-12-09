package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.domain.entities.AlertType;
import com.pey.api.features.notifications.domain.entities.Delivery;
import com.pey.api.features.notifications.domain.entities.StockLevel;
import com.pey.api.features.notifications.domain.services.AlertDetector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckAlertsTest {

    private FakeAlertSource source;
    private InMemoryAlertState state;
    private RecordingAlertSender sender;

    @BeforeEach
    void setUp() {
        source = new FakeAlertSource();
        state = new InMemoryAlertState();
        sender = new RecordingAlertSender();
    }

    private CheckAlerts newInstance() {
        return new CheckAlerts(source, state, new InMemoryNotificationSettings(), new AlertDetector(), sender);
    }

    @Test
    void laPrimeraRevisionSoloRegistraElEstadoSinAvisar() {
        source.setLane(1L, 7L, StockLevel.LOW, 2);
        assertEquals(0, newInstance().execute());
        assertEquals(0, sender.sent().size());
        assertEquals(StockLevel.LOW, state.findLaneLevels().get(1L));
    }

    @Test
    void avisaUnaSolaVezPorCruceDeUmbral() {
        CheckAlerts check = newInstance();
        source.setLane(1L, 7L, StockLevel.OK, 8);
        check.execute();
        source.setLane(1L, 7L, StockLevel.LOW, 2);
        assertEquals(1, check.execute());
        check.execute();
        check.execute();
        assertEquals(1, sender.sent().size());
        assertEquals(AlertType.LOW_STOCK, sender.sent().get(0).getType());
    }

    @Test
    void avisaDeNuevoSiSeRecargaYVuelveAbajar() {
        CheckAlerts check = newInstance();
        source.setLane(1L, 7L, StockLevel.OK, 8);
        check.execute();
        source.setLane(1L, 7L, StockLevel.LOW, 2);
        check.execute();
        source.setLane(1L, 7L, StockLevel.OK, 8);
        check.execute();
        source.setLane(1L, 7L, StockLevel.LOW, 2);
        check.execute();
        assertEquals(2, sender.sent().size());
    }

    @Test
    void unReinicioNoRepiteAvisosYaDados() {
        source.setLane(1L, 7L, StockLevel.OK, 8);
        newInstance().execute();
        source.setLane(1L, 7L, StockLevel.EMPTY, 0);
        newInstance().execute();
        newInstance().execute();
        assertEquals(1, sender.sent().size());
    }

    @Test
    void unCruceOcurridoConLaAppCaidaSeAvisaAlArrancar() {
        source.setLane(1L, 7L, StockLevel.OK, 8);
        newInstance().execute();
        source.setLane(1L, 7L, StockLevel.EMPTY, 0);
        source.addRefund(40L, 7L);
        assertEquals(2, newInstance().execute());
        assertEquals(AlertType.EMPTY, sender.sent().get(0).getType());
        assertEquals(AlertType.REFUND_PENDING, sender.sent().get(1).getType());
    }

    @Test
    void siElEnvioFallaSeReintentaEnLaSiguienteRevision() {
        CheckAlerts check = newInstance();
        source.setLane(1L, 7L, StockLevel.OK, 8);
        check.execute();
        source.setLane(1L, 7L, StockLevel.LOW, 2);
        sender.willReturn(Delivery.FAILED);
        assertEquals(0, check.execute());
        assertEquals(StockLevel.OK, state.findLaneLevels().get(1L));
        sender.willReturn(Delivery.DELIVERED);
        assertEquals(1, check.execute());
        assertEquals(StockLevel.LOW, state.findLaneLevels().get(1L));
        assertEquals(0, check.execute());
        assertEquals(2, sender.sent().size());
    }

    @Test
    void unAvisoSoloAlLogNoSeReintenta() {
        CheckAlerts check = newInstance();
        source.setLane(1L, 7L, StockLevel.OK, 8);
        check.execute();
        source.setLane(1L, 7L, StockLevel.LOW, 2);
        sender.willReturn(Delivery.LOGGED);
        assertEquals(1, check.execute());
        assertEquals(0, check.execute());
        assertEquals(1, sender.sent().size());
    }

    @Test
    void avisaCadaDevolucionPendienteUnaSolaVez() {
        CheckAlerts check = newInstance();
        source.addRefund(10L, 7L);
        source.addRefund(11L, 8L);
        assertEquals(2, check.execute());
        assertEquals(0, check.execute());
        source.addRefund(12L, 7L);
        assertEquals(1, check.execute());
        assertEquals(3, sender.sent().size());
    }

    @Test
    void unaDevolucionConEnvioFallidoSeReintenta() {
        CheckAlerts check = newInstance();
        source.addRefund(10L, 7L);
        sender.willReturn(Delivery.FAILED);
        assertEquals(0, check.execute());
        assertEquals(0, state.findNotifiedRefunds().size());
        sender.willReturn(Delivery.DELIVERED);
        assertEquals(1, check.execute());
        assertEquals(0, check.execute());
    }

    @Test
    void unaDevolucionYaRegistradaNoGeneraAvisoNuevo() {
        CheckAlerts check = newInstance();
        source.addRefund(10L, 7L);
        check.execute();
        source.clearRefunds();
        assertEquals(0, check.execute());
        assertEquals(1, sender.sent().size());
    }
}
