package com.glop.fidelity.out.postgresdb.mapper;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.in.restapi.payload.LoyaltyAccountData;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LoyaltyAccountMapperOut {
    @Mapping(target = "points", source = "pointsBalance")
    @Mapping(target = "id", source = "accountId")
    @Mapping(target = "clientId",  source = "clientId")
    @Mapping(target = "cityId",  source = "cityId")
    @Mapping(target = "VFP", source = "vfp")
    LoyaltyAccountModel toLoyaltyAccountModel(LoyaltyAccountEntity entity);
}
