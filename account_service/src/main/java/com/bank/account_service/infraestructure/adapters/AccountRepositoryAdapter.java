package com.bank.account_service.infraestructure.adapters;

import com.bank.account_service.aplication.ports.out.AccountRepositoryPort;
import com.bank.account_service.domain.entities.Account;
import com.bank.account_service.infraestructure.mappers.AccountMapper;
import com.bank.account_service.infraestructure.repositories.persistence.entities.AccountEntity;
import com.bank.account_service.infraestructure.repositories.persistence.repositories.AccountRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@AllArgsConstructor
@Slf4j
public class AccountRepositoryAdapter implements AccountRepositoryPort {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    @Override
    public Account save(Account account) {
        log.info("AccountRepositoryAdapter.save ...");
        AccountEntity entity = accountMapper.toEntity(account);
        entity.setAccountNumber("ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        entity.setStatus("ACTIVE");
        return accountMapper.toDomain(accountRepository.save(entity));
    }

    @Override
    public void rollback(String uid) {
        log.info("AccountRepositoryAdapter.rollback uid={}", uid);
        AccountEntity entity = accountRepository.findByUid(uid)
                .orElseThrow(() -> new EntityNotFoundException("Account not found: " + uid));
        entity.setStatus("ROLLED_BACK");
        entity.setEnabled(false);
        accountRepository.save(entity);
    }

    @Override
    public Optional<Account> findByUid(String uid) {
        log.info("AccountRepositoryAdapter.findByUid uid={}", uid);
        return accountRepository.findByUid(uid).map(accountMapper::toDomain);
    }
}
