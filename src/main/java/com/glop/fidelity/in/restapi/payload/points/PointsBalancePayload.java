package com.glop.fidelity.in.restapi.payload.points;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(name = "PointsBalance", description = "Solde de points d'un client")
@Data
public class PointsBalancePayload{
        @Schema(description = "Solde de points de fidélité", example = "150")
        private int pointsBalance;
}
