package com.bank.saga_orchestrator.infrastructure.clients.dto;

public record ClientRequestDTO(String branchUid, String name, String address, String du) {
}
