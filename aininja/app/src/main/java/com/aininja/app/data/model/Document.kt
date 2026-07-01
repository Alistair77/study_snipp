package com.aininja.app.data.model

data class DocumentData(
    val id: String,
    val title: String,
    val content: String,
    val summary: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val type: DocumentType = DocumentType.NOTE
)

enum class DocumentType {
    NOTE, PDF, TEXT
}

fun generateSummary(content: String): String {
    if (content.isBlank()) return ""

    val words = content.split("\\s+".toRegex()).filter { it.isNotBlank() }
    if (words.size <= 30) return content

    val wordFrequency = mutableMapOf<String, Int>()
    val stopWords = setOf(
        "the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for",
        "of", "by", "with", "from", "as", "is", "was", "are", "were", "be",
        "been", "being", "have", "has", "had", "do", "does", "did", "will",
        "would", "could", "should", "may", "might", "shall", "can", "need",
        "it", "its", "this", "that", "these", "those", "i", "me", "my",
        "we", "our", "you", "your", "he", "she", "they", "them", "their"
    )

    words.filter { it.length > 3 && it.lowercase() !in stopWords }
        .forEach { wordFrequency[it.lowercase()] = (wordFrequency[it.lowercase()] ?: 0) + 1 }

    val sentences = content.split("[.!?]+".toRegex()).filter { it.isNotBlank() }

    val scoredSentences = sentences.map { sentence ->
        val score = sentence.split("\\s+".toRegex())
            .sumOf { word -> wordFrequency[word.lowercase()] ?: 0 }
        sentence to score
    }.sortedByDescending { it.second }

    val numSummarySentences = minOf(3, scoredSentences.size)
    val summarySentences = scoredSentences
        .take(numSummarySentences)
        .sortedBy { content.indexOf(it.first) }
        .joinToString(". ") { it.first.trim() } + "."

    return summarySentences
}
