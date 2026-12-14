package com.glop.fidelity.out.postgresdb.adapter;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import com.glop.fidelity.out.postgresdb.mapper.LoyaltyAccountOutMapper;
import com.glop.fidelity.out.postgresdb.repository.LoyaltyAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoyaltyAccountAdapterOutTest {

    @Mock
    LoyaltyAccountRepository loyaltyAccountRepository;

    @Mock
    LoyaltyAccountOutMapper loyaltyAccountOutMapper;

    @InjectMocks
    LoyaltyAccountAdapterOut loyaltyAccountAdapterOut;

    @Test
    void testFindByClientIdMapsEntityToModel() {
        UUID clientId = UUID.randomUUID();
        LoyaltyAccountEntity entity = new LoyaltyAccountEntity(clientId, UUID.randomUUID(), "QR-1");
        LoyaltyAccountModel model = new LoyaltyAccountModel();
        model.setClientId(clientId);
        model.setPointsBalance(150);
        when(loyaltyAccountRepository.findByClientId(clientId)).thenReturn(Optional.of(entity));
        when(loyaltyAccountOutMapper.toModel(entity)).thenReturn(model);

        assertThat(loyaltyAccountAdapterOut.findByClientId(clientId)).contains(model);
    }

    @Test
    void testFindByClientIdReturnsEmptyWithoutMappingWhenNoAccount() {
        UUID clientId = UUID.randomUUID();
        when(loyaltyAccountRepository.findByClientId(clientId)).thenReturn(Optional.empty());

        assertThat(loyaltyAccountAdapterOut.findByClientId(clientId)).isEmpty();
        verify(loyaltyAccountOutMapper, never()).toModel(any());
    }
}
