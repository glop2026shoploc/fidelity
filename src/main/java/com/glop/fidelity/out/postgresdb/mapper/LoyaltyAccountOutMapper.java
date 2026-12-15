package com.glop.fidelity.out.postgresdb.mapper;

import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LoyaltyAccountOutMapper {

    @Mapping(target = "id", source = "accountId")
    @Mapping(source = "clientId", target = "clientId")
    @Mapping(source = "pointsBalance", target = "pointsBalance")
    @Mapping(target = "cityId",  source = "cityId")
    @Mapping(target = "VFP", source = "vfp")
    LoyaltyAccountModel toModel(LoyaltyAccountEntity entity);
}
