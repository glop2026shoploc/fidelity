package com.glop.fidelity.domain.service;

import com.glop.fidelity.domain.exception.NoFidelityAccountException;
import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.port.in.LoyaltyAccountPortOut;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortIn;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoyaltyAccountService implements LoyaltyAccountPortIn {
    private final LoyaltyAccountPortOut loyaltyAccountPortOut;
    @Override
    public LoyaltyAccountModel findCurrentLoyaltyAccount(UUID clientId) {

        return loyaltyAccountPortOut.getLoyaltyAccountByClientId(clientId).orElseThrow(NoFidelityAccountException::new);
    }
}
