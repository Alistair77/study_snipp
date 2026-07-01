package com.aininja.app.data.repository

import com.aininja.app.data.model.*

object CourseRepository {

    private val snippets = listOf(
        Snippet(
            id = "s1",
            title = "System Prompt Design",
            code = """You are an expert AI assistant.
Focus on being concise and accurate.
Use chain-of-thought for complex tasks.""",
            tip = "Always start with a clear system prompt that defines the AI's role, tone, and constraints.",
            category = "Prompting"
        ),
        Snippet(
            id = "s2",
            title = "Context Window Management",
            code = """def manage_context(messages, max_tokens=4096):
    total = sum(len(m['content']) for m in messages)
    while total > max_tokens:
        messages.pop(1)
        total = sum(len(m['content']) for m in messages)
    return messages""",
            tip = "Keep the most recent and relevant messages. Drop old context strategically to stay within limits.",
            category = "Engineering"
        ),
        Snippet(
            id = "s3",
            title = "Chain-of-Thought Prompting",
            code = """Q: What is 15 * 27?
A: Let me work through this.
15 * 20 = 300
15 * 7 = 105
300 + 105 = 405
The answer is 405.""",
            tip = "Force the model to reason step-by-step before answering. Improves accuracy on complex tasks significantly.",
            category = "Prompting"
        ),
        Snippet(
            id = "s4",
            title = "RAG Pattern",
            code = """def rag_query(query, docs):
    relevant = search_similar(query, docs)
    context = "\n".join(relevant)
    prompt = f"Context:\n{context}\n\nQ: {query}"
    return llm.generate(prompt)""",
            tip = "Retrieval-Augmented Generation grounds responses in real data. Always cite sources from retrieved docs.",
            category = "Architecture"
        ),
        Snippet(
            id = "s5",
            title = "Function Calling",
            code = """{
  "name": "get_weather",
  "description": "Get weather for a location",
  "parameters": {
    "type": "object",
    "properties": {
      "location": {"type": "string"}
    }
  }
}""",
            tip = "Define clear JSON schemas for function calls. Use enums and descriptions to guide the model's choices.",
            category = "Engineering"
        ),
        Snippet(
            id = "s6",
            title = "Embeddings for Search",
            code = """from sentence_transformers import SentenceTransformer
model = SentenceTransformer('all-MiniLM-L6-v2')
query_vec = model.encode("What is RAG?")
results = cosine_similarity(query_vec, doc_vectors)""",
            tip = "Embeddings convert text to vectors. Cosine similarity finds the closest matches for semantic search.",
            category = "Architecture"
        ),
        Snippet(
            id = "s7",
            title = "Temperature Tuning",
            code = """# Creative tasks
response = client.chat(temperature=0.9)

# Factual tasks  
response = client.chat(temperature=0.1)

# Balanced
response = client.chat(temperature=0.5)""",
            tip = "Low temperature (0.0-0.3) for factual precision. High temperature (0.7-1.0) for creative variety.",
            category = "Engineering"
        ),
        Snippet(
            id = "s8",
            title = "Tool-Use Pattern",
            code = """tools = [
    {
        "type": "function",
        "function": {
            "name": "search_db",
            "parameters": {"query": {"type": "string"}}
        }
    }
]
response = client.chat(tools=tools)""",
            tip = "Tools let the AI interact with the real world. Define tools as functions the model can call when needed.",
            category = "Architecture"
        ),
        Snippet(
            id = "s9",
            title = "Few-Shot Examples",
            code = """Examples:
Input: "What's the capital of France?"
Output: "Paris"

Input: "What's the capital of Japan?"
Output: "Tokyo"

Now answer: "What's the capital of Brazil?"""",
            tip = "Provide 2-3 high-quality examples that demonstrate the exact pattern you want the model to follow.",
            category = "Prompting"
        ),
        Snippet(
            id = "s10",
            title = "Streaming Responses",
            code = """stream = client.chat(
    messages=[{"role": "user", "content": "Tell me a story"}],
    stream=True
)
for chunk in stream:
    if chunk.choices[0].delta.content:
        print(chunk.choices[0].delta.content, end="")""",
            tip = "Streaming gives real-time output. Always use it for chat interfaces to reduce perceived latency.",
            category = "Engineering"
        ),
    )

    private val questions = listOf(
        Question(
            id = "q1",
            text = "What does RAG stand for in AI engineering?",
            options = listOf(
                "Retrieval-Augmented Generation",
                "Random Access Generation",
                "Recursive Attention Graph",
                "Rapid API Gateway"
            ),
            correctIndex = 0,
            explanation = "RAG combines retrieval of relevant documents with text generation to produce grounded, accurate responses.",
            snippet = snippets.first { it.id == "s4" }
        ),
        Question(
            id = "q2",
            text = "What temperature setting is best for factual question-answering?",
            options = listOf(
                "0.9 - 1.0",
                "0.5 - 0.7",
                "0.0 - 0.3",
                "Temperature doesn't affect factual accuracy"
            ),
            correctIndex = 2,
            explanation = "Low temperature (0.0-0.3) makes the model more deterministic and precise, ideal for factual tasks.",
            snippet = snippets.first { it.id == "s7" }
        ),
        Question(
            id = "q3",
            text = "What is the main purpose of a system prompt?",
            options = listOf(
                "To set the API key",
                "To define the AI's role, tone, and behavior constraints",
                "To specify the output format only",
                "To reduce token usage"
            ),
            correctIndex = 1,
            explanation = "A system prompt establishes the AI's persona, constraints, and operating guidelines for consistent responses.",
            snippet = snippets.first { it.id == "s1" }
        ),
        Question(
            id = "q4",
            text = "Which technique improves accuracy by forcing step-by-step reasoning?",
            options = listOf(
                "Temperature scaling",
                "Chain-of-thought prompting",
                "Context windowing",
                "Token sampling"
            ),
            correctIndex = 1,
            explanation = "Chain-of-thought prompting makes the model reason step-by-step before answering, dramatically improving complex reasoning.",
            snippet = snippets.first { it.id == "s3" }
        ),
        Question(
            id = "q5",
            text = "What's the best strategy when approaching the context window limit?",
            options = listOf(
                "Buy more tokens",
                "Drop oldest least-relevant messages first",
                "Randomly remove messages",
                "Start a new session"
            ),
            correctIndex = 1,
            explanation = "Strategically removing old/low-value context preserves the most relevant information within token limits.",
            snippet = snippets.first { it.id == "s2" }
        ),
        Question(
            id = "q6",
            text = "What is the purpose of function calling in LLMs?",
            options = listOf(
                "To call functions within the model's code",
                "To let the model interact with external APIs and tools",
                "To improve model training speed",
                "To reduce latency"
            ),
            correctIndex = 1,
            explanation = "Function calling allows the model to request actions like database lookups or API calls, extending its capabilities.",
            snippet = snippets.first { it.id == "s5" }
        ),
        Question(
            id = "q7",
            text = "How do embeddings enable semantic search?",
            options = listOf(
                "By encrypting documents",
                "By converting text to vectors and measuring cosine similarity",
                "By creating exact keyword matches",
                "By ranking documents by length"
            ),
            correctIndex = 1,
            explanation = "Embeddings map text to vector space. Cosine similarity between vectors finds semantically related content.",
            snippet = snippets.first { it.id == "s6" }
        ),
        Question(
            id = "q8",
            text = "How many few-shot examples are typically recommended?",
            options = listOf(
                "0-1 examples",
                "2-3 high-quality examples",
                "10-15 examples",
                "As many as possible"
            ),
            correctIndex = 1,
            explanation = "2-3 well-chosen examples are usually sufficient to demonstrate the pattern without overwhelming the context.",
            snippet = snippets.first { it.id == "s9" }
        ),
        Question(
            id = "q9",
            text = "Why use streaming in LLM chat applications?",
            options = listOf(
                "It reduces API costs",
                "It improves answer quality",
                "It reduces perceived latency and improves user experience",
                "It enables function calling"
            ),
            correctIndex = 2,
            explanation = "Streaming shows output as it's generated, making the app feel faster and more responsive to users.",
            snippet = snippets.first { it.id == "s10" }
        ),
        Question(
            id = "q10",
            text = "What's the key benefit of the Tool-Use pattern in AI systems?",
            options = listOf(
                "It makes the AI faster",
                "It lets the AI interact with real-world systems and data",
                "It reduces code complexity",
                "It eliminates the need for prompts"
            ),
            correctIndex = 1,
            explanation = "Tool-Use (function calling) enables AI to query databases, call APIs, and take real actions in the world.",
            snippet = snippets.first { it.id == "s8" }
        ),
    )

    private val modules = listOf(
        Module(
            id = "m1",
            title = "Prompt Engineering Fundamentals",
            description = "Master the art of crafting effective prompts for any LLM",
            questions = questions.filter { it.id in listOf("q1", "q3", "q4", "q9") },
            snippets = snippets.filter { it.category == "Prompting" }
        ),
        Module(
            id = "m2",
            title = "AI Architecture Patterns",
            description = "Learn RAG, embeddings, and tool-use architecture patterns",
            questions = questions.filter { it.id in listOf("q1", "q6", "q7", "q10") },
            snippets = snippets.filter { it.category == "Architecture" }
        ),
        Module(
            id = "m3",
            title = "Production Engineering",
            description = "Optimize context, streaming, and temperature for real apps",
            questions = questions.filter { it.id in listOf("q2", "q5", "q7", "q9") },
            snippets = snippets.filter { it.category == "Engineering" }
        ),
    )

    private val courses = listOf(
        Course(
            id = "c1",
            title = "AI Engineer Mastery",
            description = "Complete path from prompt basics to production AI systems",
            icon = "🤖",
            color = 0xFF6C63FF,
            modules = modules
        ),
    )

    fun getCourses(): List<Course> = courses

    fun getCourse(id: String): Course? = courses.find { it.id == id }

    fun getAllQuestions(): List<Question> = questions

    fun getAllSnippets(): List<Snippet> = snippets

    fun getSnippetsByCategory(category: String): List<Snippet> =
        snippets.filter { it.category == category }

    fun getCategories(): List<String> = snippets.map { it.category }.distinct()

    fun getTodaySession(): Session = Session(
        title = "AI Engineering Daily",
        subtitle = "Master prompt engineering & architecture",
        todayQuestion = questions.first(),
        todaySnippets = snippets.take(3),
        courseId = "c1"
    )
}
