package com.bank.account_service.infraestructure.mappers;

import com.bank.account_service.domain.entities.Account;
import com.bank.account_service.infraestructure.dtos.request.AccountRequestDTO;
import com.bank.account_service.infraestructure.dtos.response.AccountResponseDTO;
import com.bank.account_service.infraestructure.repositories.persistence.entities.AccountEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-06T09:28:52-0300",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class AccountMapperImpl implements AccountMapper {

    @Override
    public Account toDomain(AccountEntity entity) {
        if ( entity == null ) {
            return null;
        }

        String uid = null;
        String bankUid = null;
        String branchUid = null;
        String accountNumber = null;
        String status = null;

        uid = entity.getUid();
        bankUid = entity.getBankUid();
        branchUid = entity.getBranchUid();
        accountNumber = entity.getAccountNumber();
        status = entity.getStatus();

        Account account = new Account( uid, bankUid, branchUid, accountNumber, status );

        return account;
    }

    @Override
    public AccountEntity toEntity(Account account) {
        if ( account == null ) {
            return null;
        }

        AccountEntity accountEntity = new AccountEntity();

        accountEntity.setUid( account.uid() );
        accountEntity.setAccountNumber( account.accountNumber() );
        accountEntity.setBankUid( account.bankUid() );
        accountEntity.setBranchUid( account.branchUid() );
        accountEntity.setStatus( account.status() );

        return accountEntity;
    }

    @Override
    public AccountResponseDTO toDTO(Account account) {
        if ( account == null ) {
            return null;
        }

        String uid = null;
        String bankUid = null;
        String branchUid = null;
        String accountNumber = null;
        String status = null;

        uid = account.uid();
        bankUid = account.bankUid();
        branchUid = account.branchUid();
        accountNumber = account.accountNumber();
        status = account.status();

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO( uid, bankUid, branchUid, accountNumber, status );

        return accountResponseDTO;
    }

    @Override
    public Account toDomain(AccountRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        String bankUid = null;
        String branchUid = null;

        bankUid = dto.bankUid();
        branchUid = dto.branchUid();

        String uid = null;
        String accountNumber = null;
        String status = null;

        Account account = new Account( uid, bankUid, branchUid, accountNumber, status );

        return account;
    }
}
