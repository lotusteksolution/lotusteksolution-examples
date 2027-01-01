"""Try it by hand: python dev_server.py (or: python dev_server.py open)

Makes a throwaway key and prints test tokens. For your own computer only.
"""

import os
import sys

import uvicorn
from fastmcp.server.auth.providers.jwt import RSAKeyPair

ISSUER = "http://localhost/dev"
AUDIENCE = "orders-api"

if __name__ == "__main__":
    keys = RSAKeyPair.generate()
    os.environ["JWT_PUBLIC_KEY"] = keys.public_key
    os.environ["JWT_ISSUER"] = ISSUER
    os.environ["JWT_AUDIENCE"] = AUDIENCE

    for name, scopes in {
        "READ": ["orders:read"],
        "WRITE": ["orders:read", "orders:write"],
    }.items():
        token = keys.create_token(
            subject="ann", issuer=ISSUER, audience=AUDIENCE, scopes=scopes
        )
        print(f"{name}={token}\n", flush=True)

    target = "app.open_app:app" if "open" in sys.argv else "app.main:app"
    uvicorn.run(target, host="127.0.0.1", port=8000)
