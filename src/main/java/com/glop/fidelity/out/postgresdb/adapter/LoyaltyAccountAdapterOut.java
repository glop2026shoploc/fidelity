package com.glop.fidelity.out.postgresdb.adapter;

import com.glop.fidelity.domain.exception.NoFidelityAccountException;
import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortOut;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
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

    @Override
    public Optional<LoyaltyAccountModel> findByClientIdForUpdate(UUID clientId) {
        return loyaltyAccountRepository.findByClientIdForUpdate(clientId).map(loyaltyAccountOutMapper::toModel);
    }

    @Override
    public void updatePointsBalance(UUID accountId, int pointsBalance) {
        LoyaltyAccountEntity account = loyaltyAccountRepository.findById(accountId)
                .orElseThrow(NoFidelityAccountException::new);
        account.setPointsBalance(pointsBalance);
        loyaltyAccountRepository.save(account);
    }

    @Override
    public LoyaltyAccountModel create(UUID clientId, UUID cityId) {
        String qrCode = UUID.randomUUID().toString();
        LoyaltyAccountEntity account = loyaltyAccountRepository.saveAndFlush(new LoyaltyAccountEntity(clientId, cityId, qrCode));
        return loyaltyAccountOutMapper.toModel(account);
    }
}
