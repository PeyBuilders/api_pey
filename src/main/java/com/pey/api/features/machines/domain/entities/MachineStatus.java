package com.pey.api.features.machines.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MachineStatus {

    public static final Duration ONLINE_WINDOW = Duration.ofSeconds(30);

    private Long machineId;
    private String firmwareVersion;
    private LocalDateTime lastSeenAt;

    public static MachineStatus unknown(Long machineId) {
        return MachineStatus.builder().machineId(machineId).build();
    }

    public void heartbeat(String firmwareVersion, LocalDateTime now) {
        if (firmwareVersion != null && !firmwareVersion.isBlank()) {
            this.firmwareVersion = firmwareVersion.trim();
        }
        this.lastSeenAt = now;
    }

    public boolean isOnline(LocalDateTime now) {
        return lastSeenAt != null && !lastSeenAt.plus(ONLINE_WINDOW).isBefore(now);
    }
}
