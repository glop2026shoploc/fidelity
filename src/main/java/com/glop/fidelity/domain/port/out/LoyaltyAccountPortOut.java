package com.glop.fidelity.domain.port.out;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;

import java.util.Optional;
import java.util.UUID;

public interface LoyaltyAccountPortOut {
    Optional<LoyaltyAccountModel> findByClientId(UUID clientId);

    /** Lit le compte en le verrouillant jusqu'à la fin de la transaction (deux paiements simultanés). */
    Optional<LoyaltyAccountModel> findByClientIdForUpdate(UUID clientId);

    void updatePointsBalance(UUID accountId, int pointsBalance);

    LoyaltyAccountModel create(UUID clientId, UUID cityId);
}
