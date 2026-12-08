package com.pey.api.features.machines.infrastructure.adapters;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "machine_status")
@Getter
@Setter
@NoArgsConstructor
public class MachineStatusJpaEntity {

    @Id
    @Column(name = "machine_id")
    private Long machineId;

    @Column(name = "firmware_version", length = 30)
    private String firmwareVersion;

    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;
}
