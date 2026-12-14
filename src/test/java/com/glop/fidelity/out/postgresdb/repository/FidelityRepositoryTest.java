package com.glop.fidelity.out.postgresdb.repository;

import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import com.glop.fidelity.out.postgresdb.entity.PointsTransactionEntity;
import com.glop.fidelity.out.postgresdb.entity.RewardClientEntity;
import com.glop.fidelity.out.postgresdb.entity.RewardEntity;
import com.glop.fidelity.out.postgresdb.entity.TransactionTypeEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:fidelity-repositories;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "app.secret-key=test-signing-key-must-be-at-least-32-bytes-long"
})
@Transactional
class FidelityRepositoryTest {
    @Autowired LoyaltyAccountRepository accounts;
    @Autowired RewardRepository rewards;
    @Autowired TransactionTypeRepository transactionTypes;
    @Autowired PointsTransactionRepository transactions;
    @Autowired RewardClientRepository redemptions;

    @Test
    void testPersistsAccountRewardTransactionAndRedemption() {
        UUID cityId = UUID.randomUUID();
        LoyaltyAccountEntity account = accounts.save(new LoyaltyAccountEntity(UUID.randomUUID(), cityId, "QR-test"));
        RewardEntity reward = rewards.save(new RewardEntity(cityId, UUID.randomUUID(), "Cadeau", 100));
        TransactionTypeEntity redeem = transactionTypes.save(new TransactionTypeEntity("REDEEM"));

        transactions.save(new PointsTransactionEntity(account, redeem, -100, reward.getShopId()));
        redemptions.save(new RewardClientEntity(account, reward));

        assertThat(accounts.findByClientIdForUpdate(account.getClientId())).isPresent();
        assertThat(rewards.findByCityIdAndActiveTrue(cityId)).extracting(RewardEntity::getName).contains("Cadeau");
        assertThat(transactionTypes.findByName("REDEEM")).isPresent();
        assertThat(transactions.findByAccount_AccountIdOrderByDateTransactionDesc(account.getAccountId())).hasSize(1);
        assertThat(redemptions.findByAccount_AccountId(account.getAccountId())).hasSize(1);
    }

    @Test
    void testExistsByOrderIdAndTransactionTypeNameMatchesOrderAndType() {
        LoyaltyAccountEntity account = accounts.save(
                new LoyaltyAccountEntity(UUID.randomUUID(), UUID.randomUUID(), "QR-order"));
        TransactionTypeEntity redeem = transactionTypes.save(new TransactionTypeEntity("REDEEM"));
        transactionTypes.save(new TransactionTypeEntity("EARN"));
        UUID orderId = UUID.randomUUID();
        transactions.save(new PointsTransactionEntity(account, redeem, -60, UUID.randomUUID(), orderId));

        assertThat(transactions.existsByOrderIdAndTransactionType_Name(orderId, "REDEEM")).isTrue();
        assertThat(transactions.existsByOrderIdAndTransactionType_Name(orderId, "EARN")).isFalse();
        assertThat(transactions.existsByOrderIdAndTransactionType_Name(UUID.randomUUID(), "REDEEM")).isFalse();
    }
}
