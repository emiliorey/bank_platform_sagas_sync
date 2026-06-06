package com.bank.account_service.aplication.ports.in;

public interface RollbackAccountUseCase {
    void rollback(String uid);
}
