"""THE FIX: the MCP server checks tokens too, and each tool checks its scope."""

from fastapi import Depends, FastAPI, HTTPException
from fastmcp.server.auth import require_scopes

from app.auth import CurrentToken, require_login, require_write, verifier
from app.orders import ORDERS

app = FastAPI(title="Orders", dependencies=[Depends(require_login)])
mcp = app.mcp(auth=verifier)


def find_order(order_id: int, owner: str | None) -> dict:
    order = ORDERS.get(order_id)
    if order is None or order["owner"] != owner:
        raise HTTPException(404, "Order not found")
    return order


@mcp.tool
@app.get("/orders/{order_id}")
def get_order(order_id: int, token: CurrentToken) -> dict:
    """Get one of your own orders."""
    return find_order(order_id, token.subject)


@mcp.tool(auth=require_scopes("orders:write"))
@app.post("/orders/{order_id}/cancel", dependencies=[Depends(require_write)])
def cancel_order(order_id: int, token: CurrentToken) -> dict:
    """Cancel one of your own orders."""
    order = find_order(order_id, token.subject)
    order["status"] = "cancelled"
    return order
