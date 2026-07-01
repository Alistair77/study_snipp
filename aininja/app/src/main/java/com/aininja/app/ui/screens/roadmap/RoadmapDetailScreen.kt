package com.aininja.app.ui.screens.roadmap

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.data.model.CareerRoadmap
import com.aininja.app.data.model.RoadmapStage
import com.aininja.app.data.model.RoadmapStep
import com.aininja.app.data.model.roadmapData
import com.aininja.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapDetailScreen(
    pathName: String,
    onBack: () -> Unit
) {
    val roadmap = roadmapData[pathName]
    if (roadmap == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(DeepNavy),
            contentAlignment = Alignment.Center
        ) {
            Text("Roadmap not found", color = TextSecondary)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = roadmap.pathName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                    Text(
                        text = "${roadmap.stages.size} stages",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                }
            },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text("← Back", color = DeepTeal)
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
            roadmap.stages.forEachIndexed { stageIndex, stage ->
                StageSection(
                    stage = stage,
                    stageIndex = stageIndex,
                    isLast = stageIndex == roadmap.stages.lastIndex
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StageSection(
    stage: RoadmapStage,
    stageIndex: Int,
    isLast: Boolean
) {
    val stageColor = Color(stage.color)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(stageColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${stageIndex + 1}",
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stage.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
                Text(
                    text = "${stage.steps.size} steps",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        stage.steps.forEach { step ->
            StepNode(
                step = step,
                stageColor = stageColor
            )
        }

        if (!isLast) {
            Box(
                modifier = Modifier
                    .padding(start = 17.dp)
                    .width(2.dp)
                    .height(24.dp)
                    .background(stageColor.copy(alpha = 0.3f))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun StepNode(
    step: RoadmapStep,
    stageColor: Color
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 44.dp, bottom = 8.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) stageColor.copy(alpha = 0.08f) else DarkCard
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${step.order}. ${step.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        maxLines = if (expanded) Int.MAX_VALUE else 2
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.CheckCircle else Icons.Default.PlayCircle,
                    contentDescription = null,
                    tint = if (expanded) stageColor else TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = stageColor.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Skills: ${step.skill}",
                        style = MaterialTheme.typography.labelMedium,
                        color = stageColor,
                        fontWeight = FontWeight.Medium
                    )

                    if (step.resources.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Resources:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        step.resources.forEach { resource ->
                            Row(
                                modifier = Modifier.padding(start = 4.dp, top = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(stageColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = resource,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextTertiary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    if (step.estimatedHours > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "~${step.estimatedHours} hours",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextTertiary
                        )
                    }
                }
            }
        }
    }
}
