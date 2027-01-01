# FastAPI MCP: Your Login Check Doesn't Protect Your Tools

FastAPI dependencies never run for MCP tools, so anyone can call them. Prove the gap with a test, then close it with JWT auth and scopes.

Read the full tutorial: https://lotusteksolution.com/?p=1654

## Run it

```bash
python3 -m venv .venv && .venv/bin/pip install -q -r requirements.txt && .venv/bin/python -m pytest -q
```

This is the complete, tested example project from the post.
