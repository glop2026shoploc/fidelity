package com.glop.fidelity.out.postgresdb.mapper;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LoyaltyAccountOutMapperTest {

    private final LoyaltyAccountOutMapper mapper = Mappers.getMapper(LoyaltyAccountOutMapper.class);

    @Test
    void testToModelCopiesClientIdAndPointsBalance() {
        UUID clientId = UUID.randomUUID();
        LoyaltyAccountEntity entity = new LoyaltyAccountEntity(clientId, UUID.randomUUID(), "QR-1");
        entity.setPointsBalance(150);

        LoyaltyAccountModel model = mapper.toModel(entity);

        assertThat(model.getClientId()).isEqualTo(clientId);
        assertThat(model.getPointsBalance()).isEqualTo(150);
    }

    @Test
    void testToModelKeepsDefaultBalanceOfZero() {
        LoyaltyAccountEntity entity = new LoyaltyAccountEntity(UUID.randomUUID(), UUID.randomUUID(), "QR-2");

        assertThat(mapper.toModel(entity).getPointsBalance()).isZero();
    }

    @Test
    void testToModelReturnsNullForNullEntity() {
        assertThat(mapper.toModel(null)).isNull();
    }
}
