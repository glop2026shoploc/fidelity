package com.glop.fidelity.domain.model;

import java.util.UUID;

public record LoyaltyAccountModel(UUID clientId, int pointsBalance) {
}
