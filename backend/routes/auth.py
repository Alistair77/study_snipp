from fastapi import APIRouter, Depends, HTTPException, Request
from middleware.auth import get_current_user
from models.user import UserSignup, UserLogin, OTPVerify, ProfileCreate
from supabase_client import get_supabase, get_service_client
from limiter import limiter

router = APIRouter(prefix="/auth", tags=["auth"])


@router.post("/signup")
@limiter.limit("5/minute")
async def signup(request: Request, data: UserSignup):
    supabase = get_supabase()
    try:
        resp = supabase.auth.sign_up({"email": data.email, "password": data.password})
        return {"user_id": resp.user.id}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@router.post("/login")
@limiter.limit("10/minute")
async def login(request: Request, data: UserLogin):
    supabase = get_supabase()
    try:
        resp = supabase.auth.sign_in_with_password(
            {"email": data.email, "password": data.password}
        )
        return {
            "user_id": resp.user.id,
        }
    except Exception as e:
        raise HTTPException(status_code=401, detail="Invalid credentials")


@router.post("/verify-otp")
@limiter.limit("5/minute")
async def verify_otp(request: Request, data: OTPVerify):
    supabase = get_supabase()
    try:
        resp = supabase.auth.verify_otp(
            {"email": data.email, "token": data.otp, "type": "email"}
        )
        return {"verified": True, "user_id": resp.user.id}
    except Exception as e:
        raise HTTPException(status_code=400, detail="Invalid or expired OTP")


@router.post("/profile")
async def create_profile(
    data: ProfileCreate,
    user_id: str = Depends(get_current_user),
):
    service = get_service_client()
    try:
        resp = service.table("profiles").insert({
            "user_id": user_id,
            "name": data.name,
            "age": data.age,
            "study_interests": data.study_interests,
            "extras": data.extras,
        }).execute()
        return {"profile": resp.data[0]}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))
