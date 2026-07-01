from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from supabase_client import get_supabase

security = HTTPBearer(auto_error=False)


async def get_current_user(
    credentials: HTTPAuthorizationCredentials = Depends(security),
) -> str:
    if credentials is None:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Missing authorization header",
        )

    supabase = get_supabase()
    try:
        resp = supabase.auth.get_user(credentials.credentials)
        return resp.user.id
    except Exception:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid or expired token",
        )


async def get_optional_user(
    credentials: HTTPAuthorizationCredentials = Depends(security),
) -> str | None:
    if credentials is None:
        return None
    supabase = get_supabase()
    try:
        resp = supabase.auth.get_user(credentials.credentials)
        return resp.user.id
    except Exception:
        return None
