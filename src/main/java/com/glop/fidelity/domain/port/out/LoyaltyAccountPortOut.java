package com.glop.fidelity.domain.port.out;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;

import java.util.Optional;
import java.util.UUID;

public interface LoyaltyAccountPortOut {
    Optional<LoyaltyAccountModel> findByClientId(UUID clientId);
}
