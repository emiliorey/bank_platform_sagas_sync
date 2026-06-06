package com.bank.account_service.infraestructure.mappers;

import com.bank.account_service.domain.entities.Account;
import com.bank.account_service.infraestructure.dtos.request.AccountRequestDTO;
import com.bank.account_service.infraestructure.dtos.response.AccountResponseDTO;
import com.bank.account_service.infraestructure.repositories.persistence.entities.AccountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    Account toDomain(AccountEntity entity);

    AccountEntity toEntity(Account account);

    AccountResponseDTO toDTO(Account account);

    @Mapping(target = "uid", ignore = true)
    @Mapping(target = "accountNumber", ignore = true)
    @Mapping(target = "status", ignore = true)
    Account toDomain(AccountRequestDTO dto);
}
