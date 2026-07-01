-- AINinja Schema - paste this into https://supabase.com/dashboard/project/hfedmvhxvegulzlhhqjp/sql/new

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE UNIQUE,
    name TEXT NOT NULL,
    age INTEGER, study_interests TEXT[] DEFAULT '{}',
    extras TEXT, created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS courses (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL, description TEXT, icon TEXT DEFAULT '🤖',
    color BIGINT DEFAULT 4284357631
);

CREATE TABLE IF NOT EXISTS modules (
    id TEXT PRIMARY KEY,
    course_id TEXT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title TEXT NOT NULL, description TEXT, sort_order INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS snippets (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL, code TEXT NOT NULL, tip TEXT, category TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS questions (
    id TEXT PRIMARY KEY,
    module_id TEXT NOT NULL REFERENCES modules(id) ON DELETE CASCADE,
    text TEXT NOT NULL, options TEXT[] NOT NULL DEFAULT '{}',
    correct_index INTEGER NOT NULL, explanation TEXT,
    snippet_id TEXT REFERENCES snippets(id), sort_order INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS code_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    code TEXT NOT NULL, language TEXT NOT NULL DEFAULT 'python',
    feedback JSONB, created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS user_progress (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    module_id TEXT REFERENCES modules(id) ON DELETE CASCADE,
    question_id TEXT REFERENCES questions(id) ON DELETE CASCADE,
    answered_correctly BOOLEAN
);

CREATE INDEX IF NOT EXISTS idx_profiles_user_id ON profiles(user_id);
CREATE INDEX IF NOT EXISTS idx_modules_course_id ON modules(course_id);

ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE courses ENABLE ROW LEVEL SECURITY;
ALTER TABLE modules ENABLE ROW LEVEL SECURITY;
ALTER TABLE questions ENABLE ROW LEVEL SECURITY;
ALTER TABLE snippets ENABLE ROW LEVEL SECURITY;
ALTER TABLE code_submissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_progress ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Profiles owner" ON profiles FOR ALL USING (auth.uid() = user_id);
CREATE POLICY "Courses public" ON courses FOR SELECT USING (true);
CREATE POLICY "Modules public" ON modules FOR SELECT USING (true);
CREATE POLICY "Questions public" ON questions FOR SELECT USING (true);
CREATE POLICY "Snippets public" ON snippets FOR SELECT USING (true);
CREATE POLICY "Code owner" ON code_submissions FOR ALL USING (auth.uid() = user_id);
CREATE POLICY "Progress owner" ON user_progress FOR ALL USING (auth.uid() = user_id);

INSERT INTO courses (id, title, description, icon, color) VALUES ('c1', 'AI Engineer Mastery', 'Complete path from prompt basics to production AI systems', '🤖', 4284357631) ON CONFLICT (id) DO NOTHING;

INSERT INTO snippets (id, title, code, tip, category) VALUES
('s1', 'System Prompt Design', 'You are an expert AI assistant.\nFocus on being concise and accurate.\nUse chain-of-thought for complex tasks.', 'Always start with a clear system prompt.', 'Prompting'),
('s2', 'Context Window Management', 'def manage_context(messages, max_tokens=4096):\n    total = sum(len(m["content"]) for m in messages)\n    while total > max_tokens:\n        messages.pop(1)\n    return messages', 'Drop old context strategically.', 'Engineering'),
('s3', 'Chain-of-Thought Prompting', 'Q: 15 * 27?\nA: 15*20=300, 15*7=105, 300+105=405', 'Force step-by-step reasoning.', 'Prompting'),
('s4', 'RAG Pattern', 'def rag_query(query, docs):\n    relevant = search_similar(query, docs)\n    context = "\n".join(relevant)\n    return llm.generate(f"Context:{context}\\nQ:{query}")', 'Ground responses in real data.', 'Architecture'),
('s5', 'Function Calling', '{"name":"get_weather","parameters":{"location":{"type":"string"}}}', 'Define clear JSON schemas.', 'Engineering'),
('s6', 'Embeddings for Search', 'model = SentenceTransformer("all-MiniLM-L6-v2")\nresults = cosine_similarity(model.encode(query), doc_vecs)', 'Use cosine similarity for semantic search.', 'Architecture'),
('s7', 'Temperature Tuning', '# Creative: temp=0.9\n# Factual: temp=0.1\n# Balanced: temp=0.5', 'Low temp for precision, high for creativity.', 'Engineering'),
('s8', 'Tool-Use Pattern', 'tools=[{"type":"function","function":{"name":"search_db"}}]', 'Let AI interact with external systems.', 'Architecture'),
('s9', 'Few-Shot Examples', 'Input: "Capital of France?" Output: "Paris"\nInput: "Capital of Japan?" Output: "Tokyo"', '2-3 examples are enough.', 'Prompting'),
('s10', 'Streaming Responses', 'for chunk in client.chat(stream=True):\n    if chunk.choices[0].delta.content:\n        print(chunk.choices[0].delta.content, end="")', 'Streaming reduces perceived latency.', 'Engineering')
ON CONFLICT (id) DO NOTHING;

INSERT INTO modules (id, course_id, title, description, sort_order) VALUES
('m1', 'c1', 'Prompt Engineering Fundamentals', 'Master effective prompts', 1),
('m2', 'c1', 'AI Architecture Patterns', 'RAG, embeddings, tool-use', 2),
('m3', 'c1', 'Production Engineering', 'Context, streaming, temperature', 3)
ON CONFLICT (id) DO NOTHING;

INSERT INTO questions (id, module_id, text, options, correct_index, explanation, snippet_id) VALUES
('q1', 'm1', 'What does RAG stand for?', ARRAY['Retrieval-Augmented Generation','Random Access Generation','Recursive Attention Graph','Rapid API Gateway'], 0, 'RAG combines retrieval with generation.', 's4'),
('q2', 'm1', 'Purpose of a system prompt?', ARRAY['Set API key','Define AI role/behavior','Set output format','Reduce tokens'], 1, 'Defines persona and constraints.', 's1'),
('q3', 'm1', 'Which technique forces step-by-step reasoning?', ARRAY['Temperature scaling','Chain-of-thought','Context windowing','Token sampling'], 1, 'Chain-of-thought improves complex reasoning.', 's3'),
('q4', 'm1', 'How many few-shot examples recommended?', ARRAY['0-1','2-3 high-quality','10-15','As many as possible'], 1, '2-3 examples demonstrate the pattern.', 's9'),
('q5', 'm2', 'Purpose of function calling in LLMs?', ARRAY['Call internal functions','Interact with external APIs','Improve training','Reduce latency'], 1, 'Enables API calls and database lookups.', 's5'),
('q6', 'm2', 'How do embeddings enable semantic search?', ARRAY['Encrypt documents','Convert text to vectors, measure cosine similarity','Exact keyword matches','Rank by length'], 1, 'Vector cosine similarity finds related content.', 's6'),
('q7', 'm2', 'Key benefit of Tool-Use pattern?', ARRAY['Makes AI faster','Interacts with real-world systems','Reduces complexity','Eliminates prompts'], 1, 'Enables querying databases and calling APIs.', 's8'),
('q8', 'm3', 'Best temperature for factual QA?', ARRAY['0.9-1.0','0.5-0.7','0.0-0.3','No effect'], 2, 'Low temperature = more deterministic.', 's7'),
('q9', 'm3', 'Best strategy near context limit?', ARRAY['Buy more tokens','Drop oldest least-relevant','Randomly remove','Start new session'], 1, 'Strategically drop low-value context.', 's2'),
('q10', 'm3', 'Why use streaming?', ARRAY['Reduce costs','Improve quality','Reduce perceived latency','Enable function calling'], 2, 'Streaming makes the app feel faster.', 's10')
ON CONFLICT (id) DO NOTHING;
