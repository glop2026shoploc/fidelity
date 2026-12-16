package com.glop.fidelity.domain.service.points;

import com.glop.fidelity.domain.exception.points.InvalidPointsOperationException;
import com.glop.fidelity.domain.exception.NoFidelityAccountException;
import com.glop.fidelity.domain.exception.points.NotEnoughPointsException;
import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.model.points.PointsOperationType;
import com.glop.fidelity.domain.model.points.PointsTransactionModel;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortOut;
import com.glop.fidelity.domain.port.out.points.PointsTransactionPortOut;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PointsServiceTest {

    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID SHOP_ID = UUID.randomUUID();
    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final UUID CITY_ID = UUID.randomUUID();

    @Mock
    LoyaltyAccountPortOut loyaltyAccountPortOut;

    @Mock
    PointsTransactionPortOut pointsTransactionPortOut;

    @InjectMocks
    PointsService pointsService;

    @Test
    void testGetPointsBalanceReturnsAccountBalance() {
        when(loyaltyAccountPortOut.findByClientId(CLIENT_ID)).thenReturn(Optional.of(account(150)));

        assertThat(pointsService.getPointsBalance(CLIENT_ID)).isEqualTo(150);
    }

    @Test
    void testGetPointsBalanceFailsWithoutAccount() {
        when(loyaltyAccountPortOut.findByClientId(CLIENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pointsService.getPointsBalance(CLIENT_ID))
                .isInstanceOf(NoFidelityAccountException.class);
    }

    @Test
    void testSpendPointsDebitsBalanceAndRecordsRedeem() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.of(account(150)));

        pointsService.spendPoints(CLIENT_ID, SHOP_ID, ORDER_ID, 60);

        verify(loyaltyAccountPortOut).updatePointsBalance(ACCOUNT_ID, 90);
        verify(pointsTransactionPortOut).save(
                new PointsTransactionModel(ACCOUNT_ID, PointsOperationType.REDEEM, -60, SHOP_ID, ORDER_ID));
    }

    @Test
    void testSpendPointsAcceptsExactBalance() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.of(account(60)));

        pointsService.spendPoints(CLIENT_ID, SHOP_ID, ORDER_ID, 60);

        verify(loyaltyAccountPortOut).updatePointsBalance(ACCOUNT_ID, 0);
    }

    @Test
    void testSpendPointsRefusesWhenBalanceTooLow() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.of(account(50)));

        assertThatThrownBy(() -> pointsService.spendPoints(CLIENT_ID, SHOP_ID, ORDER_ID, 60))
                .isInstanceOf(NotEnoughPointsException.class)
                .hasMessage("Solde insuffisant : vous avez 50 pts sur les 60 pts nécessaires.");
        verify(loyaltyAccountPortOut, never()).updatePointsBalance(any(), anyInt());
        verify(pointsTransactionPortOut, never()).save(any());
    }

    @Test
    void testSpendPointsIgnoresOrderAlreadyDebited() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.of(account(150)));
        when(pointsTransactionPortOut.existsForOrder(ORDER_ID, PointsOperationType.REDEEM)).thenReturn(true);

        pointsService.spendPoints(CLIENT_ID, SHOP_ID, ORDER_ID, 60);

        verify(loyaltyAccountPortOut, never()).updatePointsBalance(any(), anyInt());
        verify(pointsTransactionPortOut, never()).save(any());
    }

    @Test
    void testSpendPointsFailsWithoutAccount() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pointsService.spendPoints(CLIENT_ID, SHOP_ID, ORDER_ID, 60))
                .isInstanceOf(NoFidelityAccountException.class);
    }

    @Test
    void testSpendPointsRejectsNonPositivePoints() {
        assertThatThrownBy(() -> pointsService.spendPoints(CLIENT_ID, SHOP_ID, ORDER_ID, 0))
                .isInstanceOf(InvalidPointsOperationException.class);
        verifyNoInteractions(loyaltyAccountPortOut, pointsTransactionPortOut);
    }

    @Test
    void testSpendPointsRejectsMissingOrder() {
        assertThatThrownBy(() -> pointsService.spendPoints(CLIENT_ID, SHOP_ID, null, 60))
                .isInstanceOf(InvalidPointsOperationException.class);
        verifyNoInteractions(loyaltyAccountPortOut, pointsTransactionPortOut);
    }

    @Test
    void testSpendPointsRejectsMissingShop() {
        assertThatThrownBy(() -> pointsService.spendPoints(CLIENT_ID, null, ORDER_ID, 60))
                .isInstanceOf(InvalidPointsOperationException.class);
        verifyNoInteractions(loyaltyAccountPortOut, pointsTransactionPortOut);
    }

    @Test
    void testEarnPointsCreditsBalanceAndRecordsEarn() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.of(account(150)));

        pointsService.earnPoints(CLIENT_ID, CITY_ID, SHOP_ID, ORDER_ID, 12);

        verify(loyaltyAccountPortOut).updatePointsBalance(ACCOUNT_ID, 162);
        verify(pointsTransactionPortOut).save(
                new PointsTransactionModel(ACCOUNT_ID, PointsOperationType.EARN, 12, SHOP_ID, ORDER_ID));
    }

    @Test
    void testEarnPointsIgnoresOrderAlreadyCredited() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.of(account(150)));
        when(pointsTransactionPortOut.existsForOrder(ORDER_ID, PointsOperationType.EARN)).thenReturn(true);

        pointsService.earnPoints(CLIENT_ID, CITY_ID, SHOP_ID, ORDER_ID, 12);

        verify(loyaltyAccountPortOut, never()).updatePointsBalance(any(), anyInt());
        verify(pointsTransactionPortOut, never()).save(any());
    }

    @Test
    void testEarnPointsRejectsNegativePoints() {
        assertThatThrownBy(() -> pointsService.earnPoints(CLIENT_ID, CITY_ID, SHOP_ID, ORDER_ID, -5))
                .isInstanceOf(InvalidPointsOperationException.class);
        verifyNoInteractions(loyaltyAccountPortOut, pointsTransactionPortOut);
    }

    private static LoyaltyAccountModel account(int pointsBalance) {
        return new LoyaltyAccountModel(ACCOUNT_ID, CLIENT_ID, UUID.randomUUID(), pointsBalance, false);
    }

    @Test
    void testEarnPointsOpensAccountOnFirstEarn() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.empty());
        when(loyaltyAccountPortOut.create(CLIENT_ID, CITY_ID)).thenReturn(account(0));

        pointsService.earnPoints(CLIENT_ID, CITY_ID, SHOP_ID, ORDER_ID, 12);

        verify(loyaltyAccountPortOut).create(CLIENT_ID, CITY_ID);
        verify(loyaltyAccountPortOut).updatePointsBalance(ACCOUNT_ID, 12);
        verify(pointsTransactionPortOut).save(
                new PointsTransactionModel(ACCOUNT_ID, PointsOperationType.EARN, 12, SHOP_ID, ORDER_ID));
    }

    @Test
    void testEarnPointsWithoutAccountNorCityFails() {
        when(loyaltyAccountPortOut.findByClientIdForUpdate(CLIENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pointsService.earnPoints(CLIENT_ID, null, SHOP_ID, ORDER_ID, 12))
                .isInstanceOf(NoFidelityAccountException.class);
        verify(loyaltyAccountPortOut, never()).create(any(), any());
        verify(pointsTransactionPortOut, never()).save(any());
    }
}
