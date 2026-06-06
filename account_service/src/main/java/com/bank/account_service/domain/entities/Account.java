package com.bank.account_service.domain.entities;

public record Account(
        String uid,
        String bankUid,
        String branchUid,
        String accountNumber,
        String status
) {
}
