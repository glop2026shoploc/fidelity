package com.glop.fidelity.domain.service;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.port.in.LoyaltyAccountPortIn;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortOut;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LoyaltyAccountService implements LoyaltyAccountPortIn {
    private final LoyaltyAccountPortOut loyaltyAccountPortOut;

    public LoyaltyAccountService(LoyaltyAccountPortOut loyaltyAccountPortOut) {
        this.loyaltyAccountPortOut = loyaltyAccountPortOut;
    }

    @Override
    public Optional<LoyaltyAccountModel> getAccount(UUID clientId) {
        return loyaltyAccountPortOut.findByClientId(clientId);
    }
}
