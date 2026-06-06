package com.bank.saga_orchestrator.application.ports.out;

import com.bank.saga_orchestrator.domain.entities.SagaState;

import java.util.Optional;

public interface SagaStateRepositoryPort {
    SagaState save(SagaState sagaState);
    SagaState update(SagaState sagaState);
    Optional<SagaState> findBySagaId(String sagaId);
}
