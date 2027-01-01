# Scalable Web UI with Microservices: Survive a Service Outage

Build a scalable React Web UI over Spring Boot 4.2 microservices using a parallel Web BFF, per-service timeouts, and React Error Boundaries.

Read the full tutorial: https://lotusteksolution.com/?p=136

## Run it

```bash
mvn -f bff/pom.xml -q test && npm --prefix web-ui install && npm --prefix web-ui test
```

This is the complete, tested example project from the post.
