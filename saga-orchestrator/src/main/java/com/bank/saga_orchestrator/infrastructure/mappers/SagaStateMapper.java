package com.bank.saga_orchestrator.infrastructure.mappers;

import com.bank.saga_orchestrator.domain.entities.SagaState;
import com.bank.saga_orchestrator.infrastructure.dtos.response.RegisterClientSagaResponseDTO;
import com.bank.saga_orchestrator.infrastructure.persistence.entities.SagaStateEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SagaStateMapper {

    SagaState toDomain(SagaStateEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uid", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    SagaStateEntity toEntity(SagaState sagaState);

    RegisterClientSagaResponseDTO toDTO(SagaState sagaState);
}
