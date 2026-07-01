from fastapi import APIRouter, HTTPException
from supabase_client import get_supabase

router = APIRouter(prefix="/content", tags=["content"])


@router.get("/courses")
async def get_courses():
    supabase = get_supabase()
    try:
        resp = supabase.table("courses").select("*").execute()
        return {"courses": resp.data}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/courses/{course_id}")
async def get_course(course_id: str):
    supabase = get_supabase()
    try:
        resp = supabase.table("courses").select("*").eq("id", course_id).execute()
        if not resp.data:
            raise HTTPException(status_code=404, detail="Course not found")
        course = resp.data[0]
        modules_resp = supabase.table("modules").select("*").eq("course_id", course_id).execute()
        course["modules"] = modules_resp.data
        return {"course": course}
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/snippets")
async def get_snippets(category: str | None = None):
    supabase = get_supabase()
    try:
        query = supabase.table("snippets").select("*")
        if category:
            query = query.eq("category", category)
        resp = query.execute()
        return {"snippets": resp.data}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
