package com.bank.saga_orchestrator.infrastructure.clients.dto;

public record BankBranchRequestDTO(String bankUid, String name, String address) {
}
