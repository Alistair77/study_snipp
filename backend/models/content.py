from pydantic import BaseModel
from typing import Optional


class SnippetBase(BaseModel):
    id: str
    title: str
    code: str
    tip: str
    category: str


class QuestionBase(BaseModel):
    id: str
    text: str
    options: list[str]
    correct_index: int
    explanation: str
    snippet: Optional[SnippetBase] = None


class ModuleBase(BaseModel):
    id: str
    title: str
    description: str
    questions: list[QuestionBase]
    snippets: list[SnippetBase]


class CourseBase(BaseModel):
    id: str
    title: str
    description: str
    icon: str
    color: int
    modules: list[ModuleBase]


class CodeSubmission(BaseModel):
    code: str
    language: str
    user_id: Optional[str] = None


class CodeFeedback(BaseModel):
    type: str  # success, warning, error, info
    message: str
    line: Optional[int] = None
