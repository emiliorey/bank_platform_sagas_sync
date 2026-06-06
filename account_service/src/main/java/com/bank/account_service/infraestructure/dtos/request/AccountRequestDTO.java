package com.bank.account_service.infraestructure.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record AccountRequestDTO(
        @NotBlank String bankUid,
        @NotBlank String branchUid
) {
}
