# PostgreSQL 19 Turned JIT Off: Find Your Queries That Got Slower

PostgreSQL 19 disables JIT by default. Diff pg_stat_statements across the upgrade to find slower queries and re-enable JIT only where it helps.

Read the full tutorial: https://lotusteksolution.com/?p=878

## Run it

```bash
mvn -q test
```

This is the complete, tested example project from the post.
