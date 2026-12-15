package com.glop.fidelity.out.postgresdb.repository;

import com.glop.fidelity.out.postgresdb.entity.RewardClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RewardClientRepository extends JpaRepository<RewardClientEntity, UUID> {
    List<RewardClientEntity> findByAccount_AccountId(UUID accountId);
}
