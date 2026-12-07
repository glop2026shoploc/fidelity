package com.glop.fidelity.out.postgresdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "transaction_type")
public class TransactionTypeEntity {
    @Id @GeneratedValue
    @Column(name = "transaction_type_id")
    private UUID transactionTypeId;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    protected TransactionTypeEntity() { }

    public TransactionTypeEntity(String name) {
        this.name = name;
    }

    public UUID getTransactionTypeId() { return transactionTypeId; }
    public String getName() { return name; }
}
