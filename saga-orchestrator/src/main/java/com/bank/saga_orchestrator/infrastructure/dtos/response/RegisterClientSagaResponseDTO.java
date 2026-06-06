package com.bank.saga_orchestrator.infrastructure.dtos.response;

public record RegisterClientSagaResponseDTO(
        String sagaId,
        String status,
        String bankUid,
        String branchUid,
        String accountUid,
        String clientUid,
        String errorMessage
) {
}
