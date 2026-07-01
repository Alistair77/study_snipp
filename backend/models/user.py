from pydantic import BaseModel, EmailStr
from typing import Optional


class UserSignup(BaseModel):
    email: str
    password: str


class UserLogin(BaseModel):
    email: str
    password: str


class OTPVerify(BaseModel):
    email: str
    otp: str


class ProfileCreate(BaseModel):
    name: str
    age: int
    study_interests: list[str]
    extras: Optional[str] = None


class UserResponse(BaseModel):
    id: str
    email: str
    profile: Optional[ProfileCreate] = None
