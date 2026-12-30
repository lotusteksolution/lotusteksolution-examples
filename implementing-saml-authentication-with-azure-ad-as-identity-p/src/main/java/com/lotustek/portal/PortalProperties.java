package com.lotustek.portal;

import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Maps an Entra group object ID to a role name, without the ROLE_ prefix. */
@ConfigurationProperties("portal")
public record PortalProperties(@DefaultValue Map<String, String> groupRoles) {
}
