package com.glop.fidelity.in.restapi.mapper;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.in.restapi.payload.LoyaltyAccountPayload;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LoyaltyAccountInMapper {

    @Mapping(source = "pointsBalance", target = "pointsBalance")
    @Mapping(target = "loyaltyAccountId", source = "id")
    @Mapping(target = "clientId",  source = "clientId")
    @Mapping(target = "cityId",  source = "cityId")
    @Mapping(target = "VFP", source = "VFP")
    LoyaltyAccountPayload toPayload(LoyaltyAccountModel model);
}
