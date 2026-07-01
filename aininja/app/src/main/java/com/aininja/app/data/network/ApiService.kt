package com.aininja.app.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class ProgressPayload(
    val xp: Int,
    val level: Int,
    val quizzes_completed: Int,
    val correct_answers: Int,
    val streak_days: Int,
    val snippets_viewed: Int,
    val codelabs_completed: Int,
    val unlocked_achievements: List<String>
)

object ApiService {

    private const val BASE_URL = "https://aininja-api.fly.dev"
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

    suspend fun syncProgress(
        userId: String,
        token: String,
        payload: ProgressPayload
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val json = buildJson {
                put("xp", payload.xp)
                put("level", payload.level)
                put("quizzes_completed", payload.quizzes_completed)
                put("correct_answers", payload.correct_answers)
                put("streak_days", payload.streak_days)
                put("snippets_viewed", payload.snippets_viewed)
                put("codelabs_completed", payload.codelabs_completed)
                put("unlocked_achievements", payload.unlocked_achievements)
            }
            val body = json.toString().toRequestBody(JSON_MEDIA)
            val request = Request.Builder()
                .url("$BASE_URL/progress/sync")
                .addHeader("Authorization", "Bearer $token")
                .post(body)
                .build()
            val response = client.newCall(request).execute()
            val bodyStr = response.body?.string() ?: ""
            response.close()
            if (response.isSuccessful) Result.success(bodyStr)
            else Result.failure(Exception("HTTP ${response.code}: $bodyStr"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProgress(token: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/progress/me")
                .addHeader("Authorization", "Bearer $token")
                .get()
                .build()
            val response = client.newCall(request).execute()
            val bodyStr = response.body?.string() ?: ""
            response.close()
            if (response.isSuccessful) Result.success(bodyStr)
            else Result.failure(Exception("HTTP ${response.code}: $bodyStr"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getLeaderboard(token: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/progress/leaderboard")
                .addHeader("Authorization", "Bearer $token")
                .get()
                .build()
            val response = client.newCall(request).execute()
            val bodyStr = response.body?.string() ?: ""
            response.close()
            if (response.isSuccessful) Result.success(bodyStr)
            else Result.failure(Exception("HTTP ${response.code}: $bodyStr"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class JsonBuilder {
    private val sb = StringBuilder("{")
    private var first = true

    fun put(key: String, value: Any?) {
        if (!first) sb.append(",")
        first = false
        sb.append("\"$key\":")
        when (value) {
            is String -> sb.append("\"${value.replace("\"", "\\\"")}\"")
            is Number, is Boolean -> sb.append(value)
            is List<*> -> {
                sb.append("[")
                value.joinToString(",") { item ->
                    when (item) {
                        is String -> "\"${item.replace("\"", "\\\"")}\""
                        else -> item.toString()
                    }
                }.let { sb.append(it) }
                sb.append("]")
            }
            null -> sb.append("null")
            else -> sb.append("\"$value\"")
        }
    }

    override fun toString() = sb.append("}").toString()
}

private fun buildJson(block: JsonBuilder.() -> Unit): JsonBuilder {
    val builder = JsonBuilder()
    builder.block()
    return builder
}
