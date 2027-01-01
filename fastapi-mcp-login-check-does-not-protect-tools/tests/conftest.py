import json
import os

import pytest
from fastmcp.server.auth.providers.jwt import RSAKeyPair

ISSUER = "https://login.example.com/"
AUDIENCE = "orders-api"
KEYS = RSAKeyPair.generate()

# app/auth.py reads these when it is imported, so set them first.
os.environ.pop("JWT_JWKS_URL", None)
os.environ["JWT_PUBLIC_KEY"] = KEYS.public_key
os.environ["JWT_ISSUER"] = ISSUER
os.environ["JWT_AUDIENCE"] = AUDIENCE

from app.orders import reset_orders  # noqa: E402


@pytest.fixture(autouse=True)
def fresh_orders():
    reset_orders()


def make_token(keys=KEYS, **changes) -> str:
    """A valid read-only token for Ann. Pass changes to break one thing."""
    claims = {
        "subject": "ann",
        "issuer": ISSUER,
        "audience": AUDIENCE,
        "scopes": ["orders:read"],
    }
    return keys.create_token(**(claims | changes))


def mcp_post(client, method, params=None, token=None):
    """Send one MCP message over HTTP, like a real MCP client does."""
    headers = {"Accept": "application/json, text/event-stream"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    body = {"jsonrpc": "2.0", "id": 1, "method": method, "params": params or {}}
    return client.post("/mcp", json=body, headers=headers)


def call_tool(client, name, token=None, **arguments):
    params = {"name": name, "arguments": arguments}
    return mcp_post(client, "tools/call", params, token)


def result_of(response) -> dict:
    """Read the JSON out of the one-event SSE reply."""
    data = [x for x in response.text.splitlines() if x.startswith("data: ")]
    return json.loads(data[-1][6:])["result"]
