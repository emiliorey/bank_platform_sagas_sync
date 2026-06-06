package com.bank.account_service.infraestructure.controllers;

import com.bank.account_service.aplication.ports.in.CreateAccountUseCase;
import com.bank.account_service.aplication.ports.in.RollbackAccountUseCase;
import com.bank.account_service.infraestructure.dtos.request.AccountRequestDTO;
import com.bank.account_service.infraestructure.dtos.response.AccountResponseDTO;
import com.bank.account_service.infraestructure.mappers.AccountMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
@AllArgsConstructor
@Slf4j
public class AccountController {

    private final CreateAccountUseCase createAccountUseCase;
    private final RollbackAccountUseCase rollbackAccountUseCase;
    private final AccountMapper accountMapper;

    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(@Valid @RequestBody AccountRequestDTO request) {
        log.info("AccountController.createAccount bankUid={} branchUid={}", request.bankUid(), request.branchUid());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountMapper.toDTO(createAccountUseCase.create(accountMapper.toDomain(request))));
    }

    @DeleteMapping("/{uid}/rollback")
    public ResponseEntity<Void> rollback(@PathVariable String uid) {
        log.info("AccountController.rollback uid={}", uid);
        rollbackAccountUseCase.rollback(uid);
        return ResponseEntity.noContent().build();
    }
}
