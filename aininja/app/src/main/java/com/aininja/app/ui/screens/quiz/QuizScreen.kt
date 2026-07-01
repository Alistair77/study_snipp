package com.aininja.app.ui.screens.quiz

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.ui.components.*
import com.aininja.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    onNavigateBack: () -> Unit,
    moduleId: String? = null,
    viewModel: QuizViewModel
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(moduleId) {
        viewModel.startQuiz(moduleId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        TopAppBar(
            title = {
                Text("Quiz", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = White)
            },
            navigationIcon = {
                TextButton(onClick = onNavigateBack) {
                    Text("← Exit", color = DeepTeal)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            if (state.isFinished) {
                FinishScreen(
                    score = state.score,
                    total = state.questions.size,
                    onRestart = { viewModel.restart() },
                    onNavigateBack = onNavigateBack
                )
            } else if (state.questions.isNotEmpty()) {
                AnimatedProgressBar(
                    current = state.currentIndex + 1,
                    total = state.questions.size
                )

                Spacer(modifier = Modifier.height(20.dp))

                key(state.currentIndex) {
                    AnimatedQuestionCard(
                        question = state.questions[state.currentIndex],
                        selectedIndex = state.selectedAnswer,
                        showResult = state.showResult,
                        onOptionSelected = { viewModel.selectAnswer(it) }
                    )
                }

                AnimatedVisibility(
                    visible = state.showResult && state.currentSnippet != null,
                    enter = expandVertically(
                        animationSpec = spring(dampingRatio = 0.7f)
                    ) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    state.currentSnippet?.let { snippet ->
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "Pro Tip",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = WarmAmber
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SnippetCard(
                                snippet = snippet,
                                expanded = true,
                                onToggle = {}
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                AnimatedVisibility(
                    visible = state.showResult,
                    enter = fadeIn() + expandVertically(animationSpec = spring())
                ) {
                    Button(
                        onClick = { viewModel.nextQuestion() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepTeal
                        )
                    ) {
                        Text(
                            text = if (state.currentIndex < state.questions.size - 1)
                                "Next Question →" else "See Results",
                            fontWeight = FontWeight.SemiBold,
                            color = White,
                            fontSize = MaterialTheme.typography.titleMedium.fontSize
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun FinishScreen(
    score: Int,
    total: Int,
    onRestart: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val percentage = if (total > 0) (score.toFloat() / total * 100).toInt() else 0

    val animatedScore by animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow),
        label = "score"
    )
    val animatedTotal by animateFloatAsState(
        targetValue = total.toFloat(),
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow),
        label = "total"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(70.dp))
                .background(
                    brush = Brush.sweepGradient(
                        colors = when {
                            percentage >= 80 -> listOf(CorrectGreen, ElectricBlue, CorrectGreen, DeepTeal)
                            percentage >= 50 -> listOf(WarmAmber, Coral, WarmAmber, DeepTeal)
                            else -> listOf(WrongRed, Coral, WrongRed, DeepTeal)
                        }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${animatedScore.toInt()}",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
                Text(
                    text = "/ ${animatedTotal.toInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = when {
                percentage >= 80 -> "Excellent!"
                percentage >= 50 -> "Good effort!"
                else -> "Keep practicing!"
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "You scored $percentage% correctly",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = CorrectGreen
                    )
                    Text(
                        text = "Correct",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextTertiary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${total - score}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = WrongRed
                    )
                    Text(
                        text = "Wrong",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextTertiary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$total",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepTeal
                    )
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextTertiary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepTeal)
        ) {
            Text("Try Again", fontWeight = FontWeight.SemiBold, color = White)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onNavigateBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepTeal)
        ) {
            Text(text = "Back to Home", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
