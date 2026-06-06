package com.bank.saga_orchestrator.infrastructure.clients.dto;

public record ClientResponseDTO(String uid, String branchUid, String name, String address, String du) {
}
