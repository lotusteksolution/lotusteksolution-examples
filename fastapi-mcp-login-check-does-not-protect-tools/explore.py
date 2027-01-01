"""Is an MCP server open? python explore.py http://127.0.0.1:8000/mcp

Asks for the tool list without a token. Only check servers you run.
"""

import sys

import httpx2

if __name__ == "__main__":
    response = httpx2.post(
        sys.argv[1],
        headers={"Accept": "application/json, text/event-stream"},
        json={"jsonrpc": "2.0", "id": 1, "method": "tools/list", "params": {}},
    )
    if response.status_code == 401:
        print("Closed: 401 without a token")
    else:
        sys.exit(f"Not a 401: HTTP {response.status_code}\n{response.text}")
