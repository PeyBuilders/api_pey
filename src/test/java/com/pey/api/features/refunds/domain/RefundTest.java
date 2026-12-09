package com.pey.api.features.refunds.domain;

import com.pey.api.features.refunds.domain.entities.PaymentOutcome;
import com.pey.api.features.refunds.domain.entities.Refund;
import com.pey.api.features.refunds.domain.entities.RefundStatus;
import com.pey.api.features.refunds.domain.exceptions.InvalidRefundStatusException;
import com.pey.api.features.refunds.domain.exceptions.RefundAlreadyDoneException;
import com.pey.api.features.refunds.domain.exceptions.RefundNotAllowedException;
import com.pey.api.features.refunds.domain.exceptions.RefundNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RefundTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 8, 12, 0);

    private Refund refund(PaymentOutcome outcome, String saleStatus, LocalDateTime refundedAt) {
        return Refund.builder().paymentId(1L).ownerId(7L).outcome(outcome).saleStatus(saleStatus)
                .refundedAt(refundedAt).status(refundedAt == null ? RefundStatus.PENDING : RefundStatus.DONE)
                .build();
    }

    @Test
    void registrarDevolucionLaPasaADone() {
        Refund refund = refund(PaymentOutcome.LATE, "PAID_AFTER_EXPIRY", null);
        refund.register("  SPEI123  ", NOW);
        assertEquals(RefundStatus.DONE, refund.getStatus());
        assertEquals(NOW, refund.getRefundedAt());
        assertEquals("SPEI123", refund.getRefundReference());
    }

    @Test
    void permiteDevolverAppliedSiLaEntregaFallo() {
        Refund refund = refund(PaymentOutcome.APPLIED, "DELIVERY_FAILED", null);
        refund.register("SPEI123", NOW);
        assertEquals(RefundStatus.DONE, refund.getStatus());
    }

    @Test
    void rechazaDevolverAppliedSiSeEntrego() {
        assertThrows(RefundNotAllowedException.class,
                () -> refund(PaymentOutcome.APPLIED, "DELIVERED", null).register("SPEI123", NOW));
    }

    @Test
    void rechazaDevolverDosVeces() {
        assertThrows(RefundAlreadyDoneException.class,
                () -> refund(PaymentOutcome.DUPLICATE, "DELIVERED", NOW).register("SPEI123", NOW));
    }

    @Test
    void otroDuenoRecibeNoEncontrado() {
        assertThrows(RefundNotFoundException.class,
                () -> refund(PaymentOutcome.LATE, "PAID_AFTER_EXPIRY", null).ensureOwnedBy(99L));
    }

    @Test
    void filtroDeEstado() {
        assertNull(RefundStatus.fromParam(null));
        assertEquals(RefundStatus.REVIEW, RefundStatus.fromParam("review"));
        assertThrows(InvalidRefundStatusException.class, () -> RefundStatus.fromParam("otro"));
    }
}
