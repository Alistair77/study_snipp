from fastapi import APIRouter
from models.content import CodeSubmission, CodeFeedback
from services.code_analyzer import analyze_code

router = APIRouter(prefix="/code", tags=["code"])


@router.post("/analyze", response_model=list[CodeFeedback])
async def analyze(submission: CodeSubmission):
    feedback = analyze_code(submission.code, submission.language)
    return feedback
