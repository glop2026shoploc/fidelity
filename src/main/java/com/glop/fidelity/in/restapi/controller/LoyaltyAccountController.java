package com.glop.fidelity.in.restapi.controller;

import com.glop.fidelity.domain.port.out.LoyaltyAccountPortIn;
import com.glop.fidelity.in.restapi.config.security.AuthenticatedUser;
import com.glop.fidelity.in.restapi.mapper.LoyaltyAccountMapper;
import com.glop.fidelity.in.restapi.payload.LoyaltyAccountData;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/loyalty-account")
@RequiredArgsConstructor
public class LoyaltyAccountController {
    private final LoyaltyAccountPortIn loyaltyAccountPortIn;
    private final LoyaltyAccountMapper loyaltyAccountMapper;


    @GetMapping("/data")
    @PreAuthorize("hasRole('CLIENT')")
    public LoyaltyAccountData getLoyaltyData(@AuthenticationPrincipal AuthenticatedUser authenticatedUser){
        return loyaltyAccountMapper.toLoyaltyAccountData(loyaltyAccountPortIn.findCurrentLoyaltyAccount(authenticatedUser.clientId()));
    }
}
