package com.aininja.app.ui.screens.documents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.data.model.DocumentData
import com.aininja.app.data.model.DocumentType
import com.aininja.app.data.model.generateSummary
import com.aininja.app.data.repository.DocumentRepository
import com.aininja.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var showSummary by remember { mutableStateOf(false) }
    var summary by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        TopAppBar(
            title = {
                Text("New Note", fontWeight = FontWeight.Bold, color = White)
            },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text("← Back", color = DeepTeal)
                }
            },
            actions = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            val doc = DocumentData(
                                id = "",
                                title = title,
                                content = content,
                                summary = summary,
                                type = DocumentType.NOTE
                            )
                            DocumentRepository.addDocument(doc)
                            onSaved()
                        }
                    },
                    enabled = title.isNotBlank() && content.isNotBlank()
                ) {
                    Text(
                        "Save",
                        color = if (title.isNotBlank() && content.isNotBlank()) DeepTeal else TextTertiary,
                        fontWeight = FontWeight.SemiBold
                    )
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
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Note title", color = TextTertiary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepTeal,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = DarkCard,
                    unfocusedContainerColor = DarkCard,
                    cursorColor = DeepTeal,
                    focusedTextColor = White,
                    unfocusedTextColor = TextPrimary
                ),
                textStyle = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    showSummary = false
                },
                placeholder = { Text("Write your note here...", color = TextTertiary) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp),
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepTeal,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = DarkCard,
                    unfocusedContainerColor = DarkCard,
                    cursorColor = DeepTeal,
                    focusedTextColor = White,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    summary = generateSummary(content)
                    showSummary = true
                },
                enabled = content.length > 50,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepTeal.copy(alpha = 0.15f),
                    disabledContainerColor = DarkCard
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (content.length > 50) "Generate Summary" else "Write more to summarize",
                    color = if (content.length > 50) DeepTeal else TextTertiary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (showSummary && summary.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepTeal.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Summary",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepTeal
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
