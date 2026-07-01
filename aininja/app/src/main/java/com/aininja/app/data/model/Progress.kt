package com.aininja.app.data.model

data class UserProgress(
    val xp: Int = 0,
    val quizzesCompleted: Int = 0,
    val correctAnswers: Int = 0,
    val streakDays: Int = 0,
    val lastActiveDate: String = "",
    val snippetsViewed: Int = 0,
    val codeLabsCompleted: Int = 0,
    val unlockedAchievements: Set<String> = emptySet()
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val xpReward: Int,
    val condition: (UserProgress) -> Boolean
)

val achievements = listOf(
    Achievement(
        id = "first_quiz",
        title = "First Steps",
        description = "Complete your first quiz",
        icon = "\uD83C\uDF1F",
        xpReward = 50,
        condition = { it.quizzesCompleted >= 1 }
    ),
    Achievement(
        id = "quiz_master",
        title = "Quiz Master",
        description = "Complete 10 quizzes",
        icon = "\uD83C\uDF96",
        xpReward = 200,
        condition = { it.quizzesCompleted >= 10 }
    ),
    Achievement(
        id = "perfect_score",
        title = "Perfect Score",
        description = "Answer 5 questions correctly in a row",
        icon = "\uD83D\uDC4C",
        xpReward = 100,
        condition = { it.correctAnswers >= 5 }
    ),
    Achievement(
        id = "streak_3",
        title = "Coming Back",
        description = "Maintain a 3-day streak",
        icon = "\uD83D\uDD25",
        xpReward = 75,
        condition = { it.streakDays >= 3 }
    ),
    Achievement(
        id = "streak_7",
        title = "Week Warrior",
        description = "Maintain a 7-day streak",
        icon = "\uD83D\uDCC5",
        xpReward = 200,
        condition = { it.streakDays >= 7 }
    ),
    Achievement(
        id = "snippet_collector",
        title = "Snippet Collector",
        description = "View 10 code snippets",
        icon = "\uD83D\uDCCB",
        xpReward = 50,
        condition = { it.snippetsViewed >= 10 }
    ),
    Achievement(
        id = "codelab_complete",
        title = "Lab Rat",
        description = "Complete your first code lab",
        icon = "\uD83D\uDD2C",
        xpReward = 100,
        condition = { it.codeLabsCompleted >= 1 }
    ),
    Achievement(
        id = "roadmap_explorer",
        title = "Pathfinder",
        description = "Explore 3 different career roadmaps",
        icon = "\uD83D\uDEE4",
        xpReward = 100,
        condition = { false }
    ),
    Achievement(
        id = "level_5",
        title = "Rising Star",
        description = "Reach level 5",
        icon = "\u2B50",
        xpReward = 300,
        condition = { xpToLevel(it.xp) >= 5 }
    ),
    Achievement(
        id = "level_10",
        title = "AI Ninja",
        description = "Reach level 10",
        icon = "\uD83E\uDD77",
        xpReward = 500,
        condition = { xpToLevel(it.xp) >= 10 }
    ),
)

fun xpToLevel(xp: Int): Int = (xp / 250) + 1

fun xpForNextLevel(xp: Int): Int {
    val currentLevel = xpToLevel(xp)
    return (currentLevel * 250) - xp
}

fun xpInCurrentLevel(xp: Int): Int {
    val currentLevel = xpToLevel(xp)
    return xp - ((currentLevel - 1) * 250)
}
