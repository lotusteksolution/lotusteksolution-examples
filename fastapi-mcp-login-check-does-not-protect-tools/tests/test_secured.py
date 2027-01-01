"""Proof of the fix, using app/main.py."""

import asyncio

import pytest
from fastapi.testclient import TestClient
from fastmcp import Client, FastMCP
from fastmcp.server.auth.providers.jwt import RSAKeyPair

from app.auth import verifier
from app.main import app
from app.orders import ORDERS
from tests.conftest import call_tool, make_token, mcp_post, result_of

WRITE = ["orders:read", "orders:write"]


@pytest.fixture
def client():
    with TestClient(app, base_url="http://127.0.0.1:8000") as c:
        yield c


def test_no_token_is_rejected(client):
    response = call_tool(client, "cancel_order", order_id=1)

    assert response.status_code == 401
    assert ORDERS[1]["status"] == "paid"


@pytest.mark.parametrize(
    "bad",
    [
        {"audience": "billing-api"},
        {"issuer": "https://evil.example.com/"},
        {"expires_in_seconds": -60},
        {"scopes": []},
        {"keys": RSAKeyPair.generate()},
    ],
    ids=["other-audience", "other-issuer", "expired", "no-scope", "other-key"],
)
def test_bad_tokens_fail_at_both_doors(client, bad):
    token = make_token(**bad)
    headers = {"Authorization": f"Bearer {token}"}

    assert client.get("/orders/1", headers=headers).status_code == 401
    assert mcp_post(client, "tools/list", token=token).status_code == 401


def test_read_token_sees_only_read_tools(client):
    tools = result_of(mcp_post(client, "tools/list", token=make_token()))["tools"]

    # An exact list: a new tool without a scope makes this test fail.
    assert [tool["name"] for tool in tools] == ["get_order"]
    # The token is filled in by the server, so the AI never sees it.
    assert list(tools[0]["inputSchema"]["properties"]) == ["order_id"]


def test_read_token_cannot_cancel(client):
    response = call_tool(client, "cancel_order", make_token(), order_id=1)

    # Careful: the HTTP status is 200. The refusal is inside the reply.
    assert response.status_code == 200
    assert result_of(response)["isError"] is True
    assert ORDERS[1]["status"] == "paid"


def test_write_token_can_cancel_only_its_own_order(client):
    token = make_token(scopes=WRITE)

    own = result_of(call_tool(client, "cancel_order", token, order_id=1))
    other = result_of(call_tool(client, "cancel_order", token, order_id=2))

    assert own["structuredContent"]["status"] == "cancelled"
    assert other["isError"] is True
    assert ORDERS[2]["status"] == "paid"


def test_rest_api_follows_the_same_rules(client):
    read = {"Authorization": f"Bearer {make_token()}"}
    write = {"Authorization": f"Bearer {make_token(scopes=WRITE)}"}

    assert client.get("/orders/1", headers=read).status_code == 200
    assert client.get("/orders/2", headers=read).status_code == 404
    assert client.post("/orders/1/cancel", headers=read).status_code == 403
    assert client.post("/orders/1/cancel", headers=write).status_code == 200


def test_in_memory_client_skips_the_auth_provider():
    """Why the tests above use HTTP: this server has auth, and still answers."""
    server = FastMCP("demo", auth=verifier)

    @server.tool
    def ping() -> str:
        return "pong"

    async def call_without_token():
        async with Client(server) as mcp_client:
            return (await mcp_client.call_tool("ping")).data

    assert asyncio.run(call_without_token()) == "pong"
