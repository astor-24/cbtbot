package com.crypax.cbtbot

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AiEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val JSON = "application/json; charset=utf-8".toMediaType()

    suspend fun answer(question: String): String? = withContext(Dispatchers.IO) {
        val key = Prefs.apiKey.trim()
        if (key.isEmpty()) return@withContext null

        val system = "Kamu mesin penjawab soal pilihan ganda. " +
                "Balas HANYA dengan satu huruf opsi benar (A/B/C/D/E). " +
                "Tanpa penjelasan, tanpa titik, tanpa spasi tambahan."

        val payload = JSONObject().apply {
            put("model", Prefs.model)
            put("temperature", 0.0)
            put("messages", JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", system))
                put(JSONObject().put("role", "user").put("content", question))
            })
        }

        val req = Request.Builder()
            .url(Prefs.endpoint)
            .addHeader("Authorization", "Bearer $key")
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(JSON))
            .build()

        runCatching {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string() ?: return@use null
                val root = JSONObject(body)
                val arr = root.optJSONArray("choices") ?: return@use null
                if (arr.length() == 0) return@use null
                val msg = arr.getJSONObject(0).optJSONObject("message") ?: return@use null
                msg.optString("content", "").trim().uppercase()
            }
        }.getOrElse { null }
    }
}
