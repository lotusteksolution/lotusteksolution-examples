package com.lotustek.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
class GatewaySecurity {

    @Bean
    SecurityFilterChain security(HttpSecurity http,
            ClientRegistrationRepository clients) throws Exception {
        var paths = PathPatternRequestMatcher.withDefaults();
        var unauthorized = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

        return http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/assets/**", "/favicon.ico").permitAll()
                .anyRequest().authenticated())
            .oauth2Login(login -> login.defaultSuccessUrl("/", true))
            .exceptionHandling(errors -> errors
                .defaultAuthenticationEntryPointFor(unauthorized, paths.matcher("/api/**"))
                .defaultAuthenticationEntryPointFor(unauthorized, paths.matcher("/bff/**")))
            .csrf(csrf -> csrf.spa())
            .logout(logout -> logout.logoutSuccessHandler(oidcLogout(clients)))
            .build();
    }

    private LogoutSuccessHandler oidcLogout(ClientRegistrationRepository clients) {
        var handler = new OidcClientInitiatedLogoutSuccessHandler(clients);
        handler.setPostLogoutRedirectUri("{baseUrl}");
        // Let React navigate, instead of fetch following a cross-origin redirect
        handler.setRedirectStrategy((request, response, url) -> {
            response.setStatus(HttpStatus.ACCEPTED.value());
            response.setHeader("Location", url);
        });
        return handler;
    }

    // Keep tokens in the shared session, not in this instance's memory
    @Bean
    OAuth2AuthorizedClientRepository authorizedClients() {
        return new HttpSessionOAuth2AuthorizedClientRepository();
    }
}
