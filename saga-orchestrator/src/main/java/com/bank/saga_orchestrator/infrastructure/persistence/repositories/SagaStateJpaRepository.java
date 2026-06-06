package com.bank.saga_orchestrator.infrastructure.persistence.repositories;

import com.bank.saga_orchestrator.infrastructure.persistence.entities.SagaStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SagaStateJpaRepository extends JpaRepository<SagaStateEntity, Long> {
    Optional<SagaStateEntity> findBySagaId(String sagaId);
}
