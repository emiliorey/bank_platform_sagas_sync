package com.bank.saga_orchestrator.infrastructure.controllers;

import com.bank.saga_orchestrator.application.ports.out.SagaStateRepositoryPort;
import com.bank.saga_orchestrator.application.service.RegisterClientSagaOrchestrator;
import com.bank.saga_orchestrator.infrastructure.dtos.request.RegisterClientSagaRequestDTO;
import com.bank.saga_orchestrator.infrastructure.dtos.response.RegisterClientSagaResponseDTO;
import com.bank.saga_orchestrator.infrastructure.mappers.SagaStateMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/saga")
@AllArgsConstructor
@Slf4j
public class SagaController {

    private final RegisterClientSagaOrchestrator sagaOrchestrator;
    private final SagaStateRepositoryPort sagaStateRepositoryPort;
    private final SagaStateMapper sagaStateMapper;

    @PostMapping("/register-client")
    public ResponseEntity<RegisterClientSagaResponseDTO> registerClient(
            @Valid @RequestBody RegisterClientSagaRequestDTO request) {
        log.info("SagaController.registerClient bankUid={}", request.bankUid());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sagaStateMapper.toDTO(sagaOrchestrator.execute(request)));
    }

    @GetMapping("/{sagaId}")
    public ResponseEntity<RegisterClientSagaResponseDTO> getSagaState(@PathVariable String sagaId) {
        log.info("SagaController.getSagaState sagaId={}", sagaId);
        return sagaStateRepositoryPort.findBySagaId(sagaId)
                .map(state -> ResponseEntity.ok(sagaStateMapper.toDTO(state)))
                .orElse(ResponseEntity.notFound().build());
    }
}
