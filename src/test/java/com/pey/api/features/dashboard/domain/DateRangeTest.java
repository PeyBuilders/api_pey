package com.pey.api.features.dashboard.domain;

import com.pey.api.features.dashboard.domain.entities.DateRange;
import com.pey.api.features.dashboard.domain.exceptions.InvalidDashboardQueryException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DateRangeTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    @Test
    void sinFechasUsaLosUltimosSieteDias() {
        DateRange range = DateRange.of(null, null, TODAY);
        assertEquals(LocalDate.of(2026, 12, 3), range.from());
        assertEquals(TODAY, range.to());
    }

    @Test
    void aceptaUnSoloDia() {
        DateRange range = DateRange.of("2026-12-08", "2026-12-08", TODAY);
        assertEquals(range.from(), range.to());
    }

    @Test
    void rechazaFromDespuesDeTo() {
        assertThrows(InvalidDashboardQueryException.class, () -> DateRange.of("2026-12-09", "2026-12-01", TODAY));
    }

    @Test
    void rechazaFormatoInvalido() {
        assertThrows(InvalidDashboardQueryException.class, () -> DateRange.of("09/12/2026", null, TODAY));
    }

    @Test
    void rechazaRangoMuyLargo() {
        assertThrows(InvalidDashboardQueryException.class, () -> DateRange.of("2026-01-01", "2026-12-09", TODAY));
    }
}
