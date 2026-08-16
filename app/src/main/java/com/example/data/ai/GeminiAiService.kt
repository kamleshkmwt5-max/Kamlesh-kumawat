package com.example.data.ai

import com.example.BuildConfig
import com.example.data.model.FilterType
import com.example.data.model.SubtitleItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAiService {

    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val isApiKeyAvailable: Boolean
        get() = try {
            BuildConfig.GEMINI_API_KEY.isNotBlank() && BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY"
        } catch (e: Exception) {
            false
        }

    /**
     * Generate timed Karaoke AI Captions
     */
    suspend fun generateAutoCaptions(
        clipTitles: List<String>,
        totalDurationMs: Long
    ): List<SubtitleItem> = withContext(Dispatchers.IO) {
        if (!isApiKeyAvailable) {
            // High-quality smart offline fallback subtitles
            return@withContext generateSmartFallbackSubtitles(clipTitles, totalDurationMs)
        }

        try {
            val prompt = """
                You are an AI video caption generator for a viral short-form video editor.
                The video contains scenes: ${clipTitles.joinToString(", ")}.
                Total duration: ${totalDurationMs}ms.
                Generate a list of 4-8 punchy, engaging, viral karaoke subtitles with timestamps.
                Return ONLY a JSON array where each object has:
                - text: string (e.g. "Wait for the drop! 🔥")
                - startMs: integer
                - endMs: integer
                - highlightWord: string (the key word to highlight)
                Make sure startMs and endMs fit between 0 and $totalDurationMs without overlapping.
            """.trimIndent()

            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        })
                    })
                }
                put("contents", contents)
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                })
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=${BuildConfig.GEMINI_API_KEY}")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = okHttpClient.newCall(request).execute()
            val respString = response.body?.string() ?: ""
            
            val respJson = JSONObject(respString)
            val candidates = respJson.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text") ?: ""

            val array = JSONArray(text)
            val list = mutableListOf<SubtitleItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    SubtitleItem(
                        text = obj.optString("text"),
                        startMs = obj.optLong("startMs"),
                        endMs = obj.optLong("endMs"),
                        highlightWord = obj.optString("highlightWord", null)
                    )
                )
            }
            if (list.isNotEmpty()) list else generateSmartFallbackSubtitles(clipTitles, totalDurationMs)
        } catch (e: Exception) {
            generateSmartFallbackSubtitles(clipTitles, totalDurationMs)
        }
    }

    /**
     * Generate AI Voiceover Script & Speech Persona
     */
    suspend fun generateVoiceoverScript(topic: String, persona: String): String = withContext(Dispatchers.IO) {
        if (!isApiKeyAvailable) {
            return@withContext "Welcome back creators! Today we're exploring the most epic angles and cinematic shots. Watch closely as the energy shifts in 3, 2, 1!"
        }

        try {
            val prompt = "Write a concise, captivating 15-second voiceover script for a video about '$topic'. Style/Persona: $persona. Return only the script text."
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        })
                    })
                }
                put("contents", contents)
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=${BuildConfig.GEMINI_API_KEY}")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = okHttpClient.newCall(request).execute()
            val respString = response.body?.string() ?: ""
            val respJson = JSONObject(respString)
            val text = respJson.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text") ?: ""

            if (text.isNotBlank()) text.trim() else "Get ready to experience the ultimate visual journey. Kamlesh Video Editor puts pro studio power right in your hands."
        } catch (e: Exception) {
            "Get ready to experience the ultimate visual journey. Kamlesh Video Editor puts pro studio power right in your hands."
        }
    }

    /**
     * AI Video Enhancement Recommendation
     */
    fun getEnhancementRecommendation(filterType: FilterType): Triple<Float, Float, Float> {
        return when (filterType) {
            FilterType.ORIGINAL -> Triple(0.08f, 1.15f, 1.12f)
            FilterType.CINEMATIC -> Triple(0.04f, 1.28f, 1.20f)
            FilterType.CYBERPUNK -> Triple(0.06f, 1.38f, 1.45f)
            FilterType.VINTAGE -> Triple(0.12f, 0.95f, 0.85f)
            FilterType.BLACK_WHITE -> Triple(0.02f, 1.35f, 0.0f)
            FilterType.SUNSET -> Triple(0.10f, 1.18f, 1.35f)
            FilterType.MOODY -> Triple(-0.04f, 1.45f, 0.90f)
            FilterType.RETRO_VHS -> Triple(0.06f, 1.20f, 1.15f)
        }
    }

    private fun generateSmartFallbackSubtitles(clipTitles: List<String>, totalDurationMs: Long): List<SubtitleItem> {
        val count = 4
        val step = (totalDurationMs / count).coerceAtLeast(1000L)
        val samplePhrases = listOf(
            "Welcome to the next level 🚀" to "level",
            "Feel the rhythm & beat ⚡" to "rhythm",
            "Cinematic visual perfection ✨" to "Cinematic",
            "Kamlesh Video Editor • Edit. Create. Share." to "Create"
        )

        val result = mutableListOf<SubtitleItem>()
        for (i in 0 until count) {
            val (phrase, highlight) = samplePhrases[i % samplePhrases.size]
            val start = i * step
            val end = (start + step - 200L).coerceAtMost(totalDurationMs)
            result.add(
                SubtitleItem(
                    text = phrase,
                    startMs = start,
                    endMs = end,
                    highlightWord = highlight
                )
            )
        }
        return result
    }
}
