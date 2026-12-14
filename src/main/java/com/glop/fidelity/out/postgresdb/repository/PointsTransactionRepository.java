package com.glop.fidelity.out.postgresdb.repository;

import com.glop.fidelity.out.postgresdb.entity.PointsTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PointsTransactionRepository extends JpaRepository<PointsTransactionEntity, UUID> {
    List<PointsTransactionEntity> findByAccount_AccountIdOrderByDateTransactionDesc(UUID accountId);

    boolean existsByOrderIdAndTransactionType_Name(UUID orderId, String transactionTypeName);
}
