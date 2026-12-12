package com.glop.fidelity.domain.service;

import com.glop.fidelity.domain.exception.NoFidelityAccountException;
import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.port.in.LoyaltyAccountPortIn;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortOut;
import com.glop.fidelity.domain.port.in.LoyaltyAccountPortOut;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortIn;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class LoyaltyAccountService implements LoyaltyAccountPortIn {
    private final LoyaltyAccountPortOut loyaltyAccountPortOut;
    @Override
    public Optional<LoyaltyAccountModel> getAccount(UUID clientId) {
        return loyaltyAccountPortOut.findByClientId(clientId);
    }
    @Override
    public LoyaltyAccountModel findCurrentLoyaltyAccount(UUID clientId) {

        return loyaltyAccountPortOut.getLoyaltyAccountByClientId(clientId).orElseThrow(NoFidelityAccountException::new);
    }
}
