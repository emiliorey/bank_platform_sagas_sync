package com.bank.saga_orchestrator.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "saga_state",
        indexes = @Index(name = "ix_saga_id", columnList = "sagaId", unique = true))
public class SagaStateEntity extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String sagaId;

    @Column(nullable = false)
    private String status;

    @Column
    private String bankUid;

    @Column
    private String branchUid;

    @Column
    private String accountUid;

    @Column
    private String clientUid;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;
}
