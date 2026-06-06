package com.bank.account_service.aplication.service;

import com.bank.account_service.aplication.ports.in.CreateAccountUseCase;
import com.bank.account_service.aplication.ports.in.RollbackAccountUseCase;
import com.bank.account_service.aplication.ports.out.AccountRepositoryPort;
import com.bank.account_service.domain.entities.Account;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class AccountService implements CreateAccountUseCase, RollbackAccountUseCase {

    private final AccountRepositoryPort accountRepositoryPort;

    @Override
    public Account create(Account account) {
        log.info("AccountService.create ...");
        return accountRepositoryPort.save(account);
    }

    @Override
    public void rollback(String uid) {
        log.info("AccountService.rollback uid={}", uid);
        accountRepositoryPort.rollback(uid);
    }
}
