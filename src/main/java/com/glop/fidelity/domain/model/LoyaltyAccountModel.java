package com.glop.fidelity.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoyaltyAccountModel {
    private UUID id;
    private UUID clientId;
    private UUID cityId;
    private Integer pointsBalance;
    private boolean isVFP;
}
