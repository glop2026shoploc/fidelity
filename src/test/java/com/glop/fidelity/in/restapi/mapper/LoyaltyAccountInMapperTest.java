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
        LoyaltyAccountPayload payload = mapper.toPayload(new LoyaltyAccountModel(UUID.randomUUID(), 150));

        assertThat(payload).isEqualTo(new LoyaltyAccountPayload(150));
    }

    @Test
    void testToPayloadReturnsNullForNullModel() {
        assertThat(mapper.toPayload(null)).isNull();
    }
}
