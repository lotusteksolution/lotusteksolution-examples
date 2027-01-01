"""THE GAP: looks protected, but anyone can call the tool. Do not deploy this."""

from fastapi import Depends, FastAPI, HTTPException

from app.auth import require_login
from app.orders import ORDERS

app = FastAPI(title="Orders", dependencies=[Depends(require_login)])
mcp = app.mcp()


@mcp.tool
@app.post("/orders/{order_id}/cancel")
def cancel_order(order_id: int) -> dict:
    """Cancel an order."""
    if order_id not in ORDERS:
        raise HTTPException(404, "Order not found")
    ORDERS[order_id]["status"] = "cancelled"
    return ORDERS[order_id]
