package com.bank.saga_orchestrator.infrastructure.mappers;

import com.bank.saga_orchestrator.domain.entities.SagaState;
import com.bank.saga_orchestrator.infrastructure.dtos.response.RegisterClientSagaResponseDTO;
import com.bank.saga_orchestrator.infrastructure.persistence.entities.SagaStateEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-06T09:28:54-0300",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class SagaStateMapperImpl implements SagaStateMapper {

    @Override
    public SagaState toDomain(SagaStateEntity entity) {
        if ( entity == null ) {
            return null;
        }

        String sagaId = null;
        String status = null;
        String bankUid = null;
        String branchUid = null;
        String accountUid = null;
        String clientUid = null;
        String errorMessage = null;

        sagaId = entity.getSagaId();
        status = entity.getStatus();
        bankUid = entity.getBankUid();
        branchUid = entity.getBranchUid();
        accountUid = entity.getAccountUid();
        clientUid = entity.getClientUid();
        errorMessage = entity.getErrorMessage();

        SagaState sagaState = new SagaState( sagaId, status, bankUid, branchUid, accountUid, clientUid, errorMessage );

        return sagaState;
    }

    @Override
    public SagaStateEntity toEntity(SagaState sagaState) {
        if ( sagaState == null ) {
            return null;
        }

        SagaStateEntity sagaStateEntity = new SagaStateEntity();

        sagaStateEntity.setAccountUid( sagaState.accountUid() );
        sagaStateEntity.setBankUid( sagaState.bankUid() );
        sagaStateEntity.setBranchUid( sagaState.branchUid() );
        sagaStateEntity.setClientUid( sagaState.clientUid() );
        sagaStateEntity.setErrorMessage( sagaState.errorMessage() );
        sagaStateEntity.setSagaId( sagaState.sagaId() );
        sagaStateEntity.setStatus( sagaState.status() );

        return sagaStateEntity;
    }

    @Override
    public RegisterClientSagaResponseDTO toDTO(SagaState sagaState) {
        if ( sagaState == null ) {
            return null;
        }

        String sagaId = null;
        String status = null;
        String bankUid = null;
        String branchUid = null;
        String accountUid = null;
        String clientUid = null;
        String errorMessage = null;

        sagaId = sagaState.sagaId();
        status = sagaState.status();
        bankUid = sagaState.bankUid();
        branchUid = sagaState.branchUid();
        accountUid = sagaState.accountUid();
        clientUid = sagaState.clientUid();
        errorMessage = sagaState.errorMessage();

        RegisterClientSagaResponseDTO registerClientSagaResponseDTO = new RegisterClientSagaResponseDTO( sagaId, status, bankUid, branchUid, accountUid, clientUid, errorMessage );

        return registerClientSagaResponseDTO;
    }
}
