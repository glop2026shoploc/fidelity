package com.glop.fidelity.out.postgresdb.adapter.points;

import com.glop.fidelity.domain.model.points.PointsOperationType;
import com.glop.fidelity.domain.model.points.PointsTransactionModel;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import com.glop.fidelity.out.postgresdb.entity.PointsTransactionEntity;
import com.glop.fidelity.out.postgresdb.entity.TransactionTypeEntity;
import com.glop.fidelity.out.postgresdb.repository.LoyaltyAccountRepository;
import com.glop.fidelity.out.postgresdb.repository.PointsTransactionRepository;
import com.glop.fidelity.out.postgresdb.repository.TransactionTypeRepository;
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
class PointsTransactionAdapterOutTest {

    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    private static final UUID SHOP_ID = UUID.randomUUID();
    private static final UUID ORDER_ID = UUID.randomUUID();

    @Mock
    PointsTransactionRepository pointsTransactionRepository;

    @Mock
    TransactionTypeRepository transactionTypeRepository;

    @Mock
    LoyaltyAccountRepository loyaltyAccountRepository;

    @InjectMocks
    PointsTransactionAdapterOut pointsTransactionAdapterOut;

    @Test
    void testExistsForOrderQueriesByOrderAndTypeName() {
        when(pointsTransactionRepository.existsByOrderIdAndTransactionType_Name(ORDER_ID, "REDEEM")).thenReturn(true);

        assertThat(pointsTransactionAdapterOut.existsForOrder(ORDER_ID, PointsOperationType.REDEEM)).isTrue();
    }

    @Test
    void testExistsForOrderReturnsFalseWhenNoMovement() {
        when(pointsTransactionRepository.existsByOrderIdAndTransactionType_Name(ORDER_ID, "EARN")).thenReturn(false);

        assertThat(pointsTransactionAdapterOut.existsForOrder(ORDER_ID, PointsOperationType.EARN)).isFalse();
    }

    @Test
    void testSaveBuildsEntityWithAccountTypePointsShopAndOrder() {
        LoyaltyAccountEntity account = new LoyaltyAccountEntity(UUID.randomUUID(), UUID.randomUUID(), "QR-1");
        TransactionTypeEntity redeem = new TransactionTypeEntity("REDEEM");
        when(transactionTypeRepository.findByName("REDEEM")).thenReturn(Optional.of(redeem));
        when(loyaltyAccountRepository.getReferenceById(ACCOUNT_ID)).thenReturn(account);

        pointsTransactionAdapterOut.save(
                new PointsTransactionModel(ACCOUNT_ID, PointsOperationType.REDEEM, -60, SHOP_ID, ORDER_ID));

        ArgumentCaptor<PointsTransactionEntity> saved = ArgumentCaptor.forClass(PointsTransactionEntity.class);
        verify(pointsTransactionRepository).save(saved.capture());
        assertThat(saved.getValue().getAccount()).isSameAs(account);
        assertThat(saved.getValue().getTransactionType()).isSameAs(redeem);
        assertThat(saved.getValue().getPoints()).isEqualTo(-60);
        assertThat(saved.getValue().getShopId()).isEqualTo(SHOP_ID);
        assertThat(saved.getValue().getOrderId()).isEqualTo(ORDER_ID);
        assertThat(saved.getValue().getDateTransaction()).isNotNull();
    }

    @Test
    void testSaveFailsWhenTransactionTypeIsMissing() {
        when(transactionTypeRepository.findByName("EARN")).thenReturn(Optional.empty());
        PointsTransactionModel earn = new PointsTransactionModel(ACCOUNT_ID, PointsOperationType.EARN, 12, SHOP_ID,
                ORDER_ID);

        assertThatThrownBy(() -> pointsTransactionAdapterOut.save(earn))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("EARN");
        verify(pointsTransactionRepository, never()).save(any());
    }
}
