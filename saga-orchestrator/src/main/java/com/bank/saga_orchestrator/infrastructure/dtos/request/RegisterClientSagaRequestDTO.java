package com.bank.saga_orchestrator.infrastructure.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record RegisterClientSagaRequestDTO(
        @NotBlank String bankUid,
        @NotBlank String branchName,
        @NotBlank String branchAddress,
        @NotBlank String clientName,
        @NotBlank String clientAddress,
        @NotBlank String clientDu
) {
}
