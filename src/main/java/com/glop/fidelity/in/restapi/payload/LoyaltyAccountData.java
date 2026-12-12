package com.glop.fidelity.in.restapi.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyAccountData {
    @Schema(description = "Identifiant du compte de fidélité")
    private UUID loyaltyAccountId;
    @Schema(description = "Identifiant du compte de client")
    private UUID clientId;
    @Schema(description = "Identifiant de la ville associé au compte")
    private UUID cityId;
    @Size(min = 0)
    @Schema(description = "Nombre de points de fidélités", example = "1505")
    private Integer loyaltyPoint;

    @Schema(description = "L'utilisateur est-il VFP", example = "true")
    private boolean isVFP;
}
