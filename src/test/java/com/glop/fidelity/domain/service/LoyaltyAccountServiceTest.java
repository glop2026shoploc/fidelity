package com.glop.fidelity.domain.service;

import com.glop.fidelity.domain.exception.NoFidelityAccountException;
import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortOut;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoyaltyAccountServiceTest {

    @Mock
    LoyaltyAccountPortOut loyaltyAccountPortOut;

    @InjectMocks
    LoyaltyAccountService loyaltyAccountService;

    @Test
    void testGetAccountReturnsAccountFromPortOut() {
        UUID clientId = UUID.randomUUID();
        LoyaltyAccountModel account = new LoyaltyAccountModel();
        account.setClientId(clientId);
        account.setPointsBalance(150);
        when(loyaltyAccountPortOut.findByClientId(clientId)).thenReturn(Optional.of(account));

        Optional<LoyaltyAccountModel> result = Optional.of(loyaltyAccountService.getAccount(clientId));

        assertThat(result).contains(account);
        verify(loyaltyAccountPortOut).findByClientId(clientId);
    }

    @Test
    void testGetAccountReturnsEmptyWhenClientHasNoAccount() {
        UUID clientId = UUID.randomUUID();
        when(loyaltyAccountPortOut.findByClientId(clientId)).thenReturn(Optional.empty());

        assertThrows(NoFidelityAccountException.class,()->loyaltyAccountService.getAccount(clientId));
    }
}
