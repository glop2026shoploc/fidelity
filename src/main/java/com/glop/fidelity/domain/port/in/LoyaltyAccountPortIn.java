package com.glop.fidelity.domain.port.in;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;

import java.util.Optional;
import java.util.UUID;

public interface LoyaltyAccountPortIn {
    LoyaltyAccountModel getAccount(UUID clientId);
}
