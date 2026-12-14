package com.pey.api.features.machines.domain.entities;

import com.pey.api.features.machines.domain.exceptions.MachineSaleNotFoundException;
import com.pey.api.features.machines.domain.exceptions.MachineSaleNotPaidException;
import com.pey.api.features.machines.domain.exceptions.MachineSaleNotPendingException;
import com.pey.api.features.machines.domain.exceptions.MachineSaleResultConflictException;
import java.util.Optional;
import java.util.function.Supplier;

public enum SaleDeliveryConfirmation {
    CONFIRMED(null),
    ALREADY_CONFIRMED(null),
    NOT_FOUND(MachineSaleNotFoundException::new),
    NOT_PAID(MachineSaleNotPaidException::new),
    CONFLICT(MachineSaleResultConflictException::new);

    private final Supplier<MachineSaleNotPendingException> rejection;

    SaleDeliveryConfirmation(Supplier<MachineSaleNotPendingException> rejection) {
        this.rejection = rejection;
    }

    public void ensureAccepted() {
        Optional.ofNullable(rejection).ifPresent(supplier -> {
            throw supplier.get();
        });
    }
}
