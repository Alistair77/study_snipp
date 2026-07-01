import logging
from fastapi import APIRouter, Depends, HTTPException
from middleware.auth import get_current_user
from models.progress import ProgressSync, ProgressResponse
from supabase_client import get_service_client

logger = logging.getLogger("aininja")
router = APIRouter(prefix="/progress", tags=["progress"])


@router.get("/me")
async def get_progress(user_id: str = Depends(get_current_user)):
    service = get_service_client()
    try:
        resp = service.table("progress").select("*").eq("user_id", user_id).execute()
        if not resp.data:
            return {
                "progress": {
                    "user_id": user_id,
                    "xp": 0,
                    "level": 1,
                    "quizzes_completed": 0,
                    "correct_answers": 0,
                    "streak_days": 0,
                    "snippets_viewed": 0,
                    "codelabs_completed": 0,
                    "unlocked_achievements": [],
                    "last_synced": None,
                }
            }
        return {"progress": resp.data[0]}
    except Exception as e:
        logger.error("get progress error: %s", e)
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/sync")
async def sync_progress(
    data: ProgressSync,
    user_id: str = Depends(get_current_user),
):
    service = get_service_client()
    try:
        existing = service.table("progress").select("id").eq("user_id", user_id).execute()

        payload = {
            "user_id": user_id,
            "xp": data.xp,
            "level": data.level,
            "quizzes_completed": data.quizzes_completed,
            "correct_answers": data.correct_answers,
            "streak_days": data.streak_days,
            "snippets_viewed": data.snippets_viewed,
            "codelabs_completed": data.codelabs_completed,
            "unlocked_achievements": data.unlocked_achievements,
        }

        if existing.data:
            resp = service.table("progress").update(payload).eq("user_id", user_id).execute()
        else:
            resp = service.table("progress").insert(payload).execute()

        return {"progress": resp.data[0], "synced": True}
    except Exception as e:
        logger.error("sync progress error: %s", e)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/leaderboard")
async def get_leaderboard():
    service = get_service_client()
    try:
        resp = (
            service.table("progress")
            .select("user_id, xp, level")
            .order("xp", desc=True)
            .limit(20)
            .execute()
        )
        return {"leaderboard": resp.data}
    except Exception as e:
        logger.error("leaderboard error: %s", e)
        raise HTTPException(status_code=500, detail=str(e))
