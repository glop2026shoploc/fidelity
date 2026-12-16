package com.glop.fidelity.in.restapi.controller;

import com.glop.fidelity.domain.port.in.points.PointsPortIn;
import com.glop.fidelity.in.restapi.config.security.AuthenticatedUser;
import com.glop.fidelity.in.restapi.payload.points.PointsBalancePayload;
import com.glop.fidelity.in.restapi.payload.points.PointsOperationPayload;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/clients/{clientId}/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsPortIn pointsPortIn;

    @GetMapping
    @Operation(summary = "Solde de points du client", description = "404 si le client n'a pas de compte fidélité.")
    public PointsBalancePayload getPointsBalance(@PathVariable UUID clientId,
                                                 @AuthenticationPrincipal AuthenticatedUser user) {
        checkOwner(clientId, user);
        PointsBalancePayload payload = new PointsBalancePayload();
        payload.setPointsBalance(pointsPortIn.getPointsBalance(clientId));
        return payload;
    }

    @PostMapping("/spend")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Débite les points d'une commande payée en points",
            description = "409 si le solde ne suffit pas. Rejouer la même commande ne débite pas deux fois.")
    public void spendPoints(@PathVariable UUID clientId, @RequestBody PointsOperationPayload request,
                            @AuthenticationPrincipal AuthenticatedUser user) {
        checkOwner(clientId, user);
        pointsPortIn.spendPoints(clientId, request.getShopId(), request.getOrderId(), request.getPoints());
    }

    @PostMapping("/earn")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Crédite les points gagnés par une commande payée en argent",
            description = "Rejouer la même commande ne crédite pas deux fois.")
    public void earnPoints(@PathVariable UUID clientId, @RequestBody PointsOperationPayload request,
                           @AuthenticationPrincipal AuthenticatedUser user) {
        checkOwner(clientId, user);
        pointsPortIn.earnPoints(clientId, user.cityId(), request.getShopId(), request.getOrderId(), request.getPoints());
    }

    private static void checkOwner(UUID clientId, AuthenticatedUser user) {
        if (user == null || !clientId.equals(user.clientId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Un client ne gère que ses propres points.");
        }
    }
}
