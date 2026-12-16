package com.glop.fidelity.out.postgresdb.adapter;

import com.glop.fidelity.domain.exception.NoFidelityAccountException;
import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import com.glop.fidelity.out.postgresdb.mapper.LoyaltyAccountOutMapper;
import com.glop.fidelity.out.postgresdb.repository.LoyaltyAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    @Test
    void testFindByClientIdForUpdateMapsLockedEntityToModel() {
        UUID clientId = UUID.randomUUID();
        LoyaltyAccountEntity entity = new LoyaltyAccountEntity(clientId, UUID.randomUUID(), "QR-1");
        LoyaltyAccountModel model = new LoyaltyAccountModel();
        model.setClientId(clientId);
        when(loyaltyAccountRepository.findByClientIdForUpdate(clientId)).thenReturn(Optional.of(entity));
        when(loyaltyAccountOutMapper.toModel(entity)).thenReturn(model);

        assertThat(loyaltyAccountAdapterOut.findByClientIdForUpdate(clientId)).contains(model);
        verify(loyaltyAccountRepository, never()).findByClientId(any());
    }

    @Test
    void testFindByClientIdForUpdateReturnsEmptyWhenNoAccount() {
        UUID clientId = UUID.randomUUID();
        when(loyaltyAccountRepository.findByClientIdForUpdate(clientId)).thenReturn(Optional.empty());

        assertThat(loyaltyAccountAdapterOut.findByClientIdForUpdate(clientId)).isEmpty();
    }

    @Test
    void testUpdatePointsBalanceSavesNewBalance() {
        UUID accountId = UUID.randomUUID();
        LoyaltyAccountEntity entity = new LoyaltyAccountEntity(UUID.randomUUID(), UUID.randomUUID(), "QR-1");
        entity.setPointsBalance(150);
        when(loyaltyAccountRepository.findById(accountId)).thenReturn(Optional.of(entity));

        loyaltyAccountAdapterOut.updatePointsBalance(accountId, 90);

        assertThat(entity.getPointsBalance()).isEqualTo(90);
        verify(loyaltyAccountRepository).save(entity);
    }

    @Test
    void testUpdatePointsBalanceFailsWhenAccountMissing() {
        UUID accountId = UUID.randomUUID();
        when(loyaltyAccountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loyaltyAccountAdapterOut.updatePointsBalance(accountId, 90))
                .isInstanceOf(NoFidelityAccountException.class);
        verify(loyaltyAccountRepository, never()).save(any());
    }

    /** Test généré par IA **/
    @Test
    void testCreateSavesEmptyAccountWithQrCode() {
        UUID clientId = UUID.randomUUID();
        UUID cityId = UUID.randomUUID();
        LoyaltyAccountModel model = new LoyaltyAccountModel();
        when(loyaltyAccountRepository.saveAndFlush(any(LoyaltyAccountEntity.class))).thenAnswer(call -> call.getArgument(0));
        when(loyaltyAccountOutMapper.toModel(any(LoyaltyAccountEntity.class))).thenReturn(model);

        assertThat(loyaltyAccountAdapterOut.create(clientId, cityId)).isSameAs(model);

        ArgumentCaptor<LoyaltyAccountEntity> saved = ArgumentCaptor.forClass(LoyaltyAccountEntity.class);
        verify(loyaltyAccountRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getClientId()).isEqualTo(clientId);
        assertThat(saved.getValue().getCityId()).isEqualTo(cityId);
        assertThat(saved.getValue().getPointsBalance()).isZero();
        assertThat(saved.getValue().getQrCode()).isNotBlank();
    }
}
