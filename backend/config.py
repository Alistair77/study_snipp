import os
from dotenv import load_dotenv

load_dotenv()

SUPABASE_URL = os.getenv("SUPABASE_URL", "")
SUPABASE_KEY = os.getenv("SUPABASE_KEY", "")
SUPABASE_SERVICE_KEY = os.getenv("SUPABASE_SERVICE_KEY", "")
JWT_SECRET = os.getenv("JWT_SECRET", "")

ALLOWED_ORIGINS = os.getenv(
    "ALLOWED_ORIGINS",
    "http://localhost:8080,http://localhost:3000",
).split(",")

def validate_config():
    missing = []
    if not SUPABASE_URL:
        missing.append("SUPABASE_URL")
    if not SUPABASE_KEY:
        missing.append("SUPABASE_KEY")
    if not SUPABASE_SERVICE_KEY:
        missing.append("SUPABASE_SERVICE_KEY")
    if not JWT_SECRET:
        missing.append("JWT_SECRET")
    if missing:
        raise RuntimeError(
            f"Missing required environment variables: {', '.join(missing)}"
        )
    if SUPABASE_SERVICE_KEY == SUPABASE_KEY:
        import logging
        logging.warning(
            "SUPABASE_SERVICE_KEY equals SUPABASE_KEY — the service role key "
            "should be a separate secret from your Supabase dashboard. "
            "Using the anon key in place of the service key will fail for "
            "service-role operations (e.g. profile creation)."
        )
    if JWT_SECRET in ("", "your-cryptographically-random-secret-here", "aininja-dev-secret-change-in-prod"):
        import logging
        logging.warning(
            "JWT_SECRET is a placeholder — generate a real secret with: "
            "python -c \"import secrets; print(secrets.token_urlsafe(32))\""
        )
