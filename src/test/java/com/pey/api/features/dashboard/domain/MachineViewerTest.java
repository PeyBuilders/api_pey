package com.pey.api.features.dashboard.domain;

import com.pey.api.features.dashboard.domain.entities.MachineViewer;
import com.pey.api.features.dashboard.domain.exceptions.InvalidViewerException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MachineViewerTest {

    @Test
    void elDuenoDaAccesoAOtroUsuario() {
        MachineViewer viewer = MachineViewer.grant(1L, 7L, 8L);
        assertEquals(1L, viewer.getMachineId());
        assertEquals(8L, viewer.getUserId());
    }

    @Test
    void elDuenoNoSeAgregaComoViewer() {
        assertThrows(InvalidViewerException.class, () -> MachineViewer.grant(1L, 7L, 7L));
    }
}
