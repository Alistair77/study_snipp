import logging
import uuid
from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from slowapi import _rate_limit_exceeded_handler
from slowapi.errors import RateLimitExceeded
from starlette.middleware.base import BaseHTTPMiddleware

from config import ALLOWED_ORIGINS, validate_config
from limiter import limiter
from routes.auth import router as auth_router
from routes.content import router as content_router
from routes.code import router as code_router
from routes.whatsapp import router as whatsapp_router
from routes.progress import router as progress_router

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s %(levelname)s %(message)s",
)
logger = logging.getLogger("aininja")


class RequestLoggingMiddleware(BaseHTTPMiddleware):
    async def dispatch(self, request: Request, call_next):
        request_id = str(uuid.uuid4())[:8]
        logger.info("request  id=%s method=%s path=%s", request_id, request.method, request.url.path)
        response = await call_next(request)
        logger.info(
            "response id=%s status=%d", request_id, response.status_code
        )
        return response


MAX_BODY_SIZES = {
    "/auth/": 1024 * 10,
    "/code/analyze": 1024 * 512,
}


class MaxBodySizeMiddleware(BaseHTTPMiddleware):
    async def dispatch(self, request: Request, call_next):
        content_length = request.headers.get("content-length")
        if content_length:
            for prefix, limit in MAX_BODY_SIZES.items():
                if request.url.path.startswith(prefix):
                    if int(content_length) > limit:
                        return JSONResponse(
                            status_code=413,
                            content={"detail": f"Request body too large (max {limit} bytes)"},
                        )
                    break
        return await call_next(request)


@asynccontextmanager
async def lifespan(app: FastAPI):
    validate_config()
    logger.info("AINinja API starting — config validated")
    yield
    logger.info("AINinja API shutting down")


app = FastAPI(
    title="AINinja API",
    description="Backend for the AINinja AI learning app",
    version="1.0.0",
    lifespan=lifespan,
)

app.state.limiter = limiter
app.add_exception_handler(RateLimitExceeded, _rate_limit_exceeded_handler)

app.add_middleware(
    CORSMiddleware,
    allow_origins=ALLOWED_ORIGINS,
    allow_credentials=True,
    allow_methods=["GET", "POST", "PUT", "DELETE", "OPTIONS"],
    allow_headers=["Authorization", "Content-Type"],
)

app.add_middleware(MaxBodySizeMiddleware)
app.add_middleware(RequestLoggingMiddleware)

app.include_router(auth_router)
app.include_router(content_router)
app.include_router(code_router)
app.include_router(whatsapp_router)
app.include_router(progress_router)


@app.get("/health")
async def health():
    return {"status": "ok", "version": "1.0.0"}
