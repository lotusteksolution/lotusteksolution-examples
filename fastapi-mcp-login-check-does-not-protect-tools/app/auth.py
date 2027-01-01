"""One set of token rules, used by the REST API and by the MCP server."""

import os
from typing import Annotated

from fastapi import Depends, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from fastmcp.dependencies import Depends as MCPDepends
from fastmcp.server.auth import AccessToken
from fastmcp.server.auth.providers.jwt import JWTVerifier
from fastmcp.server.dependencies import get_access_token

# os.environ[...] (not .get) on purpose: a missing issuer or audience must stop
# the app, because JWTVerifier skips a check when its value is None.
verifier = JWTVerifier(
    jwks_uri=os.environ.get("JWT_JWKS_URL"),
    public_key=os.environ.get("JWT_PUBLIC_KEY"),
    issuer=os.environ["JWT_ISSUER"],
    audience=os.environ["JWT_AUDIENCE"],
    required_scopes=["orders:read"],
)

bearer = HTTPBearer()


async def require_login(
    credentials: Annotated[HTTPAuthorizationCredentials, Depends(bearer)],
) -> AccessToken:
    """The REST door: FastAPI runs this."""
    token = await verifier.verify_token(credentials.credentials)
    if token is None:
        raise HTTPException(401, "Invalid token", {"WWW-Authenticate": "Bearer"})
    return token


def require_write(token: Annotated[AccessToken, Depends(require_login)]) -> None:
    if "orders:write" not in token.scopes:
        raise HTTPException(403, "Needs the orders:write scope")


def mcp_login() -> AccessToken:
    """The MCP door: FastMCP runs this, after app.mcp(auth=...) checked the token."""
    token = get_access_token()
    if token is None:
        raise PermissionError("No verified token")
    return token


CurrentToken = Annotated[AccessToken, Depends(require_login), MCPDepends(mcp_login)]
