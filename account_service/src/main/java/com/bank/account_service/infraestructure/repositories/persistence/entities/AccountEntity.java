package com.bank.account_service.infraestructure.repositories.persistence.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "account",
        indexes = {
                @Index(name = "ix_account_uid", columnList = "uid", unique = true),
                @Index(name = "ix_account_number", columnList = "accountNumber", unique = true)
        }
)
public class AccountEntity extends BaseEntity {

    @Column(nullable = false)
    private String bankUid;

    @Column(nullable = false)
    private String branchUid;

    @Column(nullable = false, unique = true)
    private String accountNumber;

    @Column(nullable = false)
    private String status;
}
