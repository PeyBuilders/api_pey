package com.pey.api.features.sales.infrastructure.adapters;

import com.pey.api.features.sales.domain.repositories.MachineSaleLock;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
public class MySQLMachineSaleLock implements MachineSaleLock {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void lock(Long machineId) {
        jdbcTemplate.queryForObject("SELECT id FROM machines WHERE id = ? FOR UPDATE", Long.class, machineId);
    }
}
