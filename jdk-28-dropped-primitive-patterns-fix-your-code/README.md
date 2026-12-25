# Fix Code Broken by JDK 28's Dropped Primitive Patterns

JDK 28 removed the primitive patterns preview. Rewrite instanceof float, narrowing record patterns and case int with plain Java 21 code.

Read the full tutorial: https://lotusteksolution.com/?p=831

## Run it

```bash
mvn -q test
```

This is the complete, tested example project from the post.
