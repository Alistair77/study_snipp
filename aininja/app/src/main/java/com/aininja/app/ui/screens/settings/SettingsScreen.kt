package com.aininja.app.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        TopAppBar(
            title = { Text("Settings", fontWeight = FontWeight.Bold, color = White) },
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
            Spacer(modifier = Modifier.height(8.dp))

            if (showEditProfile) {
                EditProfileSection(
                    onDone = { showEditProfile = false }
                )
            } else {
                SectionHeader("Profile")
                SettingsCard(
                    icon = Icons.Default.Person,
                    title = "Edit Profile",
                    subtitle = "Name, age, interests, learning role",
                    onClick = { showEditProfile = true }
                )

                Spacer(modifier = Modifier.height(24.dp))

                SectionHeader("Account")
                SettingsCard(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = "Log Out",
                    subtitle = "Sign out of your account",
                    tint = Coral,
                    onClick = { showLogoutConfirm = true }
                )

                Spacer(modifier = Modifier.height(8.dp))

                SettingsCard(
                    icon = Icons.Default.DeleteForever,
                    title = "Delete Account",
                    subtitle = "Permanently delete your data",
                    tint = Coral,
                    onClick = { showDeleteConfirm = true }
                )

                Spacer(modifier = Modifier.height(24.dp))

                SectionHeader("Information")
                SettingsCard(
                    icon = Icons.Default.Description,
                    title = "Terms & Conditions",
                    subtitle = "Rules and guidelines for using AINinja",
                    onClick = {}
                )

                Spacer(modifier = Modifier.height(8.dp))

                SettingsCard(
                    icon = Icons.Default.Shield,
                    title = "Privacy Policy",
                    subtitle = "How we handle your data",
                    onClick = {}
                )

                Spacer(modifier = Modifier.height(8.dp))

                SettingsCard(
                    icon = Icons.Default.Info,
                    title = "About",
                    subtitle = "Version 1.0.0",
                    onClick = {}
                )

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (showLogoutConfirm) {
        ConfirmDialog(
            title = "Log Out",
            message = "Are you sure you want to log out? Your progress is saved locally.",
            confirmLabel = "Log Out",
            isDestructive = true,
            onConfirm = {
                showLogoutConfirm = false
                onLogout()
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "Delete Account",
            message = "This will permanently delete all your data. This action cannot be undone.",
            confirmLabel = "Delete Forever",
            isDestructive = true,
            onConfirm = {
                showDeleteConfirm = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileSection(onDone: () -> Unit) {
    var name by remember { mutableStateOf("Alex") }
    var age by remember { mutableFloatStateOf(25f) }
    var selectedRole by remember { mutableStateOf("AI/ML Engineer") }
    var selectedInterests by remember { mutableStateOf(setOf("AI/ML", "Backend")) }

    val roles = listOf(
        "AI/ML Engineer", "Android Developer", "Frontend Developer",
        "Backend Developer", "Full Stack Developer", "DevOps Engineer",
        "Data Scientist", "Cybersecurity Analyst"
    )
    val interests = listOf(
        "Android", "Frontend", "Backend", "AI/ML", "DevOps",
        "Full Stack", "Data Science", "Cybersecurity"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = White
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Name", style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepTeal, unfocusedBorderColor = CardBorder,
                    focusedContainerColor = DarkCardElevated, unfocusedContainerColor = DarkCardElevated,
                    cursorColor = DeepTeal, focusedTextColor = White, unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Age: ${age.toInt()}", style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Slider(
                value = age, onValueChange = { age = it },
                valueRange = 10f..60f, steps = 50,
                colors = SliderDefaults.colors(thumbColor = DeepTeal, activeTrackColor = DeepTeal, inactiveTrackColor = CardBorder)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Learning Role", style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                roles.forEach { role ->
                    val isSelected = role == selectedRole
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) DeepTeal.copy(alpha = 0.2f) else DarkCardElevated)
                            .clickable { selectedRole = role }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(role, color = if (isSelected) DeepTeal else TextSecondary, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Interests", style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                interests.forEach { interest ->
                    val isSelected = interest in selectedInterests
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) DeepTeal.copy(alpha = 0.2f) else DarkCardElevated)
                            .clickable {
                                selectedInterests = if (isSelected) selectedInterests - interest
                                else selectedInterests + interest
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(interest, color = if (isSelected) DeepTeal else TextSecondary, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepTeal)
            ) {
                Text("Save Changes", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = DeepTeal,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color = DeepTeal,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = 600f), label = "scale"
    )
    val bg by animateColorAsState(
        targetValue = if (pressed) DarkCardElevated else DarkCard,
        animationSpec = tween(150), label = "bg"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    pressed = true
                    scope.launch {
                        delay(80)
                        pressed = false
                        onClick()
                    }
                }
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = White)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(title, fontWeight = FontWeight.Bold, color = White)
        },
        text = {
            Text(message, color = TextSecondary)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (isDestructive) Coral else DeepTeal, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextTertiary)
            }
        }
    )
}
