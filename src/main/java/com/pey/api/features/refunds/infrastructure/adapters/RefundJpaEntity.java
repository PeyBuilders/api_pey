package com.pey.api.features.refunds.infrastructure.adapters;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "codi_payments")
@Getter
@NoArgsConstructor
public class RefundJpaEntity {

    @Id
    private Long id;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "refund_reference", length = 100)
    private String refundReference;
}
