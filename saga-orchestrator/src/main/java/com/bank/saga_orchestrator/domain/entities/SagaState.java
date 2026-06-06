package com.bank.saga_orchestrator.domain.entities;

public record SagaState(
        String sagaId,
        String status,
        String bankUid,
        String branchUid,
        String accountUid,
        String clientUid,
        String errorMessage
) {
}
