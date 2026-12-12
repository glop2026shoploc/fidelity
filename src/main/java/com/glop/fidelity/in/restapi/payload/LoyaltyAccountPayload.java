package com.glop.fidelity.in.restapi.payload;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LoyaltyAccount", description = "Compte fidélité du client connecté")
public record LoyaltyAccountPayload(
        @Schema(description = "Solde de points de fidélité", example = "150") int pointsBalance
) {
}
