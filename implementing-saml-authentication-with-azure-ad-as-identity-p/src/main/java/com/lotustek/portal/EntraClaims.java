package com.lotustek.portal;

/** The attribute names Microsoft Entra ID really puts in its SAML assertions. */
final class EntraClaims {

    static final String EMAIL = "http://schemas.xmlsoap.org/ws/2005/05/identity/claims/emailaddress";
    static final String DISPLAY_NAME = "http://schemas.microsoft.com/identity/claims/displayname";
    static final String ROLE = "http://schemas.microsoft.com/ws/2008/06/identity/claims/role";
    static final String GROUPS = "http://schemas.microsoft.com/ws/2008/06/identity/claims/groups";
    static final String GROUPS_OVERAGE = "http://schemas.microsoft.com/claims/groups.link";

    private EntraClaims() {
    }
}
