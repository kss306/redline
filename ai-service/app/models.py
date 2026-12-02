from __future__ import annotations

from typing import Literal
from pydantic import BaseModel


# --- Laya Question Types ---

class LayaChoice(BaseModel):
    type: Literal["choice"]
    instructions: str
    criteria: dict[str, str]


class LayaScore(BaseModel):
    type: Literal["score"]
    instructions: str
    criteria: list[str]


class LayaNoul(BaseModel):
    type: Literal["noul"]
    instructions: str


LayaQuestion = LayaChoice | LayaScore | LayaNoul


class LayaAnswerResult(BaseModel):
    choice: str | None = None
    score: int | None = None
    noul: float | None = None
    probabilities: dict[str, float] | None = None
    prediction_set: list[str] | None = None
    abstain: bool = False
    route: Literal["auto", "review"] = "auto"


# --- Request / Response ---

class HealthResponse(BaseModel):
    status: str
    model_loaded: bool
    version: str = "0.1.0"


class DecisionRequest(BaseModel):
    state: str
    questions: dict[str, LayaQuestion]
    context: dict[str, str] | None = None


class DecisionResponse(BaseModel):
    answers: dict[str, LayaAnswerResult]
    model_used: str
