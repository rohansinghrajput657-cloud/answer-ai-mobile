package com.rohan.answerai

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Gemini Fast API — koi library nahi, sirf HttpURLConnection.
 * Model: gemini-2.5-flash-lite = sabse fast + free tier me best.
 * Agar kabhi slow lage to yahi ek line badlo: "gemini-2.5-flash"
 */
object GeminiClient {

    private const val MODEL = "gemini-2.5-flash-lite"

    /** Network call hai — hamesha background thread se call karna. */
    fun ask(apiKey: String, question: String): Result<String> {
        return try {
            val url = URL(
                "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$apiKey"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 15000
                readTimeout = 30000
                doOutput = true
            }

            // Short, direct answer ke liye prompt — lamba essay nahi aayega
            val prompt = "Answer in the same language as the question. " +
                "Give a short, direct, correct answer first, then 1-2 line explanation if needed. " +
                "If it is an MCQ, first give the correct option letter + answer, then why.\n\nQuestion:\n$question"

            val body = JSONObject().apply {
                put("contents", JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                ))
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.2)   // low = factual, kam hallucination
                    put("maxOutputTokens", 600)
                })
            }

            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = BufferedReader(InputStreamReader(stream)).use { it.readText() }
            conn.disconnect()

            if (code !in 200..299) {
                return Result.failure(Exception("Gemini error $code: $text"))
            }
            val answer = JSONObject(text)
                .getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
                .getJSONObject(0).getString("text")
            Result.success(answer.trim())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
