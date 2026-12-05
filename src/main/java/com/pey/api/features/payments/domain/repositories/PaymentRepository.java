package com.pey.api.features.payments.domain.repositories;

import com.pey.api.features.payments.domain.entities.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository {
    Payment save(Payment payment);

    Optional<Payment> findById(Long id);

    List<Payment> findByWalletId(Long walletId);
}
