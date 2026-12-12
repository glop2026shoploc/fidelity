package com.glop.fidelity.in.restapi.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Schema(name = "LoyaltyAccount", description = "Compte fidélité du client connecté")
@Data
public class LoyaltyAccountPayload{

        @Schema(description = "Identifiant du compte de fidélité")
        private UUID loyaltyAccountId;

        @Schema(description = "Identifiant du compte de client")
        private UUID clientId;
        @Schema(description = "Identifiant de la ville associé au compte")
        private UUID cityId;

        @Schema(description = "L'utilisateur est-il VFP", example = "true")
        private boolean isVFP;

        @Schema(description = "Solde de points de fidélité", example = "150")
        int pointsBalance;
}
