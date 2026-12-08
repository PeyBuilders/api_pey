package com.pey.api.features.machines.domain.gateways;

public interface MachineKeyService {
    String generate();

    String hash(String rawKey);
}
