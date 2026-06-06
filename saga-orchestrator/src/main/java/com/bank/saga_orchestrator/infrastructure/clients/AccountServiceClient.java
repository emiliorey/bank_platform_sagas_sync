package com.bank.saga_orchestrator.infrastructure.clients;

import com.bank.saga_orchestrator.infrastructure.clients.dto.AccountRequestDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.AccountResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "accountServiceClient", url = "${ms.account.url:http://localhost:8081}")
public interface AccountServiceClient {

    @PostMapping("/accounts")
    AccountResponseDTO createAccount(@RequestBody AccountRequestDTO request);

    @DeleteMapping("/accounts/{uid}/rollback")
    void rollback(@PathVariable("uid") String uid);
}
