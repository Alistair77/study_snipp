package com.aininja.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.aininja.app.ui.screens.auth.LoginScreen
import com.aininja.app.ui.screens.auth.OTPScreen
import com.aininja.app.ui.screens.auth.ProfileEntryScreen
import com.aininja.app.ui.screens.chat.ChatScreen
import com.aininja.app.ui.screens.codelab.CodeLabScreen
import com.aininja.app.ui.screens.documents.DocumentsScreen
import com.aininja.app.ui.screens.documents.NoteEditorScreen
import com.aininja.app.ui.screens.whatsapp.WhatsAppScreen
import com.aininja.app.ui.screens.settings.SettingsScreen
import com.aininja.app.ui.screens.courses.CoursesScreen
import com.aininja.app.ui.screens.courses.CoursesViewModel
import com.aininja.app.ui.screens.home.HomeScreen
import com.aininja.app.ui.screens.home.HomeViewModel
import com.aininja.app.ui.screens.learn.LearnScreen
import com.aininja.app.ui.screens.profile.ProfileTabScreen
import com.aininja.app.ui.screens.quiz.QuizScreen
import com.aininja.app.ui.screens.quiz.QuizViewModel
import com.aininja.app.ui.screens.roadmap.RoadmapDetailScreen
import com.aininja.app.ui.screens.roadmap.RoadmapTabScreen
import com.aininja.app.ui.screens.snippets.SnippetsScreen
import com.aininja.app.ui.screens.snippets.SnippetsViewModel
import com.aininja.app.ui.theme.DeepNavy

object Routes {
    const val LOGIN = "login"
    const val OTP = "otp"
    const val PROFILE_ENTRY = "profile_entry"

    const val HOME = "home"
    const val ROADMAP = "roadmap"
    const val CHAT = "chat"
    const val LEARN = "learn"
    const val PROFILE = "profile"

    const val COURSES = "courses"
    const val QUIZ = "quiz/{moduleId}"
    const val QUIZ_DAILY = "quiz_daily"
    const val SNIPPETS = "snippets"
    const val CODE_LAB = "code_lab"
    const val DOCUMENTS = "documents"
    const val NOTE_EDITOR = "note_editor"
    const val WHATSAPP = "whatsapp"
    const val SETTINGS = "settings"
    const val ROADMAP_DETAIL = "roadmap_detail/{pathName}"

    fun quiz(moduleId: String) = "quiz/$moduleId"
    fun roadmapDetail(pathName: String) = "roadmap_detail/$pathName"
}

@Composable
fun AINinjaNavGraph(
    navController: NavHostController
) {
    val homeViewModel: HomeViewModel = viewModel()
    val coursesViewModel: CoursesViewModel = viewModel()
    val quizViewModel: QuizViewModel = viewModel()
    val snippetsViewModel: SnippetsViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val detailRoutes = listOf(
        Routes.COURSES, Routes.QUIZ_DAILY, Routes.SNIPPETS, Routes.CODE_LAB,
        Routes.DOCUMENTS, Routes.NOTE_EDITOR, Routes.WHATSAPP, Routes.SETTINGS
    )
    val tabRoutes = BottomTab.tabs.map { it.route }
    val isAuthRoute = currentRoute in listOf(Routes.LOGIN, Routes.OTP, Routes.PROFILE_ENTRY)
    val showBottomBar = currentRoute in tabRoutes || currentRoute in detailRoutes

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar && !isAuthRoute,
                enter = slideInVertically {
                    it
                },
                exit = slideOutVertically {
                    it
                }
            ) {
                BottomNavBar(
                    currentRoute = currentRoute ?: "",
                    onTabSelected = { tab ->
                        if (currentRoute != tab.route) {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        },
        containerColor = DeepNavy
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding),
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { it / 4 },
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -it / 4 },
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it / 4 },
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it / 4 },
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            }
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    onNavigateToOtp = {
                        navController.navigate(Routes.OTP)
                    }
                )
            }

            composable(Routes.OTP) {
                OTPScreen(
                    onVerified = {
                        navController.navigate(Routes.PROFILE_ENTRY) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE_ENTRY) {
                ProfileEntryScreen(
                    onComplete = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.PROFILE_ENTRY) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    onNavigateToQuiz = {
                        navController.navigate(Routes.QUIZ_DAILY)
                    },
                    onNavigateToCourses = {
                        navController.navigate(Routes.COURSES)
                    },
                    onNavigateToSnippets = {
                        navController.navigate(Routes.SNIPPETS)
                    },
                    onNavigateToCodeLab = {
                        navController.navigate(Routes.CODE_LAB)
                    },
                    onNavigateToRoadmap = {
                        navController.navigate(Routes.ROADMAP) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    viewModel = homeViewModel
                )
            }

            composable(Routes.ROADMAP) {
                RoadmapTabScreen(
                    onPathSelected = { pathName ->
                        navController.navigate(Routes.roadmapDetail(pathName))
                    }
                )
            }

            composable(Routes.CHAT) {
                ChatScreen(
                    onNavigateToQuiz = {
                        navController.navigate(Routes.QUIZ_DAILY)
                    },
                    onNavigateToCourses = {
                        navController.navigate(Routes.COURSES)
                    },
                    onNavigateToSnippets = {
                        navController.navigate(Routes.SNIPPETS)
                    },
                    onNavigateToCodeLab = {
                        navController.navigate(Routes.CODE_LAB)
                    },
                    onNavigateToRoadmap = {
                        navController.navigate(Routes.ROADMAP)
                    }
                )
            }

            composable(Routes.LEARN) {
                LearnScreen(
                    onNavigateToCourses = {
                        navController.navigate(Routes.COURSES)
                    },
                    onNavigateToSnippets = {
                        navController.navigate(Routes.SNIPPETS)
                    },
                    onNavigateToCodeLab = {
                        navController.navigate(Routes.CODE_LAB)
                    }
                )
            }

            composable(Routes.PROFILE) {
                ProfileTabScreen(
                    onNavigateToDocuments = {
                        navController.navigate(Routes.DOCUMENTS)
                    },
                    onNavigateToWhatsApp = {
                        navController.navigate(Routes.WHATSAPP)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Routes.SETTINGS)
                    }
                )
            }

            composable(Routes.COURSES) {
                CoursesScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToQuiz = { moduleId ->
                        navController.navigate(Routes.quiz(moduleId))
                    },
                    onNavigateToSnippets = {
                        navController.navigate(Routes.SNIPPETS)
                    },
                    viewModel = coursesViewModel
                )
            }

            composable(
                route = Routes.QUIZ,
                arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
            ) { backStackEntry ->
                val moduleId = backStackEntry.arguments?.getString("moduleId")
                QuizScreen(
                    onNavigateBack = { navController.popBackStack() },
                    moduleId = moduleId,
                    viewModel = quizViewModel
                )
            }

            composable(Routes.QUIZ_DAILY) {
                QuizScreen(
                    onNavigateBack = { navController.popBackStack() },
                    moduleId = null,
                    viewModel = quizViewModel
                )
            }

            composable(Routes.SNIPPETS) {
                SnippetsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = snippetsViewModel
                )
            }

            composable(Routes.CODE_LAB) {
                CodeLabScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DOCUMENTS) {
                DocumentsScreen(
                    onBack = { navController.popBackStack() },
                    onNewNote = { navController.navigate(Routes.NOTE_EDITOR) }
                )
            }

            composable(Routes.NOTE_EDITOR) {
                NoteEditorScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(Routes.WHATSAPP) {
                WhatsAppScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onLogout = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    onDeleteAccount = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Routes.ROADMAP_DETAIL,
                arguments = listOf(navArgument("pathName") { type = NavType.StringType })
            ) { backStackEntry ->
                val pathName = backStackEntry.arguments?.getString("pathName") ?: "AI/ML Engineer"
                RoadmapDetailScreen(
                    pathName = pathName,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
