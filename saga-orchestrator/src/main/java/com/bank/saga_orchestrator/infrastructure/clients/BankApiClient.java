package com.bank.saga_orchestrator.infrastructure.clients;

import com.bank.saga_orchestrator.infrastructure.clients.dto.BankBranchRequestDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.BankBranchResponseDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.ClientRequestDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.ClientResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "bankApiClient", url = "${ms.bank.url:http://localhost:8080}")
public interface BankApiClient {

    @GetMapping("/bank/{uid}")
    ResponseEntity<Map<String, Object>> findBank(@PathVariable("uid") String uid);

    @PostMapping("/branches")
    BankBranchResponseDTO createBranch(@RequestBody BankBranchRequestDTO request);

    @DeleteMapping("/branches/{uid}")
    void deleteBranch(@PathVariable("uid") String uid);

    @PostMapping("/clients")
    ClientResponseDTO createClient(@RequestBody ClientRequestDTO request);
}
