package com.pey.api.features.sales.domain.repositories;

public interface MachineSaleLock {
    void lock(Long machineId);
}
