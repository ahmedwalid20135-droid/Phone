package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Call Gemini API to get a response. Fallback to simulator if API key is not configured.
     */
    suspend fun getAssistantResponse(prompt: String, deviceStateDescription: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER") || apiKey.trim().length < 5) {
            // Friendly fallback simulator
            return@withContext getLocalAssistantResponse(prompt)
        }

        try {
            // Build the standard REST JSON format for Gemini API
            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                }
                put("contents", contentsArray)

                // Add System Instruction
                val systemInstructionJson = JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "You are the Google Assistant living inside a virtual Oppo A9 smartphone. The device current state is: $deviceStateDescription. Give concise, extremely realistic, friendly assistant answers. Do not talk about being an AI model, talk as if you are the Assistant on this Oppo A9 phone. Keep answers under 4 sentences.")
                        })
                    })
                }
                put("systemInstruction", systemInstructionJson)
            }

            val requestBody = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "Error details: HTTP ${response.code}.\n\n(Note: Feel free to check your Gemini API Key in the AI Studio Secrets panel. Meanwhile, I'll operate in local smart-mock mode!)"
                }

                val bodyStr = response.body?.string() ?: ""
                val json = JSONObject(bodyStr)
                val text = json.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                return@withContext text
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext "Google Assistant Server exception: ${e.localizedMessage ?: "Connection error"}.\n\nOperating in Offline Assistant Mode. Type your question or edit Sim settings."
        }
    }

    private fun getLocalAssistantResponse(prompt: String): String {
        val query = prompt.lowercase()
        return when {
            query.contains("hello") || query.contains("hi") -> {
                "Hello from your Oppo A9! 📱 I'm your Google Assistant. What can I help you with today? (Insert your real Gemini API key in the AI Studio Secrets panel to connect me to real live intelligence!)"
            }
            query.contains("sim") || query.contains("card") || query.contains("carrier") -> {
                "Your Oppo A9 supports dual Nano-SIM cards! You can go to the Settings App -> Sim Card to trigger SIM slot 1, SIM slot 2, customize network names, and check live network bars."
            }
            query.contains("oppo a9") || query.contains("specs") -> {
                "The Oppo A9 features a glossy 3D aesthetic casing, a 5000mAh Ultra Battery, a 48MP Ultra-wide Quad Camera, Snapdragon processor, and runs ColorOS / Android. In this virtual emulator, you can test SIM slots, full calling, Messaging, Camera filters, and custom wallpapers!"
            }
            query.contains("weather") -> {
                "Current Weather on your simulated location is 24°C, Sunny. ☀️ A perfect day to test some camera snaps or customize your wallpaper in Settings!"
            }
            query.contains("call") || query.contains("dial") -> {
                "To make phone calls, open the Phone app on the home screen! You can click on dialer pad, select contacts, dial numbers, and experience a real incoming/outgoing Call Screen."
            }
            query.contains("message") || query.contains("sms") || query.contains("chat") -> {
                "To send SMS texts, open the Messaging app! You can type chat content, select which sim slot (Slot 1 or 2) to send from, and see automated chat answers."
            }
            query.contains("help") -> {
                "I am here to guide you around your Oppo A9 phone system! Try: 'What are the specs?', 'How to activate SIM?', 'Snapping photos' or search any web query."
            }
            else -> {
                "Google Search results for '$prompt':\nHere is what I found on the web: This Oppo A9 Simulator allows complete SIM network simulation, dual sims, contacts, sms chats, live camera, and more. Connect your Gemini API Key in the Secrets panel to fully power me with conversational AI!"
            }
        }
    }
}
