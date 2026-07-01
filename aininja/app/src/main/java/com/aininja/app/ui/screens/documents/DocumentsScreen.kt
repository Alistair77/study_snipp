package com.aininja.app.ui.screens.documents

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aininja.app.data.model.DocumentData
import com.aininja.app.data.model.DocumentType
import com.aininja.app.data.repository.DocumentRepository
import com.aininja.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    onBack: () -> Unit,
    onNewNote: () -> Unit
) {
    var documents by remember { mutableStateOf(DocumentRepository.getAllDocuments()) }
    var pdfImportError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    fun refresh() {
        documents = DocumentRepository.getAllDocuments()
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val text = extractPdfText(context, uri)
            val fileName = uri.lastPathSegment ?: "Imported PDF"
            val cleanName = fileName
                .substringAfterLast('/')
                .removeSuffix(".pdf")
                .take(60)

            DocumentRepository.addDocument(
                DocumentData(
                    id = "",
                    title = cleanName,
                    content = text.take(10000),
                    type = DocumentType.PDF,
                    summary = if (text.length > 10000) "Imported PDF (text truncated)" else "Imported PDF"
                )
            )
            refresh()
        } catch (e: Exception) {
            pdfImportError = "Could not read PDF: ${e.message}"
        }
    }

    DisposableEffect(Unit) {
        onDispose { pdfImportError = null }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        TopAppBar(
            title = {
                Text("Documents", fontWeight = FontWeight.Bold, color = White)
            },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text("← Back", color = DeepTeal)
                }
            },
            actions = {
                TextButton(onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) }) {
                    Text("PDF", color = GreenSuccess, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = {
                    onNewNote()
                }) {
                    Text("+ New", color = DeepTeal, fontWeight = FontWeight.SemiBold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy)
        )

        pdfImportError?.let { error ->
            Snackbar(
                modifier = Modifier.padding(16.dp),
                containerColor = Coral,
                contentColor = White
            ) {
                Text(error)
            }
        }

        if (documents.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No documents yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextTertiary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Create a note or import a PDF to get started",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenSuccess)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import PDF")
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                documents.forEach { doc ->
                    DocumentCard(
                        document = doc,
                        onDelete = {
                            DocumentRepository.deleteDocument(doc.id)
                            refresh()
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private fun extractPdfText(context: Context, uri: Uri): String {
    return try {
        val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return ""
        val file = java.io.File(context.cacheDir, "temp_pdf_${System.nanoTime()}.pdf")
        val input = java.io.FileInputStream(pfd.fileDescriptor)
        input.copyTo(java.io.FileOutputStream(file))
        input.close()
        pfd.close()

        com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(context)
        val doc = com.tom_roush.pdfbox.pdmodel.PDDocument.load(file)
        val stripper = com.tom_roush.pdfbox.text.PDFTextStripper()
        val text = stripper.getText(doc)
        doc.close()
        file.delete()

        if (text.isBlank()) "(PDF is empty or scanned — no text could be extracted)"
        else text
    } catch (e: Exception) {
        "(Could not read this PDF: ${e.message})"
    }
}

@Composable
private fun DocumentCard(
    document: DocumentData,
    onDelete: () -> Unit
) {
    val icon = when (document.type) {
        DocumentType.NOTE -> Icons.Default.EditNote
        DocumentType.PDF -> Icons.Default.PictureAsPdf
        else -> Icons.Default.Description
    }
    val gradient = listOf(DeepTeal, ElectricBlue)
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(colors = gradient)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (document.summary.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = document.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dateFormat.format(Date(document.createdAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary.copy(alpha = 0.6f)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Coral.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
