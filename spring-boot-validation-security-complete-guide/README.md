# Spring Boot Validation & Security: Fix 400s That Should Be 403

@Valid runs before @PreAuthorize, and @Secured may be ignored. Fix both in Spring Boot and return the right 400, 401 or 403, with tests.

Read the full tutorial: https://lotusteksolution.com/?p=604

## Run it

```bash
mvn -q test
```

This is the complete, tested example project from the post.
