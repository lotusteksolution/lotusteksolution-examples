# SAML with Azure AD, Spring Security and React: Fix CORS and 403s

Set up Azure AD SAML login with Spring Security and React, fix the CORS error on fetch, and turn Entra claims into roles that pass hasRole.

Read the full tutorial: https://lotusteksolution.com/?p=730

## Run it

```bash
mvn -q test && npm --prefix frontend install && npm --prefix frontend test
```

This is the complete, tested example project from the post.
