package com.aininja.app.ui.screens.codelab

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.ui.theme.*

private val languages = listOf("Python", "Kotlin", "Java", "JavaScript", "HTML/CSS")

data class FeedbackItem(
    val type: FeedbackType,
    val message: String,
    val line: Int? = null
)

enum class FeedbackType { INFO, WARNING, SUCCESS, ERROR }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeLabScreen(
    onBack: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf(languages.first()) }
    var code by remember { mutableStateOf("") }
    var feedbackItems by remember { mutableStateOf<List<FeedbackItem>>(emptyList()) }
    var fileName by remember { mutableStateOf("main.kt") }
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            fileName = it.lastPathSegment ?: "uploaded_file"
            code += "\n// File attached: $fileName\n"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Code Lab", fontWeight = FontWeight.Bold, color = White) },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    languages.forEach { lang ->
                        val isSelected = lang == selectedLanguage
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) DeepTeal.copy(alpha = 0.2f)
                                    else DarkCard
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) DeepTeal else CardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedLanguage = lang
                                    fileName = when (lang) {
                                        "Python" -> "main.py"
                                        "Kotlin" -> "main.kt"
                                        "Java" -> "Main.java"
                                        "JavaScript" -> "index.js"
                                        "HTML/CSS" -> "index.html"
                                        else -> "file"
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = lang,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) DeepTeal else TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(DeepTeal)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary,
                            fontFamily = JetBrainsMono
                        )
                    }
                    IconButton(onClick = { filePickerLauncher.launch("*/*") }) {
                        Icon(
                            Icons.Default.AttachFile,
                            contentDescription = "Attach file",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkCard)
                        .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    if (code.isEmpty()) {
                        Text(
                            text = "// Write your code here...",
                            color = TextTertiary,
                            fontFamily = JetBrainsMono,
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = code,
                        onValueChange = { code = it },
                        textStyle = TextStyle(
                            color = TextPrimary,
                            fontFamily = JetBrainsMono,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        ),
                        cursorBrush = SolidColor(DeepTeal),
                        modifier = Modifier.fillMaxSize(),
                        decorationBox = { innerTextField ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                innerTextField()
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { feedbackItems = analyzeCode(code, selectedLanguage) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepTeal,
                        disabledContainerColor = DeepTeal.copy(alpha = 0.3f)
                    ),
                    enabled = code.isNotBlank()
                ) {
                    Text(
                        "Analyze Code",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = White
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (feedbackItems.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DeepTeal.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        tint = DeepTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Analysis Results",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = White
                                    )
                                    Text(
                                        text = "${feedbackItems.size} suggestions",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextTertiary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            feedbackItems.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    val icon = when (item.type) {
                                        FeedbackType.SUCCESS -> Icons.Default.Search
                                        FeedbackType.WARNING -> Icons.Default.Search
                                        FeedbackType.ERROR -> Icons.Default.Search
                                        FeedbackType.INFO -> Icons.Default.Search
                                    }

                                    Icon(
                                        icon,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Text(
                                            text = item.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                        if (item.line != null) {
                                            Text(
                                                text = "Line ${item.line}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextTertiary,
                                                fontFamily = JetBrainsMono
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

private fun analyzeCode(code: String, language: String): List<FeedbackItem> {
    val feedback = mutableListOf<FeedbackItem>()
    val lines = code.lines()

    feedback.add(FeedbackItem(FeedbackType.SUCCESS, "Code submitted successfully (${lines.size} lines)"))

    if (code.contains("TODO", ignoreCase = true) || code.contains("FIXME", ignoreCase = true)) {
        val lineNum = lines.indexOfFirst {
            it.contains("TODO", ignoreCase = true) || it.contains("FIXME", ignoreCase = true)
        } + 1
        feedback.add(FeedbackItem(FeedbackType.WARNING, "Unresolved TODO/FIXME found", lineNum))
    }

    lines.forEachIndexed { index, line ->
        val lineNum = index + 1
        val trimmed = line.trim()

        if (trimmed.startsWith("//") || trimmed.startsWith("#") || trimmed.startsWith("/*") || trimmed.startsWith("*")) return@forEachIndexed

        if (language == "Python") {
            if (trimmed.isNotEmpty() && !trimmed.startsWith(" ") && !trimmed.startsWith("\t") &&
                !trimmed.startsWith("def ") && !trimmed.startsWith("class ") &&
                !trimmed.startsWith("import ") && !trimmed.startsWith("from ") &&
                !trimmed.startsWith("if ") && !trimmed.startsWith("for ") &&
                !trimmed.startsWith("while ") && !trimmed.startsWith("try:") &&
                !trimmed.startsWith("return ") && !trimmed.startsWith("print(") &&
                !trimmed.startsWith("with ") && !trimmed.startsWith("async ") &&
                !trimmed.startsWith("elif ") && !trimmed.startsWith("else:") &&
                !trimmed.startsWith("except ") && !trimmed.startsWith("finally:") &&
                !trimmed.startsWith("pass") && !trimmed.startsWith("break") &&
                !trimmed.startsWith("continue") && !trimmed.startsWith("yield ") &&
                !trimmed.startsWith("lambda ") && !trimmed.startsWith("@") &&
                !trimmed.startsWith("raise ") && !trimmed.startsWith("global ") &&
                !trimmed.startsWith("nonlocal ") && !trimmed.startsWith("del ") &&
                !trimmed.startsWith("assert ") && !trimmed.startsWith("match ") &&
                !trimmed.startsWith("case ")) {
                val nonKeywordLine = trimmed.split(" ")[0]
                if (nonKeywordLine.isNotEmpty() && !nonKeywordLine.endsWith(":") &&
                    !nonKeywordLine.endsWith(",") && !nonKeywordLine.startsWith("\"") &&
                    !nonKeywordLine.startsWith("'") && !nonKeywordLine.endsWith(")") &&
                    !nonKeywordLine.startsWith("await ") && !nonKeywordLine.startsWith("in ") &&
                    !nonKeywordLine.endsWith("=")) {
                    feedback.add(FeedbackItem(FeedbackType.INFO, "Unrecognized statement - verify indentation", lineNum))
                }
            }
        }

        if (trimmed.length > 120) {
            feedback.add(FeedbackItem(FeedbackType.WARNING, "Line exceeds 120 characters - consider breaking it up", lineNum))
        }

        if (code.contains("print(") && !trimmed.startsWith("#") && !trimmed.startsWith("//")) {
            val printLine = lines.indexOfFirst { it.contains("print(") }
            if (printLine == index && feedback.count { it.message.contains("print", ignoreCase = true) } == 0) {
                feedback.add(FeedbackItem(FeedbackType.INFO, "Consider using logging instead of print()", lineNum))
            }
        }
    }

    val openBrackets = code.count { it == '{' || it == '(' || it == '[' }
    val closeBrackets = code.count { it == '}' || it == ')' || it == ']' }
    if (openBrackets != closeBrackets) {
        feedback.add(FeedbackItem(FeedbackType.ERROR, "Mismatched brackets: $openBrackets opening, $closeBrackets closing"))
    }

    if (feedback.size == 1) {
        feedback.add(FeedbackItem(FeedbackType.SUCCESS, "No obvious issues found - code looks clean!"))
    }

    return feedback
}
