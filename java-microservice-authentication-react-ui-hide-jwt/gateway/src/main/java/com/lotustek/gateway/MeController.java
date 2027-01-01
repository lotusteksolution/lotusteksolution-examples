package com.lotustek.gateway;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class MeController {

    record Me(String name, List<String> roles) {}

    @GetMapping("/bff/me")
    Me me(@AuthenticationPrincipal OidcUser user) {
        List<String> roles = user.getClaimAsStringList("roles");
        return new Me(user.getPreferredUsername(), roles == null ? List.of() : roles);
    }
}
