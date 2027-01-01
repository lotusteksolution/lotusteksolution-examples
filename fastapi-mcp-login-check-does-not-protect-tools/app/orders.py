"""The store's data. Both the REST API and the MCP tools use it."""

ORDERS: dict[int, dict] = {}


def reset_orders() -> None:
    ORDERS.clear()
    ORDERS[1] = {"id": 1, "item": "Keyboard", "owner": "ann", "status": "paid"}
    ORDERS[2] = {"id": 2, "item": "Monitor", "owner": "bob", "status": "paid"}


reset_orders()
