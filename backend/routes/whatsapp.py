import logging
from fastapi import APIRouter, HTTPException, Request

logger = logging.getLogger("aininja")
router = APIRouter(prefix="/whatsapp", tags=["whatsapp"])

TWILIO_WHATSAPP_NUMBER = "whatsapp:+14155238886"

@router.post("/webhook")
async def whatsapp_webhook(request: Request):
    try:
        body = await request.form()
        message_body = body.get("Body", "").strip().lower()
        from_number = body.get("From", "")
        wa_id = body.get("WaId", "")

        logger.info("whatsapp msg from=%s body=%s", from_number, message_body[:100])

        if message_body in ("quiz", "quiz me"):
            reply = "Let's test your knowledge! Open the AINinja app and go to the Quiz tab to start."
        elif message_body in ("courses", "show courses"):
            reply = "Browse courses in the AINinja app under the Learn tab."
        elif message_body in ("snippets", "show snippets"):
            reply = "Check out code snippets in the AINinja app under Learn > Snippets."
        elif message_body in ("roadmap", "roadmaps"):
            reply = "View career roadmaps in the AINinja app under the Roadmap tab."
        elif message_body in ("help", "hello", "hi"):
            reply = (
                "Welcome to AINinja! You can:\n"
                "- Send \"quiz\" to start a quiz\n"
                "- Send \"courses\" to browse courses\n"
                "- Send \"snippets\" for code snippets\n"
                "- Send \"roadmap\" for career roadmaps\n"
                "- Send \"status\" for your learning progress\n\n"
                "Open the app for the full experience!"
            )
        elif message_body == "status":
            reply = "Open the AINinja app and check your Profile tab for your XP, streak, and achievements!"
        else:
            reply = (
                f"I got your message: \"{body.get('Body', '')}\". "
                "Try sending \"help\" to see what I can do, or open the AINinja app!"
            )

        try:
            from twilio.rest import Client
            account_sid = ""
            auth_token = ""
            client = Client(account_sid, auth_token)
            client.messages.create(
                from_=TWILIO_WHATSAPP_NUMBER,
                body=reply,
                to=from_number
            )
        except Exception:
            logger.warning("Twilio not configured — reply not sent")

        return {"status": "ok"}
    except Exception as e:
        logger.error("whatsapp webhook error: %s", e)
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/connect")
async def connect_whatsapp():
    return {
        "whatsapp_number": TWILIO_WHATSAPP_NUMBER,
        "instructions": (
            "Save +14155238886 to your contacts and send "
            "\"Join <your-code>\" to connect your AINinja account."
        ),
    }
