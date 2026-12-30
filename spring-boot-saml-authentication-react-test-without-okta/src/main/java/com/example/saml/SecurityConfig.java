package com.example.saml;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import org.opensaml.saml.saml2.core.Assertion;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
public class SecurityConfig {

    /** The only IdP groups this app knows. Any other group in the assertion is ignored. */
    private static final Map<String, String> GROUP_TO_ROLE = Map.of(
            "hr-payroll", "ROLE_PAYROLL",
            "it-admins", "ROLE_ADMIN");

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/assets/**").permitAll()
                .requestMatchers("/api/payroll/**").hasRole("PAYROLL")
                .anyRequest().authenticated())
            .saml2Login(saml -> saml
                .authenticationManager(new ProviderManager(samlProvider()))
                .defaultSuccessUrl("/", true)
                .failureUrl("/?error=saml"))
            .saml2Metadata(Customizer.withDefaults())
            .exceptionHandling(errors -> errors
                .defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    PathPatternRequestMatcher.withDefaults().matcher("/api/**")))
            .csrf(csrf -> csrf.spa())
            .logout(logout -> logout
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)));
        return http.build();
    }

    private static OpenSaml5AuthenticationProvider samlProvider() {
        ResponseAuthenticationConverter converter = new ResponseAuthenticationConverter();
        converter.setGrantedAuthoritiesConverter(SecurityConfig::rolesFrom);

        OpenSaml5AuthenticationProvider provider = new OpenSaml5AuthenticationProvider();
        provider.setResponseAuthenticationConverter(converter);
        return provider;
    }

    private static Collection<GrantedAuthority> rolesFrom(Assertion assertion) {
        Stream<String> mapped = assertion.getAttributeStatements().stream()
            .flatMap(statement -> statement.getAttributes().stream())
            .filter(attribute -> "groups".equals(attribute.getName()))
            .flatMap(attribute -> attribute.getAttributeValues().stream())
            .map(value -> GROUP_TO_ROLE.get(value.getDOM().getTextContent().trim()))
            .filter(Objects::nonNull);

        List<GrantedAuthority> roles = Stream.concat(Stream.of("ROLE_USER"), mapped)
            .distinct()
            .<GrantedAuthority>map(SimpleGrantedAuthority::new)
            .toList();
        return roles;
    }
}
