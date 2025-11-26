package com.fernando.grokhelper.network

import com.fernando.grokhelper.GrokApp
import com.fernando.grokhelper.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GrokClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)  // Increased: Time to establish connection
        .readTimeout(60, TimeUnit.SECONDS)     // Increased: Time to read response (Grok can be slow)
        .writeTimeout(30, TimeUnit.SECONDS)    // Time to write request
        .build()

    suspend fun ask(question: String): String = withContext(Dispatchers.IO) {
        val apiKey = GrokApp.getContext().getString(R.string.xai_api_key)

        val jsonBody = JSONObject().apply {
            put("model", "grok-4-1-fast-reasoning")  // Updated to current model (from docs, Nov 2025)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", "You are an expert programming assistant.")
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", question)
                })
            })
            put("temperature", 0.2)
            put("max_tokens", 2048)  // Limit response length to avoid long timeouts
        }.toString()

        val request = Request.Builder()
            .url("https://api.x.ai/v1/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(jsonBody.toRequestBody("application/json".toMediaType()))
            .build()

        // Retry logic: Try up to 3 times on timeout/network errors
        repeat(3) { attempt ->
            try {
                val response = client.newCall(request).execute()
                val responseString = response.body?.string() ?: "Empty response"

                if (!response.isSuccessful) {
                    return@withContext "Error ${response.code}: ${response.message}\nBody: $responseString"
                }

                val json = JSONObject(responseString)
                val choices = json.getJSONArray("choices")
                if (choices.length() == 0) return@withContext "No choices in response"

                val content = choices.getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()

                return@withContext content  // Success! Return early
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Unknown error"
                if (errorMsg.contains("timeout") || errorMsg.contains("SocketTimeoutException")) {
                    if (attempt < 2) {  // Retry on timeout
                        delay(2000L * (attempt + 1))  // Exponential backoff: 2s, 4s, 6s
                        // Continue to next attempt
                    } else {
                        return@withContext "Timeout after 3 tries. Check your internet or try a shorter question."
                    }
                } else {
                    return@withContext "Error: $errorMsg"
                }
            }
        }

        "Failed after retries"  // Fallback if all attempts fail
    }
}