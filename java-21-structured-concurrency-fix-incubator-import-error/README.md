# Java 21 Structured Concurrency: Fix the Incubator Import Error

jdk.incubator.concurrent does not exist in Java 21. Fix the import and flags, cancel failed calls safely, and see what breaks again on Java 25.

Read the full tutorial: https://lotusteksolution.com/?p=712

## Run it

```bash
mvn -q test -Djava21.api.jdk=24
```

This is the complete, tested example project from the post.
