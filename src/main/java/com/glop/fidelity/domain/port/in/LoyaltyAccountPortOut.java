package com.glop.fidelity.domain.port.in;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
@Component
public interface LoyaltyAccountPortOut {
    Optional<LoyaltyAccountModel> getLoyaltyAccountByClientId(UUID clientId);
}
