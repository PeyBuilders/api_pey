package com.pey.api.features.peoples.infrastructure.adapters;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonJpaRepository extends JpaRepository<PersonJpaEntity, Long> {
}
