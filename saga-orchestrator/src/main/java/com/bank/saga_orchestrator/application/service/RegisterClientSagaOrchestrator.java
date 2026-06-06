package com.bank.saga_orchestrator.application.service;

import com.bank.saga_orchestrator.application.ports.out.SagaStateRepositoryPort;
import com.bank.saga_orchestrator.domain.entities.SagaState;
import com.bank.saga_orchestrator.infrastructure.clients.AccountServiceClient;
import com.bank.saga_orchestrator.infrastructure.clients.BankApiClient;
import com.bank.saga_orchestrator.infrastructure.clients.dto.BankBranchRequestDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.BankBranchResponseDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.AccountResponseDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.AccountRequestDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.ClientRequestDTO;
import com.bank.saga_orchestrator.infrastructure.clients.dto.ClientResponseDTO;
import com.bank.saga_orchestrator.infrastructure.dtos.request.RegisterClientSagaRequestDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class RegisterClientSagaOrchestrator {

    private final BankApiClient bankApiClient;
    private final AccountServiceClient accountServiceClient;
    private final SagaStateRepositoryPort sagaStateRepositoryPort;

    public SagaState execute(RegisterClientSagaRequestDTO request) {
        String sagaId = UUID.randomUUID().toString();
        log.info("Saga [{}] STARTED for bankUid={}", sagaId, request.bankUid());

        sagaStateRepositoryPort.save(
                new SagaState(sagaId, "STARTED", request.bankUid(), null, null, null, null));

        // ===== STEP 1: Validate Bank =====
        try {
            var response = bankApiClient.findBank(request.bankUid());
            if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RuntimeException("Bank not found: " + request.bankUid());
            }
            sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "STEP_1_BANK_VALIDATED", request.bankUid(), null, null, null, null));
            log.info("Saga [{}] Step 1 OK — bank validated", sagaId);
        } catch (Exception e) {
            log.error("Saga [{}] Step 1 FAILED: {}", sagaId, e.getMessage());
            return sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "FAILED", request.bankUid(), null, null, null, "STEP_1: " + e.getMessage()));
        }

        // ===== STEP 2: Create BankBranch =====
        BankBranchResponseDTO branch;
        try {
            branch = bankApiClient.createBranch(
                    new BankBranchRequestDTO(request.bankUid(), request.branchName(), request.branchAddress()));
            sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "STEP_2_BRANCH_CREATED", request.bankUid(), branch.uid(), null, null, null));
            log.info("Saga [{}] Step 2 OK — branch created uid={}", sagaId, branch.uid());
        } catch (Exception e) {
            log.error("Saga [{}] Step 2 FAILED: {}", sagaId, e.getMessage());
            return sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "FAILED", request.bankUid(), null, null, null, "STEP_2: " + e.getMessage()));
        }

        // ===== STEP 3: Create Account =====
        AccountResponseDTO account;
        try {
            account = accountServiceClient.createAccount(
                    new AccountRequestDTO(request.bankUid(), branch.uid()));
            sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "STEP_3_ACCOUNT_CREATED", request.bankUid(), branch.uid(), account.uid(), null, null));
            log.info("Saga [{}] Step 3 OK — account created uid={}", sagaId, account.uid());
        } catch (Exception e) {
            log.error("Saga [{}] Step 3 FAILED — compensating branch {}", sagaId, branch.uid());
            sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "COMPENSATING", request.bankUid(), branch.uid(), null, null, "STEP_3: " + e.getMessage()));
            compensateBranch(sagaId, branch.uid());
            return sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "COMPENSATED", request.bankUid(), null, null, null, "STEP_3: " + e.getMessage()));
        }

        // ===== STEP 4: Create Client =====
        try {
            ClientResponseDTO client = bankApiClient.createClient(
                    new ClientRequestDTO(branch.uid(), request.clientName(), request.clientAddress(), request.clientDu()));
            SagaState completed = sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "COMPLETED", request.bankUid(), branch.uid(), account.uid(), client.uid(), null));
            log.info("Saga [{}] COMPLETED — client uid={}", sagaId, client.uid());
            return completed;
        } catch (Exception e) {
            log.error("Saga [{}] Step 4 FAILED — compensating account {} and branch {}", sagaId, account.uid(), branch.uid());
            sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "COMPENSATING", request.bankUid(), branch.uid(), account.uid(), null, "STEP_4: " + e.getMessage()));
            compensateAccount(sagaId, account.uid());
            compensateBranch(sagaId, branch.uid());
            return sagaStateRepositoryPort.update(
                    new SagaState(sagaId, "COMPENSATED", request.bankUid(), null, null, null, "STEP_4: " + e.getMessage()));
        }
    }

    private void compensateBranch(String sagaId, String branchUid) {
        try {
            bankApiClient.deleteBranch(branchUid);
            log.info("Saga [{}] Compensation OK — branch {} deleted", sagaId, branchUid);
        } catch (Exception ex) {
            log.error("Saga [{}] Compensation FAILED for branch {}: {}", sagaId, branchUid, ex.getMessage());
        }
    }

    private void compensateAccount(String sagaId, String accountUid) {
        try {
            accountServiceClient.rollback(accountUid);
            log.info("Saga [{}] Compensation OK — account {} rolled back", sagaId, accountUid);
        } catch (Exception ex) {
            log.error("Saga [{}] Compensation FAILED for account {}: {}", sagaId, accountUid, ex.getMessage());
        }
    }
}
