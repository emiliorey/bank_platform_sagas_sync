package com.bank.account_service.aplication.ports.in;

import com.bank.account_service.domain.entities.Account;

public interface CreateAccountUseCase {
    Account create(Account account);
}
