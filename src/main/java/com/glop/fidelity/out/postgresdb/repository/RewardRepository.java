package com.glop.fidelity.out.postgresdb.repository;

import com.glop.fidelity.out.postgresdb.entity.RewardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RewardRepository extends JpaRepository<RewardEntity, UUID> {
    List<RewardEntity> findByCityIdAndActiveTrue(UUID cityId);
}
