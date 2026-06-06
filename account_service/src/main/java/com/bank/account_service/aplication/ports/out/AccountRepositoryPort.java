package com.bank.account_service.aplication.ports.out;

import com.bank.account_service.domain.entities.Account;

import java.util.Optional;

public interface AccountRepositoryPort {
    Account save(Account account);
    void rollback(String uid);
    Optional<Account> findByUid(String uid);
}
