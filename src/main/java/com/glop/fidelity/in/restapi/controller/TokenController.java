package com.glop.fidelity.in.restapi.controller;

import com.glop.fidelity.in.restapi.config.security.AuthenticatedUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/fidelity")
public class TokenController {

    @GetMapping("/me")
    public CurrentUserResponse currentUser(@AuthenticationPrincipal AuthenticatedUser user) {
        return new CurrentUserResponse(user.userId(), user.clientId(), user.cityId(), user.role());
    }

    public record CurrentUserResponse(UUID userId, UUID clientId, UUID cityId, String role) {
    }
}
