"""Proof of the problem, using app/open_app.py."""

from typing import Annotated

import pytest
from fastapi import Depends, FastAPI
from fastapi.testclient import TestClient

from app.open_app import app
from app.orders import ORDERS
from tests.conftest import call_tool, result_of


@pytest.fixture
def client():
    with TestClient(app, base_url="http://127.0.0.1:8000") as c:
        yield c


def test_rest_endpoint_needs_a_login(client):
    assert client.post("/orders/1/cancel").status_code == 401
    assert ORDERS[1]["status"] == "paid"


def test_same_function_as_a_tool_needs_nothing(client):
    response = call_tool(client, "cancel_order", order_id=1)

    assert response.status_code == 200
    assert result_of(response)["structuredContent"]["status"] == "cancelled"
    assert ORDERS[1]["status"] == "cancelled"


def test_depends_only_parameter_stops_the_app():
    mcp = FastAPI().mcp()

    def whoami(user: Annotated[str, Depends(lambda: "ann")]) -> str:
        return user

    with pytest.raises(TypeError, match="which FastMCP does not run"):
        mcp.tool(whoami)
