package com.aininja.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.aininja.app.data.model.DocumentData
import com.aininja.app.data.model.DocumentType
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object DocumentRepository {
    private const val PREFS_NAME = "aininja_documents"
    private const val KEY_DOCUMENTS = "documents"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun getDocumentsJson(): String {
        return prefs?.getString(KEY_DOCUMENTS, "[]") ?: "[]"
    }

    private fun saveDocumentsJson(json: String) {
        prefs?.edit()?.putString(KEY_DOCUMENTS, json)?.apply()
    }

    fun getAllDocuments(): List<DocumentData> {
        val json = getDocumentsJson()
        val arr = JSONArray(json)
        val docs = mutableListOf<DocumentData>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            docs.add(
                DocumentData(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    content = obj.getString("content"),
                    summary = obj.optString("summary", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    type = DocumentType.valueOf(obj.optString("type", "NOTE"))
                )
            )
        }
        return docs.sortedByDescending { it.createdAt }
    }

    fun addDocument(doc: DocumentData): DocumentData {
        val withId = doc.copy(id = UUID.randomUUID().toString())
        val docs = getAllDocuments().toMutableList()
        docs.add(0, withId)
        saveDocumentsJson(toJsonArray(docs))
        return withId
    }

    fun deleteDocument(id: String) {
        val docs = getAllDocuments().filter { it.id != id }
        saveDocumentsJson(toJsonArray(docs))
    }

    private fun toJsonArray(docs: List<DocumentData>): String {
        val arr = JSONArray()
        docs.forEach { doc ->
            val obj = JSONObject()
            obj.put("id", doc.id)
            obj.put("title", doc.title)
            obj.put("content", doc.content)
            obj.put("summary", doc.summary)
            obj.put("createdAt", doc.createdAt)
            obj.put("type", doc.type.name)
            arr.put(obj)
        }
        return arr.toString()
    }
}
