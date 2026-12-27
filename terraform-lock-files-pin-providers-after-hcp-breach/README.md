# Terraform Lock Files: Pin Your Providers Before CI Upgrades Them

Commit .terraform.lock.hcl for every platform, run init in readonly mode, and fail PRs that silently change provider versions or hashes.

Read the full tutorial: https://lotusteksolution.com/?p=871

## Run it

```bash
mvn -q test
```

This is the complete, tested example project from the post.
