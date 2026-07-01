package com.aininja.app.data.model

data class RoadmapStep(
    val id: String,
    val order: Int,
    val title: String,
    val description: String,
    val skill: String,
    val resources: List<String> = emptyList(),
    val estimatedHours: Int = 0
)

data class RoadmapStage(
    val name: String,
    val color: Long,
    val steps: List<RoadmapStep>
)

data class CareerRoadmap(
    val pathName: String,
    val stages: List<RoadmapStage>
)

val aiMlRoadmap = CareerRoadmap(
    pathName = "AI/ML Engineer",
    stages = listOf(
        RoadmapStage("Fundamentals", 0xFF00BFA6, listOf(
            RoadmapStep("s1_1", 1, "Mathematics for ML", "Linear algebra, calculus, probability, and statistics fundamentals", "Linear Algebra, Calculus, Probability, Statistics", listOf("Khan Academy - Linear Algebra", "3Blue1Brown Neural Networks", "StatQuest Statistics"), 40),
            RoadmapStep("s1_2", 2, "Python for Data Science", "NumPy, Pandas, Matplotlib, and Jupyter notebooks", "Python, NumPy, Pandas, Matplotlib", listOf("Python Data Science Handbook", "Kaggle Learn Python"), 30),
            RoadmapStep("s1_3", 3, "ML Fundamentals", "Supervised and unsupervised learning basics, train/test split, evaluation metrics", "Scikit-learn, ML Basics", listOf("Andrew Ng ML Course", "Hands-On ML Book"), 40),
        )),
        RoadmapStage("Core ML", 0xFF4A90D9, listOf(
            RoadmapStep("s2_1", 4, "Supervised Learning", "Regression, classification, decision trees, SVMs, ensemble methods", "Regression, Classification, Ensembles", listOf("Stanford CS229", "Scikit-learn Documentation"), 50),
            RoadmapStep("s2_2", 5, "Unsupervised Learning", "Clustering, dimensionality reduction, anomaly detection", "K-Means, PCA, t-SNE", listOf("StatQuest K-Means", "Dimensionality Reduction Guide"), 30),
            RoadmapStep("s2_3", 6, "Model Evaluation", "Cross-validation, hyperparameter tuning, bias-variance tradeoff", "Cross-validation, Grid Search", listOf("ML Mastery Evaluation", "Hyperparameter Tuning Guide"), 20),
        )),
        RoadmapStage("Deep Learning", 0xFFFF6B6B, listOf(
            RoadmapStep("s3_1", 7, "Neural Networks", "Perceptrons, activation functions, backpropagation, gradient descent", "TensorFlow/PyTorch, NNs", listOf("Deep Learning Specialization", "Fast.ai Course"), 50),
            RoadmapStep("s3_2", 8, "CNNs & RNNs", "Convolutional networks for vision, recurrent networks for sequences", "CNNs, RNNs, LSTMs", listOf("CS231n CNNs", "CS224n NLP"), 40),
            RoadmapStep("s3_3", 9, "Transformers", "Attention mechanism, BERT, GPT architecture fundamentals", "Attention, Transformers", listOf("Attention Is All You Need", "Hugging Face Course"), 40),
        )),
        RoadmapStage("LLMs & NLP", 0xFFFFB800, listOf(
            RoadmapStep("s4_1", 10, "NLP Fundamentals", "Tokenization, embeddings, sequence models, text classification", "NLP, Tokenization, Embeddings", listOf("Stanford CS224n", "Hugging Face NLP Course"), 30),
            RoadmapStep("s4_2", 11, "Large Language Models", "Pre-training, fine-tuning, RAG, prompt engineering", "LLMs, Fine-tuning, RAG", listOf("LLM Course", "RAG From Scratch"), 50),
            RoadmapStep("s4_3", 12, "Prompt Engineering", "Chain-of-thought, few-shot, structured outputs, tool use", "Prompting, CoT, Tool Use", listOf("Prompting Guide", "OpenAI Best Practices"), 20),
        )),
        RoadmapStage("MLOps", 0xFF00D4AA, listOf(
            RoadmapStep("s5_1", 13, "Model Deployment", "REST APIs, containerization, model serving", "FastAPI, Docker, MLflow", listOf("MLflow Guide", "TF Serving"), 30),
            RoadmapStep("s5_2", 14, "Monitoring & Pipelines", "Model monitoring, drift detection, CI/CD for ML", "Monitoring, CI/CD, Pipelines", listOf("MLOps Course", "Kubeflow Guide"), 30),
        )),
    )
)

val androidRoadmap = CareerRoadmap(
    pathName = "Android",
    stages = listOf(
        RoadmapStage("Kotlin Basics", 0xFF4A90D9, listOf(
            RoadmapStep("a1_1", 1, "Kotlin Fundamentals", "Variables, functions, classes, null safety, coroutines basics", "Kotlin Syntax", listOf("Kotlin Docs", "Kotlin Playground"), 30),
            RoadmapStep("a1_2", 2, "Android Studio & Setup", "Project structure, Gradle, emulator setup, debugging", "Android Studio, Gradle", listOf("Android Studio Guide", "Gradle Docs"), 15),
        )),
        RoadmapStage("Jetpack Compose", 0xFF00BFA6, listOf(
            RoadmapStep("a2_1", 3, "Compose UI", "Composables, layouts, modifiers, state, theming", "Compose, State, Theming", listOf("Compose Documentation", "Compose Basics"), 40),
            RoadmapStep("a2_2", 4, "Navigation & Architecture", "Navigation Compose, MVVM, ViewModels, state management", "Navigation, MVVM, ViewModel", listOf("Navigation Guide", "Architecture Guide"), 30),
        )),
        RoadmapStage("Data & Networking", 0xFFFF6B6B, listOf(
            RoadmapStep("a3_1", 5, "Networking & Serialization", "Retrofit, Ktor, kotlinx.serialization, JSON parsing", "Retrofit, Ktor, JSON", listOf("Retrofit Guide", "Ktor Client"), 25),
            RoadmapStep("a3_2", 6, "Local Storage", "Room database, DataStore, SharedPreferences", "Room, DataStore", listOf("Room Documentation", "DataStore Guide"), 25),
        )),
        RoadmapStage("Production", 0xFFFFB800, listOf(
            RoadmapStep("a4_1", 7, "Testing", "Unit tests, Compose UI tests, MockK, JUnit", "Testing, MockK, JUnit", listOf("Testing Guide", "Compose Testing"), 30),
            RoadmapStep("a4_2", 8, "Play Store", "Signing, bundling, release management, app review", "Play Console, Signing", listOf("Play Store Guide", "Launch Checklist"), 15),
        )),
    )
)

val frontendRoadmap = CareerRoadmap(
    pathName = "Frontend",
    stages = listOf(
        RoadmapStage("Foundations", 0xFFFF6B6B, listOf(
            RoadmapStep("f1_1", 1, "HTML & CSS", "Semantic HTML, flexbox, grid, responsive design, animations", "HTML5, CSS3, Responsive", listOf("MDN Web Docs", "CSS Tricks Guide"), 40),
            RoadmapStep("f1_2", 2, "JavaScript", "ES6+, promises, async/await, closures, prototypes", "JavaScript, ES6+", listOf("You Don't Know JS", "JavaScript.info"), 50),
        )),
        RoadmapStage("Framework", 0xFF4A90D9, listOf(
            RoadmapStep("f2_1", 3, "React", "Components, hooks, state management, routing, Next.js", "React, Hooks, Next.js", listOf("React Docs", "Next.js Learn"), 50),
            RoadmapStep("f2_2", 4, "Styling & UI", "Tailwind CSS, CSS-in-JS, component libraries, design systems", "Tailwind, shadcn/ui", listOf("Tailwind Docs", "shadcn/ui Guide"), 25),
        )),
        RoadmapStage("Advanced", 0xFFFFB800, listOf(
            RoadmapStep("f3_1", 5, "State Management", "Context, Redux/Zustand, React Query, signals", "State Mgmt, React Query", listOf("Zustand Guide", "React Query Docs"), 25),
            RoadmapStep("f3_2", 6, "Performance & Testing", "Lazy loading, code splitting, Vitest, Playwright, Lighthouse", "Performance, Testing", listOf("Web Vitals Guide", "Testing Library"), 25),
        )),
    )
)

val backendRoadmap = CareerRoadmap(
    pathName = "Backend",
    stages = listOf(
        RoadmapStage("Fundamentals", 0xFF00D4AA, listOf(
            RoadmapStep("b1_1", 1, "Programming Language", "Pick a language: Python, Java, Go, or Node.js. Learn OOP, patterns", "Python/Java/Go, OOP", listOf("Language-specific guide", "Design Patterns"), 50),
            RoadmapStep("b1_2", 2, "Databases", "SQL, schema design, indexing, ACID, PostgreSQL/MySQL basics", "SQL, PostgreSQL, Design", listOf("PostgreSQL Tutorial", "Use The Index Luke"), 40),
        )),
        RoadmapStage("API Design", 0xFF4A90D9, listOf(
            RoadmapStep("b2_1", 3, "REST APIs", "HTTP methods, status codes, authentication, versioning, documentation", "REST, HTTP, Auth", listOf("REST API Design", "Swagger/OpenAPI"), 30),
            RoadmapStep("b2_2", 4, "Framework Skills", "FastAPI/Spring Boot/Express — routing, middleware, DI, error handling", "FastAPI/Spring/Express", listOf("Framework-specific docs", "Best Practices"), 35),
        )),
        RoadmapStage("Production", 0xFFFFB800, listOf(
            RoadmapStep("b3_1", 5, "Security & Auth", "JWT, OAuth2, encryption, SQL injection prevention, rate limiting", "JWT, OAuth, Security", listOf("OWASP Top 10", "Auth0 Docs"), 25),
            RoadmapStep("b3_2", 6, "Caching & Scaling", "Redis, CDN, load balancing, horizontal scaling, message queues", "Redis, CDN, Queues", listOf("Redis Guide", "System Design"), 30),
        )),
    )
)

val fullStackRoadmap = CareerRoadmap(
    pathName = "Full Stack",
    stages = listOf(
        RoadmapStage("Frontend", 0xFFFF6B6B, listOf(
            RoadmapStep("fs1_1", 1, "HTML, CSS, JavaScript", "Same foundations as frontend — semantic HTML, responsive CSS, modern JS", "HTML5, CSS3, JS", listOf("MDN Web Docs", "JavaScript.info"), 50),
            RoadmapStep("fs1_2", 2, "React/Next.js", "Components, hooks, SSR/SSG, routing, data fetching", "React, Next.js", listOf("Next.js Docs", "React Tutorial"), 40),
        )),
        RoadmapStage("Backend", 0xFF00D4AA, listOf(
            RoadmapStep("fs2_1", 3, "Node.js & Express", "REST APIs, middleware, error handling, file uploads", "Node.js, Express", listOf("Express Guide", "Node.js Docs"), 30),
            RoadmapStep("fs2_2", 4, "Database & Auth", "PostgreSQL, Prisma/ORMs, JWT authentication, sessions", "PostgreSQL, Prisma, JWT", listOf("Prisma Docs", "NextAuth Guide"), 30),
        )),
        RoadmapStage("Deployment", 0xFFFFB800, listOf(
            RoadmapStep("fs3_1", 5, "DevOps Basics", "Docker, CI/CD, Vercel/Railway/Fly deployment", "Docker, CI/CD, Deploy", listOf("Docker Guide", "Vercel Deploy"), 20),
            RoadmapStep("fs3_2", 6, "Full Stack Project", "Build a complete app from scratch with auth, database, and frontend", "Full Stack Project", listOf("Build a Project", "Open Source Contribution"), 40),
        )),
    )
)

val devopsRoadmap = CareerRoadmap(
    pathName = "DevOps",
    stages = listOf(
        RoadmapStage("Foundations", 0xFF4A90D9, listOf(
            RoadmapStep("d1_1", 1, "Linux & Scripting", "Linux CLI, bash scripting, file systems, process management, permissions", "Linux, Bash", listOf("Linux Journey", "Bash Scripting Guide"), 40),
            RoadmapStep("d1_2", 2, "Version Control", "Git branching, merge strategies, GitHub/GitLab, code review workflows", "Git, GitHub/GitLab", listOf("Git Pro Book", "GitHub Skills"), 20),
        )),
        RoadmapStage("CI/CD & Containers", 0xFF00BFA6, listOf(
            RoadmapStep("d2_1", 3, "CI/CD Pipelines", "GitHub Actions, GitLab CI, Jenkins, build/test/deploy automation", "CI/CD, GitHub Actions", listOf("GitHub Actions Docs", "CI/CD Best Practices"), 30),
            RoadmapStep("d2_2", 4, "Docker", "Containers, Dockerfile, docker-compose, image optimization, registries", "Docker, Containers", listOf("Docker Documentation", "Docker Mastery"), 30),
            RoadmapStep("d2_3", 5, "Kubernetes", "Pods, deployments, services, ingress, helm, kubectl", "Kubernetes, K8s", listOf("K8s Documentation", "K8s The Hard Way"), 50),
        )),
        RoadmapStage("Cloud & Monitoring", 0xFFFFB800, listOf(
            RoadmapStep("d3_1", 6, "Cloud Platforms", "AWS/GCP/Azure — compute, storage, networking, IAM basics", "AWS/GCP/Azure", listOf("Cloud Practitioner Guide", "AWS Docs"), 40),
            RoadmapStep("d3_2", 7, "Monitoring & Observability", "Prometheus, Grafana, logging, alerting, distributed tracing", "Prometheus, Grafana, Tracing", listOf("Prometheus Guide", "Grafana Tutorial"), 30),
        )),
    )
)

val roadmapData = mapOf(
    "AI/ML Engineer" to aiMlRoadmap,
    "Android" to androidRoadmap,
    "Frontend" to frontendRoadmap,
    "Backend" to backendRoadmap,
    "Full Stack" to fullStackRoadmap,
    "DevOps" to devopsRoadmap,
)
