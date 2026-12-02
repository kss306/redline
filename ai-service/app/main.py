import os

from fastapi import FastAPI, HTTPException

from app.agent import get_router, is_loaded
from app.models import DecisionRequest, DecisionResponse, HealthResponse

APP_VERSION = os.getenv("APP_VERSION", "dev")
app = FastAPI(title="redline ai-service", version=APP_VERSION)


@app.get("/health", response_model=HealthResponse)
async def health() -> HealthResponse:
    return HealthResponse(
        status="ok",
        model_loaded=is_loaded(),
        version=APP_VERSION,
    )


@app.post("/decide", response_model=DecisionResponse)
async def decide(payload: DecisionRequest) -> DecisionResponse:
    try:
        router = get_router()
        questions_dict = {k: v.model_dump() for k, v in
                          payload.questions.items()}
        result = router.predict(payload.state, questions_dict)
        return DecisionResponse(
            answers=result["answers"],
            model_used=result["routing"]["model"],
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e)) from e
