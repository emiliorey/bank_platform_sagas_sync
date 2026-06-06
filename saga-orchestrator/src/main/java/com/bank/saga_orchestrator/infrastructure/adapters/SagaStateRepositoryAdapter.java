package com.bank.saga_orchestrator.infrastructure.adapters;

import com.bank.saga_orchestrator.application.ports.out.SagaStateRepositoryPort;
import com.bank.saga_orchestrator.domain.entities.SagaState;
import com.bank.saga_orchestrator.infrastructure.mappers.SagaStateMapper;
import com.bank.saga_orchestrator.infrastructure.persistence.repositories.SagaStateJpaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@AllArgsConstructor
@Slf4j
public class SagaStateRepositoryAdapter implements SagaStateRepositoryPort {

    private final SagaStateJpaRepository sagaStateJpaRepository;
    private final SagaStateMapper sagaStateMapper;

    @Override
    public SagaState save(SagaState sagaState) {
        log.info("SagaStateRepositoryAdapter.save sagaId={} status={}", sagaState.sagaId(), sagaState.status());
        return sagaStateMapper.toDomain(
                sagaStateJpaRepository.save(sagaStateMapper.toEntity(sagaState)));
    }

    @Override
    public SagaState update(SagaState sagaState) {
        log.info("SagaStateRepositoryAdapter.update sagaId={} status={}", sagaState.sagaId(), sagaState.status());
        var entity = sagaStateJpaRepository.findBySagaId(sagaState.sagaId())
                .orElseThrow(() -> new EntityNotFoundException("Saga not found: " + sagaState.sagaId()));
        entity.setStatus(sagaState.status());
        entity.setBranchUid(sagaState.branchUid());
        entity.setAccountUid(sagaState.accountUid());
        entity.setClientUid(sagaState.clientUid());
        entity.setErrorMessage(sagaState.errorMessage());
        return sagaStateMapper.toDomain(sagaStateJpaRepository.save(entity));
    }

    @Override
    public Optional<SagaState> findBySagaId(String sagaId) {
        return sagaStateJpaRepository.findBySagaId(sagaId).map(sagaStateMapper::toDomain);
    }
}
