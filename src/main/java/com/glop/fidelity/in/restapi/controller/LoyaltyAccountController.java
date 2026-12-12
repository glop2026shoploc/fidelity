package com.glop.fidelity.in.restapi.controller;

import com.glop.fidelity.domain.port.out.LoyaltyAccountPortIn;
import com.glop.fidelity.domain.port.in.LoyaltyAccountPortIn;
import com.glop.fidelity.in.restapi.config.security.AuthenticatedUser;
import com.glop.fidelity.in.restapi.mapper.LoyaltyAccountMapper;
import com.glop.fidelity.in.restapi.payload.LoyaltyAccountData;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import com.glop.fidelity.in.restapi.mapper.LoyaltyAccountInMapper;
import com.glop.fidelity.in.restapi.payload.LoyaltyAccountPayload;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/loyalty-account")
@RequiredArgsConstructor
public class LoyaltyAccountController {
    private final LoyaltyAccountPortIn loyaltyAccountPortIn;
    private final LoyaltyAccountInMapper loyaltyAccountInMapper;



    @GetMapping("/account")
    @Operation(summary = "Compte fidélité du client connecté",
            description = "404 si le client n'a pas encore de compte fidélité.")
    public ResponseEntity<LoyaltyAccountPayload> getMyAccount(@AuthenticationPrincipal AuthenticatedUser user) {
        // Le JWT ne porte pas d'autorités : seul un token client a un clientId
        if (user == null || user.clientId() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seul un client a un compte fidélité.");
        }
        return loyaltyAccountPortIn.getAccount(user.clientId())
                .map(loyaltyAccountInMapper::toPayload)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/data")
    @PreAuthorize("hasRole('CLIENT')")
    public LoyaltyAccountData getLoyaltyData(@AuthenticationPrincipal AuthenticatedUser authenticatedUser){
        return loyaltyAccountMapper.toLoyaltyAccountData(loyaltyAccountPortIn.findCurrentLoyaltyAccount(authenticatedUser.clientId()));
    }
}
