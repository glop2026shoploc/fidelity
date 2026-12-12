package com.glop.fidelity.out.postgresdb.adapter;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.port.in.LoyaltyAccountPortOut;
import com.glop.fidelity.out.postgresdb.mapper.LoyaltyAccountMapperOut;
import com.glop.fidelity.out.postgresdb.repository.LoyaltyAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
@Component
@RequiredArgsConstructor
public class LoyaltyAccountAdapter implements LoyaltyAccountPortOut {
    private final LoyaltyAccountMapperOut loyaltyAccountMapperOut;
    private final LoyaltyAccountRepository loyaltyAccountRepository;
    @Override
    public Optional<LoyaltyAccountModel> getLoyaltyAccountByClientId(UUID clientId) {
        return loyaltyAccountRepository.findByClientId(clientId).map(loyaltyAccountMapperOut::toLoyaltyAccountModel);
    }
}
