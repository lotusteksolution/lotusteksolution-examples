package com.example.saml;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.Saml2ResponseAssertionAccessor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class EmployeeController {

    record Me(String username, String displayName, List<String> roles) {
    }

    record Payslip(String month, String status) {
    }

    @GetMapping("/me")
    Me me(Authentication authentication) {
        Saml2ResponseAssertionAccessor assertion =
                (Saml2ResponseAssertionAccessor) authentication.getCredentials();
        String displayName = assertion.getFirstAttribute("displayName");
        List<String> roles = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority -> authority.startsWith("ROLE_"))
            .sorted()
            .toList();
        return new Me(authentication.getName(), displayName, roles);
    }

    @GetMapping("/payroll")
    List<Payslip> payroll() {
        return List.of(new Payslip("November", "Paid"), new Payslip("December", "Pending"));
    }
}
