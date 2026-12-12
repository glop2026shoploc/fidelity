package com.glop.fidelity.out.postgresdb.adapter;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortOut;
import com.glop.fidelity.out.postgresdb.mapper.LoyaltyAccountOutMapper;
import com.glop.fidelity.out.postgresdb.repository.LoyaltyAccountRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class LoyaltyAccountAdapterOut implements LoyaltyAccountPortOut {
    private final LoyaltyAccountRepository loyaltyAccountRepository;
    private final LoyaltyAccountOutMapper loyaltyAccountOutMapper;

    public LoyaltyAccountAdapterOut(LoyaltyAccountRepository loyaltyAccountRepository,
                                    LoyaltyAccountOutMapper loyaltyAccountOutMapper) {
        this.loyaltyAccountRepository = loyaltyAccountRepository;
        this.loyaltyAccountOutMapper = loyaltyAccountOutMapper;
    }

    @Override
    public Optional<LoyaltyAccountModel> findByClientId(UUID clientId) {
        return loyaltyAccountRepository.findByClientId(clientId).map(loyaltyAccountOutMapper::toModel);
    }
}
