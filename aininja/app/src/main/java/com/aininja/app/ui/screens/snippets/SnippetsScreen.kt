package com.aininja.app.ui.screens.snippets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aininja.app.ui.components.SnippetList
import com.aininja.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SnippetsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SnippetsViewModel
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        TopAppBar(
            title = {
                Text("Snippets", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = White)
            },
            navigationIcon = {
                TextButton(onClick = onNavigateBack) {
                    Text("← Back", color = DeepTeal)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy)
        )

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allSelected = state.selectedCategory == null
            FilterChip(
                selected = allSelected,
                onClick = { viewModel.filterByCategory(null) },
                label = { Text("All", fontWeight = if (allSelected) FontWeight.SemiBold else FontWeight.Normal) },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DeepTeal,
                    selectedLabelColor = White,
                    containerColor = DarkCard,
                    labelColor = TextSecondary
                )
            )

            state.categories.forEach { category ->
                val isSelected = state.selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.filterByCategory(category) },
                    label = { Text(category, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepTeal,
                        selectedLabelColor = White,
                        containerColor = DarkCard,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            SnippetList(
                snippets = state.snippets
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
