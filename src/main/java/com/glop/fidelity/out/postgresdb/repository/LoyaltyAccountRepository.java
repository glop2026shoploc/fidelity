package com.glop.fidelity.out.postgresdb.repository;

import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface LoyaltyAccountRepository extends JpaRepository<LoyaltyAccountEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from LoyaltyAccountEntity account where account.clientId = :clientId")
    Optional<LoyaltyAccountEntity> findByClientIdForUpdate(@Param("clientId") UUID clientId);

    Optional<LoyaltyAccountEntity> findByClientId(UUID clientId);
}
