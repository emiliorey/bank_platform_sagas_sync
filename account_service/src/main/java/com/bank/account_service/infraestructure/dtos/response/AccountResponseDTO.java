package com.bank.account_service.infraestructure.dtos.response;

public record AccountResponseDTO(
        String uid,
        String bankUid,
        String branchUid,
        String accountNumber,
        String status
) {
}
