package com.aininja.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Note
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.data.model.Snippet
import com.aininja.app.ui.theme.*

@Composable
fun SnippetCard(
    snippet: Snippet,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 4.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DeepTeal.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (snippet.category) {
                        "Prompting" -> Icons.AutoMirrored.Filled.Chat
                        "Architecture" -> Icons.Default.Build
                        "Engineering" -> Icons.Default.Settings
                        else -> Icons.AutoMirrored.Filled.Note
                    }
                    Icon(
                        icon,
                        contentDescription = snippet.category,
                        tint = DeepTeal,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = snippet.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = White
                    )
                    Text(
                        text = snippet.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepTeal
                    )
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkCardElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (expanded) "▾" else "▸",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium)
                ) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    HorizontalDivider(color = CardBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Tip:",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmAmber,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = snippet.tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepNavy)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = snippet.code,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            ),
                            color = TextPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SnippetList(
    snippets: List<Snippet>,
    modifier: Modifier = Modifier
) {
    var expandedId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        snippets.forEach { snippet ->
            SnippetCard(
                snippet = snippet,
                expanded = expandedId == snippet.id,
                onToggle = {
                    expandedId = if (expandedId == snippet.id) null else snippet.id
                }
            )
        }
    }
}

@Composable
fun MiniSnippetCard(
    snippet: Snippet,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(200.dp)
            .clickable { },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (snippet.category) {
                    "Prompting" -> Icons.AutoMirrored.Filled.Chat
                    "Architecture" -> Icons.Default.Build
                    "Engineering" -> Icons.Default.Settings
                    else -> Icons.AutoMirrored.Filled.Note
                }
                Icon(
                    icon,
                    contentDescription = snippet.category,
                    tint = DeepTeal,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = snippet.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepTeal
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = snippet.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = snippet.tip,
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
