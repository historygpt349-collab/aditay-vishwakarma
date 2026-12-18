package com.example.network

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

data class AiReplyResult(
    val text: String,
    val sourceLabel: String
)

object PollinationsAiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun askAi(
        userPrompt: String,
        useLivePollinations: Boolean
    ): AiReplyResult = withContext(Dispatchers.IO) {
        if (!useLivePollinations) {
            delay(550)
            return@withContext AiReplyResult(
                text = generateDummyScienceReply(userPrompt),
                sourceLabel = "Dummy AI"
            )
        }

        // Try free keyless Pollinations AI OpenAI-compatible text endpoint first
        try {
            val payload = JSONObject().apply {
                put("model", "openai")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put(
                            "content",
                            "You are Particle AI, a friendly, concise science and 3D Blender assistant inside the Life Particles app. Answer clearly in 2-4 helpful sentences. Match Hindi/Hinglish or English depending on the user's message."
                        )
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userPrompt)
                    })
                })
            }.toString()

            val request = Request.Builder()
                .url("https://text.pollinations.ai/openai")
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful && body.isNotBlank()) {
                    val parsed = extractReplyText(body)
                    if (parsed.isNotBlank()) {
                        return@withContext AiReplyResult(
                            text = parsed,
                            sourceLabel = "Pollinations AI"
                        )
                    }
                }
            }
        } catch (_: Exception) {
            // Fall through to GET endpoint / dummy fallback
        }

        // Fallback to simple GET endpoint on text.pollinations.ai
        try {
            val encoded = java.net.URLEncoder.encode(
                "Answer concisely as Particle AI science tutor: $userPrompt",
                "UTF-8"
            )
            val request = Request.Builder()
                .url("https://text.pollinations.ai/$encoded")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string()?.trim().orEmpty()
                if (response.isSuccessful && body.isNotBlank() && !body.startsWith("<")) {
                    return@withContext AiReplyResult(
                        text = body.take(700),
                        sourceLabel = "Pollinations AI"
                    )
                }
            }
        } catch (_: Exception) {
        }

        // Seamless offline / dummy fallback so chat never breaks
        delay(450)
        AiReplyResult(
            text = generateDummyScienceReply(userPrompt),
            sourceLabel = "Pollinations Fallback (Dummy)"
        )
    }

    private fun extractReplyText(rawJson: String): String {
        return try {
            val obj = JSONObject(rawJson)
            val choices = obj.optJSONArray("choices")
            if (choices != null && choices.length() > 0) {
                choices.getJSONObject(0)
                    .optJSONObject("message")
                    ?.optString("content")
                    ?.trim()
                    .orEmpty()
            } else {
                rawJson.trim()
            }
        } catch (_: Exception) {
            rawJson.trim()
        }
    }

    fun generateDummyScienceReply(prompt: String): String {
        val q = prompt.lowercase()
        return when {
            listOf("hi", "hello", "hey", "namaste", "kaise").any { it in q } ->
                "Namaste! Main Particle AI hoon (Free Pollinations + Dummy Science Mode). Physics, Chemistry, Biology, ya Blender 3D models ke baare mein kuch bhi poochho!"
            "atom" in q || "carbon" in q || "electron" in q ->
                "Carbon-12 ke nucleus mein 6 protons aur 6 neutrons hote hain, aur 2 shells (2 + 4 electrons) orbit karte hain. Iski 4 valence electrons ki wajah se yeh organic life ka base banta hai — 3D Lab mein tum iska Bohr model double-tap karke inspect kar sakte ho!"
            "dna" in q || "helix" in q || "bio" in q ->
                "DNA ek right-handed double helix hai jisme Adenine-Thymine (2 H-bonds) aur Guanine-Cytosine (3 H-bonds) base pairs hote hain. Tum 3D Lab tab mein iske har rung par tap-focus kar sakte ho!"
            "blender" in q || "3d" in q || "mesh" in q ->
                "Blender (.blend / .glb / .obj) models import karne ke liye Create -> 3D / Blend tab mein jao. Tip: Export karte waqt normals recalculate aur polygon count optimize karne se mobile viewport ultra-smooth chalta hai!"
            "experiment" in q || "chem" in q || "h2o" in q ->
                "Elephant Toothpaste experiment mein dry yeast ka catalase enzyme H2O2 ko turant H2O aur O2 gas mein tod deta hai, jisse dish soap mein warm foam erupt hota hai!"
            "space" in q || "jwst" in q || "light" in q || "black hole" in q ->
                "Gravitational lensing tab hoti hai jab massive galaxy cluster spacetime ko curve kar deta hai, jisse peeche ki galaxies Einstein rings ke roop mein magnified dikhti hain!"
            else ->
                "Great question! \"$prompt\" — Science ke hisaab se har phenomenon energy conservation aur atomic interactions par depend karta hai. Chaaho toh main iske liye ek 3D visualization ya lab experiment steps bhi suggest kar sakta hoon!"
        }
    }
}
