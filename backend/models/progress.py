from pydantic import BaseModel
from typing import Optional


class ProgressSync(BaseModel):
    xp: int = 0
    level: int = 1
    quizzes_completed: int = 0
    correct_answers: int = 0
    streak_days: int = 0
    snippets_viewed: int = 0
    codelabs_completed: int = 0
    unlocked_achievements: list[str] = []


class ProgressResponse(BaseModel):
    id: Optional[str] = None
    user_id: str
    xp: int
    level: int
    quizzes_completed: int
    correct_answers: int
    streak_days: int
    snippets_viewed: int
    codelabs_completed: int
    unlocked_achievements: list[str]
    last_synced: Optional[str] = None
