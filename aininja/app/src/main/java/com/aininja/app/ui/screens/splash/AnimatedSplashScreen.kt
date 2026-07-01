package com.aininja.app.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AnimatedSplashScreen(
    onSplashFinished: () -> Unit
) {
    var startAnimation by remember { mutableStateOf(false) }
    var showLogo by remember { mutableStateOf(false) }

    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(600, easing = EaseOutCubic),
        label = "alpha"
    )

    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.6f,
        animationSpec = tween(700, easing = EaseOutBack),
        label = "scale"
    )

    val offsetAnim by animateFloatAsState(
        targetValue = if (showLogo) 0f else 40f,
        animationSpec = tween(500, easing = EaseOutCubic),
        label = "offset"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(700)
        showLogo = true
        delay(1500)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alphaAnim)
                .scale(scaleAnim)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            colors = listOf(DeepTeal, ElectricBlue, WarmAmber, DeepTeal)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AI",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "AINinja",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                letterSpacing = 2.sp
            )

            AnimatedVisibilityText(visible = showLogo, text = "Master AI Engineering")

            Spacer(modifier = Modifier.height(4.dp))

            if (showLogo) {
                val infiniteTransition = rememberInfiniteTransition(label = "dots")
                val dotAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.3f, targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(600, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dotAlpha"
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.alpha(dotAlpha)
                ) {
                    listOf(DeepTeal, ElectricBlue, WarmAmber).forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedVisibilityText(
    visible: Boolean,
    text: String
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500, delayMillis = 200),
        label = "textAlpha"
    )
    val yOffset by animateFloatAsState(
        targetValue = if (visible) 0f else 20f,
        animationSpec = tween(500, delayMillis = 200, easing = EaseOutCubic),
        label = "textOffset"
    )

    Text(
        text = text,
        fontSize = 14.sp,
        color = TextSecondary,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .alpha(alpha)
            .offset(y = yOffset)
    )
}

private fun Modifier.offset(y: Float): Modifier = this.then(
    androidx.compose.ui.Modifier.offset(y = androidx.compose.ui.unit.Dp(y))
)
