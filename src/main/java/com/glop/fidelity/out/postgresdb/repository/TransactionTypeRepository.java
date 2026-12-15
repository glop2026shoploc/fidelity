package com.glop.fidelity.out.postgresdb.repository;

import com.glop.fidelity.out.postgresdb.entity.TransactionTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TransactionTypeRepository extends JpaRepository<TransactionTypeEntity, UUID> {
    Optional<TransactionTypeEntity> findByName(String name);
}
