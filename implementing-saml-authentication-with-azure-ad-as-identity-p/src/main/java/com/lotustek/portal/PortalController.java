package com.lotustek.portal;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.Saml2ResponseAssertionAccessor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class PortalController {

    record Me(String username, String name, String email, List<String> roles) {
    }

    record Announcement(String text) {
    }

    private final List<Announcement> announcements = new CopyOnWriteArrayList<>();

    @GetMapping("/me")
    Me me(Authentication authentication) {
        var assertion = (Saml2ResponseAssertionAccessor) authentication.getCredentials();
        List<String> roles = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority -> authority.startsWith("ROLE_"))
            .map(authority -> authority.substring("ROLE_".length()))
            .toList();
        return new Me(
            authentication.getName(),
            assertion.getFirstAttribute(EntraClaims.DISPLAY_NAME),
            assertion.getFirstAttribute(EntraClaims.EMAIL),
            roles);
    }

    @GetMapping("/announcements")
    List<Announcement> list() {
        return announcements;
    }

    @PostMapping("/announcements")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    Announcement publish(@RequestBody Announcement announcement) {
        announcements.add(announcement);
        return announcement;
    }
}
