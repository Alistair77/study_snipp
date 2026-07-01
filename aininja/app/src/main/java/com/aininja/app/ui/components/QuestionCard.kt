package com.aininja.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.data.model.Question
import com.aininja.app.ui.theme.*

@Composable
fun AnimatedQuestionCard(
    question: Question,
    selectedIndex: Int?,
    showResult: Boolean,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(DarkCard)
            .padding(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(1.5.dp))
                .background(DeepTeal.copy(alpha = 0.3f))
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = question.text,
            style = MaterialTheme.typography.titleLarge,
            color = White
        )

        Spacer(modifier = Modifier.height(24.dp))

        question.options.forEachIndexed { index, option ->
            val isSelected = selectedIndex == index
            val isCorrectAnswer = index == question.correctIndex
            val showCorrect = showResult && isCorrectAnswer
            val showWrong = showResult && isSelected && !isCorrectAnswer

            val bgColor by animateColorAsState(
                targetValue = when {
                    showCorrect -> CorrectGreen.copy(alpha = 0.15f)
                    showWrong -> WrongRed.copy(alpha = 0.15f)
                    isSelected -> DeepTeal.copy(alpha = 0.15f)
                    else -> DarkCardElevated
                },
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "optionBg"
            )

            val borderColor by animateColorAsState(
                targetValue = when {
                    showCorrect -> CorrectGreen
                    showWrong -> WrongRed
                    isSelected -> DeepTeal
                    else -> CardBorder
                },
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "optionBorder"
            )

            val textColor by animateColorAsState(
                targetValue = when {
                    showCorrect -> CorrectGreen
                    showWrong -> WrongRed
                    isSelected -> DeepTeal
                    else -> TextPrimary
                },
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "optionText"
            )

            val optionAlpha by animateFloatAsState(
                targetValue = if (showResult && !isCorrectAnswer && !isSelected) 0.4f else 1f,
                animationSpec = tween(300),
                label = "optionAlpha"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor)
                    .border(
                        width = if (borderColor != CardBorder && showResult) 1.5.dp
                                else if (isSelected && !showResult) 1.5.dp else 1.dp,
                        color = borderColor.copy(alpha = if (showResult || isSelected) 0.5f else 0.3f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(enabled = !showResult) {
                        onOptionSelected(index)
                    }
                    .animateContentSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val prefix = ('A' + index).toString()

                Text(
                    text = prefix,
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor.copy(alpha = optionAlpha),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(28.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor.copy(alpha = optionAlpha)
                )

                Spacer(modifier = Modifier.weight(1f))

                AnimatedVisibility(
                    visible = showCorrect || showWrong,
                    enter = scaleIn(animationSpec = spring(dampingRatio = 0.5f)) + fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = if (showCorrect) "✓" else "✗",
                        color = if (showCorrect) CorrectGreen else WrongRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showResult,
            enter = expandVertically(animationSpec = spring(dampingRatio = 0.5f)) + fadeIn()
        ) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                HorizontalDivider(color = CardBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (selectedIndex == question.correctIndex) "Correct!"
                    else "Incorrect",
                    color = if (selectedIndex == question.correctIndex) CorrectGreen else WrongRed,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun MiniQuestionCard(
    question: Question,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onTap),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(DeepTeal)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Daily Quiz",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepTeal,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = question.text,
                style = MaterialTheme.typography.bodyLarge,
                color = White,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Tap to answer →",
                    style = MaterialTheme.typography.labelMedium,
                    color = DeepTeal
                )
            }
        }
    }
}
