package com.aininja.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.ui.theme.*

sealed class BottomTab(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Home : BottomTab("home", Icons.Filled.Home, "Home")
    object Roadmap : BottomTab("roadmap", Icons.Filled.Explore, "Roadmap")
    object Chat : BottomTab("chat", Icons.AutoMirrored.Filled.Chat, "Chat")
    object Learn : BottomTab("learn", Icons.Filled.Book, "Learn")
    object Profile : BottomTab("profile", Icons.Filled.Person, "Profile")

    companion object {
        val tabs = listOf(Home, Roadmap, Chat, Learn, Profile)
    }
}

@Composable
fun BottomNavBar(
    currentRoute: String,
    onTabSelected: (BottomTab) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTab.tabs.forEach { tab ->
                val isSelected = currentRoute == tab.route
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) DeepTeal else TextTertiary,
                    animationSpec = spring(stiffness = 400f),
                    label = "iconTint"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) DeepTeal else TextTertiary,
                    animationSpec = spring(stiffness = 400f),
                    label = "textColor"
                )
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.1f else 1f,
                    animationSpec = spring(stiffness = 600f, dampingRatio = 0.5f),
                    label = "iconScale"
                )

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(tab) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = iconTint,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(scale)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = fadeIn(animationSpec = tween(200)) + scaleIn(
                            initialScale = 0.8f,
                            animationSpec = tween(200)
                        ),
                        exit = fadeOut(animationSpec = tween(150)) + scaleOut(
                            targetScale = 0.8f,
                            animationSpec = tween(150)
                        )
                    ) {
                        Text(
                            text = tab.label,
                            color = textColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
