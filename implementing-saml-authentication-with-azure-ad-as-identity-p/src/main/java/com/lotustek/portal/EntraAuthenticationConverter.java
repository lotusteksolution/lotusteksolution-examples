package com.lotustek.portal;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseAuthenticationConverter;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseToken;
import org.springframework.security.saml2.provider.service.authentication.Saml2AssertionAuthentication;
import org.springframework.security.saml2.provider.service.authentication.Saml2Authentication;
import org.springframework.security.saml2.provider.service.authentication.Saml2ResponseAssertionAccessor;
import org.springframework.stereotype.Component;

@Component
class EntraAuthenticationConverter implements Converter<ResponseToken, Saml2Authentication> {

    private static final Logger log = LoggerFactory.getLogger(EntraAuthenticationConverter.class);

    private final ResponseAuthenticationConverter delegate = new ResponseAuthenticationConverter();
    private final PortalProperties properties;

    EntraAuthenticationConverter(PortalProperties properties) {
        this.properties = properties;
    }

    @Override
    public Saml2Authentication convert(ResponseToken token) {
        Saml2Authentication login = delegate.convert(token);
        var assertion = (Saml2ResponseAssertionAccessor) login.getCredentials();

        Set<GrantedAuthority> authorities = new LinkedHashSet<>(login.getAuthorities());
        for (Object role : values(assertion, EntraClaims.ROLE)) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
        for (Object groupId : values(assertion, EntraClaims.GROUPS)) {
            String role = properties.groupRoles().get(groupId.toString());
            if (role != null) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
        }
        if (!values(assertion, EntraClaims.GROUPS_OVERAGE).isEmpty()) {
            log.warn("Entra left out the groups of {}: the user is in more than 150", login.getName());
        }

        String registrationId = token.getToken().getRelyingPartyRegistration().getRegistrationId();
        return new Saml2AssertionAuthentication(login.getPrincipal(), assertion, authorities, registrationId);
    }

    private static List<Object> values(Saml2ResponseAssertionAccessor assertion, String claim) {
        List<Object> values = assertion.getAttribute(claim);
        return values == null ? List.of() : values;
    }
}
