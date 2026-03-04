package com.metalens.app.pictureanalysis

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

/**
 * AI-powered auto-tagging service.
 *
 * Uses the OpenAI-compatible API (works with Groq, OpenAI, etc.)
 * to analyze an image and return descriptive tags + a short description.
 *
 * The API endpoint is configurable — set it in AppSettings or pass directly.
 */
data class TaggingResult(
    val tags: List<String>,
    val description: String,
)

class AutoTaggingService(
    private val apiKey: String,
    private val baseUrl: String = "https://api.groq.com/openai/v1",
    private val model: String = "llama-3.2-90b-vision-preview",
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Analyze an image and return tags + description.
     */
    suspend fun analyzeImage(context: Context, imageUri: Uri): TaggingResult {
        return withContext(Dispatchers.IO) {
            val base64Image = encodeImageToBase64(context, imageUri)

            val systemPrompt = """You are an image analysis assistant. Analyze the provided image and respond with:
1. A list of descriptive tags (objects, scenes, colors, activities, mood)
2. A brief one-sentence description

Respond ONLY in this exact JSON format:
{"tags": ["tag1", "tag2", "tag3", ...], "description": "A brief description of the image."}

Keep tags lowercase, concise (1-2 words each), and relevant. Provide 5-10 tags."""

            val messages = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", JSONArray().apply {
                        put(JSONObject().apply {
                            put("type", "image_url")
                            put("image_url", JSONObject().apply {
                                put("url", "data:image/jpeg;base64,$base64Image")
                                put("detail", "low")
                            })
                        })
                        put(JSONObject().apply {
                            put("type", "text")
                            put("text", "Analyze this image and provide tags and a description.")
                        })
                    })
                })
            }

            val requestBody = JSONObject().apply {
                put("model", model)
                put("messages", messages)
                put("max_tokens", 300)
                put("temperature", 0.3)
            }

            val request = Request.Builder()
                .url("$baseUrl/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: throw Exception("Empty response")

            if (!response.isSuccessful) {
                throw Exception("API error ${response.code}: $body")
            }

            parseTaggingResponse(body)
        }
    }

    private fun encodeImageToBase64(context: Context, imageUri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(imageUri)
            ?: throw Exception("Cannot open image")

        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()

        // Resize to save tokens/bandwidth
        val maxDim = 512
        val scale = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
        val scaledBitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt(),
                (bitmap.height * scale).toInt(),
                true,
            )
        } else {
            bitmap
        }

        val baos = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    private fun parseTaggingResponse(responseBody: String): TaggingResult {
        val jsonResponse = JSONObject(responseBody)
        val content = jsonResponse
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()

        // Try to parse as JSON first
        return try {
            // Strip markdown code fences if present
            val cleanContent = content
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val parsed = JSONObject(cleanContent)
            val tagsArray = parsed.getJSONArray("tags")
            val tags = mutableListOf<String>()
            for (i in 0 until tagsArray.length()) {
                tags.add(tagsArray.getString(i))
            }
            TaggingResult(
                tags = tags,
                description = parsed.optString("description", ""),
            )
        } catch (_: Throwable) {
            // Fallback: treat entire content as description, no tags
            TaggingResult(
                tags = listOf("analyzed"),
                description = content,
            )
        }
    }
}
