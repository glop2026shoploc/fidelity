package com.glop.fidelity.in.restapi.payload.points;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.UUID;

@Schema(name = "PointsOperation", description = "Points débités ou crédités pour une commande")
@Data
public class PointsOperationPayload {
        @Schema(description = "UUID du magasin")
        private UUID shopId;

        @Schema(description = "UUID de la  commande, un même identifiant n'est compté qu'une fois")
        private UUID orderId;

        @Schema(description = "Nombre de points, strictement positif", example = "60")
        private int points;
}
