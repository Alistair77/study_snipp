from models.content import CodeFeedback


def analyze_code(code: str, language: str) -> list[CodeFeedback]:
    feedback: list[CodeFeedback] = []
    lines = code.split("\n")

    feedback.append(CodeFeedback(
        type="success",
        message=f"Code submitted successfully ({len(lines)} lines)"
    ))

    for i, line in enumerate(lines):
        line_num = i + 1
        trimmed = line.strip()

        if not trimmed or trimmed.startswith(("//", "#", "/*", "*")):
            continue

        if len(trimmed) > 120:
            feedback.append(CodeFeedback(
                type="warning",
                message="Line exceeds 120 characters - consider breaking it up",
                line=line_num
            ))

    if any("TODO" in line.upper() or "FIXME" in line.upper() for line in lines):
        feedback.append(CodeFeedback(
            type="warning",
            message="Unresolved TODO/FIXME found",
            line=next(
                i + 1 for i, line in enumerate(lines)
                if "TODO" in line.upper() or "FIXME" in line.upper()
            )
        ))

    open_brackets = sum(code.count(c) for c in "{[(")
    close_brackets = sum(code.count(c) for c in "}])")
    if open_brackets != close_brackets:
        feedback.append(CodeFeedback(
            type="error",
            message=f"Mismatched brackets: {open_brackets} opening, {close_brackets} closing"
        ))

    if language == "Python":
        if "print(" in code and "import logging" not in code:
            feedback.append(CodeFeedback(
                type="info",
                message="Consider using logging instead of print() for production code"
            ))

        if "try:" in code and "except:" in code and "Exception" not in code:
            feedback.append(CodeFeedback(
                type="warning",
                message="Bare except: catches all exceptions - specify Exception type"
            ))

    if len(feedback) == 1:
        feedback.append(CodeFeedback(
            type="success",
            message="No obvious issues found - code looks clean!"
        ))

    return feedback
