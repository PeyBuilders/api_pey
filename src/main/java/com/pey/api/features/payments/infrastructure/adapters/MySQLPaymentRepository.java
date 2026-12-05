package com.pey.api.features.payments.infrastructure.adapters;

import com.pey.api.features.payments.domain.entities.Payment;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLPaymentRepository implements PaymentRepository {

    private final PaymentJpaRepository jpaRepository;

    @Override
    public Payment save(Payment payment) {
        return PaymentMapper.toDomain(jpaRepository.save(PaymentMapper.toEntity(payment)));
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return jpaRepository.findById(id).map(PaymentMapper::toDomain);
    }

    @Override
    public List<Payment> findByWalletId(Long walletId) {
        return jpaRepository.findByFromWalletIdOrToWalletIdOrderByCreatedAtDesc(walletId, walletId).stream()
                .map(PaymentMapper::toDomain)
                .toList();
    }
}
