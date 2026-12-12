package com.glop.fidelity.domain.port.out;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public interface LoyaltyAccountPortIn {
    LoyaltyAccountModel findCurrentLoyaltyAccount(UUID clientId);
}
