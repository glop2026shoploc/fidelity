package com.glop.fidelity.in.restapi.mapper;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.in.restapi.payload.LoyaltyAccountPayload;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LoyaltyAccountInMapperTest {

    private final LoyaltyAccountInMapper mapper = Mappers.getMapper(LoyaltyAccountInMapper.class);

    @Test
    void testToPayloadExposesOnlyPointsBalance() {
        UUID clientId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        UUID cityId = UUID.randomUUID();
        LoyaltyAccountModel loyaltyAccountModel = new LoyaltyAccountModel();
        loyaltyAccountModel.setClientId(UUID.randomUUID());
        loyaltyAccountModel.setPointsBalance(150);
        loyaltyAccountModel.setCityId(cityId);
        loyaltyAccountModel.setVFP(true);
        loyaltyAccountModel.setId(accountId);
        loyaltyAccountModel.setClientId(clientId);
        LoyaltyAccountPayload payload = mapper.toPayload(loyaltyAccountModel);
        LoyaltyAccountPayload loyaltyAccountPayload = new LoyaltyAccountPayload();
        loyaltyAccountPayload.setCityId(cityId);
        loyaltyAccountPayload.setClientId(clientId);
        loyaltyAccountPayload.setPointsBalance(150);
        loyaltyAccountPayload.setLoyaltyAccountId(accountId);
        loyaltyAccountPayload.setVFP(true);
        assertThat(payload).isEqualTo(loyaltyAccountPayload);
    }

    @Test
    void testToPayloadReturnsNullForNullModel() {
        assertThat(mapper.toPayload(null)).isNull();
    }
}
