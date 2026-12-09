package com.pey.api.features.dashboard.infrastructure.adapters;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class MachineViewerJpaId implements Serializable {

    private Long machineId;
    private Long userId;
}
