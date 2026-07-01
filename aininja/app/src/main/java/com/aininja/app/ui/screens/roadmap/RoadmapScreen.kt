package com.aininja.app.ui.screens.roadmap

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.aininja.app.ui.theme.*

data class CareerPath(
    val name: String,
    val url: String,
    val icon: String,
    val color: Long
)

val careerPaths = listOf(
    CareerPath("AI/ML Engineer", "https://roadmap.sh/ai-engineer", "\uD83E\uDD16", 0xFF00BFA6),
    CareerPath("Android", "https://roadmap.sh/android", "\uD83D\uDCF1", 0xFF4A90D9),
    CareerPath("Frontend", "https://roadmap.sh/frontend", "\uD83C\uDFA8", 0xFFFF6B6B),
    CareerPath("Backend", "https://roadmap.sh/backend", "\u2699", 0xFF00D4AA),
    CareerPath("Full Stack", "https://roadmap.sh/full-stack", "\uD83C\uDF10", 0xFFFFB800),
    CareerPath("DevOps", "https://roadmap.sh/devops", "\uD83D\uDE80", 0xFF4A90D9),
)

@Composable
fun RoadmapContent(
    selected: CareerPath,
    onPathChange: (CareerPath) -> Unit,
    onClose: () -> Unit
) {
    var showGrid by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 400.dp, max = 700.dp)
            .background(DeepNavy)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showGrid) {
                    Text(
                        text = "Choose a Role",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                    TextButton(onClick = onClose) {
                        Text("Close", color = DeepTeal)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = selected.icon, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = selected.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = White
                        )
                    }
                    Row {
                        IconButton(onClick = { showGrid = true }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Change role",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        TextButton(onClick = onClose) {
                            Text("Close", color = DeepTeal)
                        }
                    }
                }
            }

            if (showGrid) {
                Text(
                    text = "Select a career path to see its roadmap",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    careerPaths.forEach { path ->
                        val isActive = path == selected
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPathChange(path)
                                    showGrid = false
                                },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActive) DeepTeal.copy(alpha = 0.15f) else DarkCard
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(path.color), Color(path.color).copy(alpha = 0.6f))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) { Text(text = path.icon, fontSize = 20.sp) }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = path.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = White
                                    )
                                }
                                if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DeepTeal.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✓", color = DeepTeal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(550.dp)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkCard)
                ) {
                    AndroidView(
                        factory = { context ->
                            WebView(context).apply {
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView,
                                        request: android.webkit.WebResourceRequest
                                    ): Boolean {
                                        val url = request.url.toString()
                                        return !url.startsWith("https://roadmap.sh")
                                    }
                                }
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                                loadUrl(selected.url)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
