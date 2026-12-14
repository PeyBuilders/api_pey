package com.pey.api.features.dashboard.domain.entities;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MachineRoleTest {

    private final SaleDetail sale = SaleDetail.builder()
            .saleId(1L)
            .transactionId("txn-1")
            .peyPaidAt(LocalDateTime.of(2030, 1, 1, 0, 0))
            .build();

    @Test
    void elJuradoNoVeLasReferenciasDelPago() {
        SaleDetail visible = MachineRole.VIEWER.visible(sale);

        assertEquals(1L, visible.getSaleId());
        assertNull(visible.getTransactionId());
        assertNull(visible.getPeyPaidAt());
    }

    @Test
    void elDuenoVeTodo() {
        assertEquals("txn-1", MachineRole.OWNER.visible(sale).getTransactionId());
    }
}
