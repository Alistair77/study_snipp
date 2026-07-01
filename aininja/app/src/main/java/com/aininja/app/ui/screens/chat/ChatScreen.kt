package com.aininja.app.ui.screens.chat

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.ui.theme.*
import kotlinx.coroutines.delay

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val actions: List<ChatAction> = emptyList()
)

data class ChatAction(
    val label: String,
    val route: String
)

data class SuggestionChip(
    val label: String,
    val emoji: String,
    val input: String
)

private val suggestions = listOf(
    SuggestionChip("Quiz Me", "\uD83D\uDCA1", "Quiz me"),
    SuggestionChip("Courses", "\uD83D\uDCDA", "Show courses"),
    SuggestionChip("Snippets", "\uD83D\uDCCB", "Show snippets"),
    SuggestionChip("Code Lab", "\uD83D\uDD2C", "Analyze code"),
    SuggestionChip("Roadmap", "\uD83D\uDEE4", "Roadmap"),
    SuggestionChip("Help", "\u2753", "Help"),
)

private val hintMessages = listOf(
    "Ask me anything...",
    "Try \"Quiz me\" to test yourself...",
    "Type \"Show courses\" to browse...",
    "Say \"Help\" for options...",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onNavigateToQuiz: () -> Unit,
    onNavigateToCourses: () -> Unit,
    onNavigateToSnippets: () -> Unit,
    onNavigateToCodeLab: () -> Unit,
    onNavigateToRoadmap: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var hintIndex by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    val chipScrollState = rememberScrollState()
    val messages = remember { mutableStateListOf(
        ChatMessage(
            text = "Welcome to AINinja! I'm your AI learning assistant.\n\nTry asking me:\n- \"Quiz me\" — start a quiz\n- \"Show courses\" — browse courses\n- \"Show snippets\" — code snippets\n- \"Analyze code\" — open code lab\n- \"Roadmap\" — view career roadmap",
            isUser = false
        )
    ) }

    val responses = mapOf(
        "quiz" to ChatMessage("Opening the daily quiz!", false, listOf(ChatAction("Start Quiz", "quiz"))),
        "quiz me" to ChatMessage("Let's test your knowledge!", false, listOf(ChatAction("Start Quiz", "quiz"))),
        "courses" to ChatMessage("Here are your available courses!", false, listOf(ChatAction("Browse Courses", "courses"))),
        "show courses" to ChatMessage("Browsing your courses...", false, listOf(ChatAction("Browse Courses", "courses"))),
        "snippets" to ChatMessage("Here are your code snippets!", false, listOf(ChatAction("View Snippets", "snippets"))),
        "show snippets" to ChatMessage("Code snippets coming up!", false, listOf(ChatAction("View Snippets", "snippets"))),
        "code" to ChatMessage("Opening Code Lab! Write or paste your code and I'll analyze it.", false, listOf(ChatAction("Open Code Lab", "codelab"))),
        "analyze code" to ChatMessage("Let's analyze some code!", false, listOf(ChatAction("Open Code Lab", "codelab"))),
        "roadmap" to ChatMessage("Showing your career roadmap!", false, listOf(ChatAction("View Roadmap", "roadmap"))),
        "hello" to ChatMessage("Hey there! How can I help you learn today?", false),
        "hi" to ChatMessage("Hi! Ready to learn something new?", false),
        "help" to ChatMessage("I can help with:\n- Quiz Me — test your knowledge\n- Show Courses — browse learning paths\n- Show Snippets — quick code references\n- Analyze Code — get feedback on code\n- Roadmap — view career roadmaps", false),
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            hintIndex = (hintIndex + 1) % hintMessages.size
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        messages.add(ChatMessage(text, true))
        val reply = handleInput(text, responses)
        messages.add(reply)
        inputText = ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(chipScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { chip ->
                        SuggestionChipItem(
                            chip = chip,
                            onClick = { sendMessage(chip.input) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                messages.forEach { msg ->
                    ChatBubble(
                        message = msg,
                        onAction = { action ->
                            when (action.route) {
                                "quiz" -> onNavigateToQuiz()
                                "courses" -> onNavigateToCourses()
                                "snippets" -> onNavigateToSnippets()
                                "codelab" -> onNavigateToCodeLab()
                                "roadmap" -> onNavigateToRoadmap()
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DarkSurface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            AnimatedContent(
                                targetState = hintIndex,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(500)) togetherWith
                                        fadeOut(animationSpec = tween(500))
                                },
                                label = "hint"
                            ) { index ->
                                Text(
                                    text = hintMessages[index % hintMessages.size],
                                    color = TextTertiary
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepTeal.copy(alpha = 0.5f),
                            unfocusedBorderColor = CardBorder,
                            focusedContainerColor = DarkCard,
                            unfocusedContainerColor = DarkCard,
                            cursorColor = DeepTeal,
                            focusedTextColor = White,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    var sendPressed by remember { mutableStateOf(false) }
                    val sendScale by animateFloatAsState(
                        targetValue = if (sendPressed) 0.9f else 1f,
                        animationSpec = spring(stiffness = 800f, dampingRatio = 0.6f),
                        label = "sendScale"
                    )
                    Button(
                        onClick = {
                            sendPressed = true
                        },
                        modifier = Modifier.scale(sendScale),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepTeal
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp)
                    ) {
                        Text("\u2192", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        LaunchedEffect(sendPressed) {
                            if (sendPressed) {
                                delay(60)
                                sendPressed = false
                                sendMessage(inputText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionChipItem(
    chip: SuggestionChip,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val chipScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 800f, dampingRatio = 0.6f),
        label = "chipScale"
    )

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .scale(chipScale)
            .clickable {
                pressed = true
            },
        color = DeepTeal.copy(alpha = 0.12f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = chip.emoji, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = chip.label,
                color = DeepTeal,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        LaunchedEffect(pressed) {
            if (pressed) {
                delay(60)
                pressed = false
                onClick()
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    onAction: (ChatAction) -> Unit
) {
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible.value = true
    }

    AnimatedVisibility(
        visible = visible.value,
        enter = fadeIn(animationSpec = tween(300)) + slideInVertically(
            animationSpec = tween(300),
            initialOffsetY = { it / 2 }
        ),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
        ) {
        val bubbleShape = RoundedCornerShape(
            topStart = 20.dp, topEnd = 20.dp,
            bottomStart = if (message.isUser) 20.dp else 4.dp,
            bottomEnd = if (message.isUser) 4.dp else 20.dp
        )
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .then(
                    if (message.isUser) {
                        Modifier.background(
                            brush = Brush.linearGradient(
                                colors = listOf(DeepTeal, DeepTealDark)
                            ),
                            shape = bubbleShape
                        )
                    } else {
                        Modifier
                            .clip(bubbleShape)
                            .background(DarkCard)
                    }
                )
                .padding(16.dp)
        ) {
            Text(
                text = message.text,
                color = if (message.isUser) White else TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 24.sp
            )
        }

        if (message.actions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                message.actions.forEach { action ->
                    var actPressed by remember { mutableStateOf(false) }
                    val actScale by animateFloatAsState(
                        targetValue = if (actPressed) 0.95f else 1f,
                        animationSpec = spring(stiffness = 800f),
                        label = "actScale"
                    )
                    Button(
                        onClick = { actPressed = true },
                        modifier = Modifier.scale(actScale),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepTeal.copy(alpha = 0.15f)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = action.label,
                            color = DeepTeal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        LaunchedEffect(actPressed) {
                            if (actPressed) {
                                delay(60)
                                actPressed = false
                                onAction(action)
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

private fun handleInput(input: String, responses: Map<String, ChatMessage>): ChatMessage {
    val lower = input.lowercase().trim()
    for ((key, response) in responses) {
        if (lower.contains(key)) {
            return response
        }
    }
    return ChatMessage(
        text = "I understand you're interested in \"$input\"! Here's what I can help with:\n- Quiz Me — test your knowledge\n- Show Courses — browse learning paths\n- Show Snippets — code references\n- Analyze Code — get code feedback\n- Roadmap — career roadmaps\n\nOr type \"help\" for more options.",
        isUser = false
    )
}
