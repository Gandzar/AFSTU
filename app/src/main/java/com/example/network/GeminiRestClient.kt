package com.example.network

import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import com.example.data.model.AspectRatioOption
import com.example.data.model.GeminiModelInfo
import com.example.data.model.GeneratedPromptBundle
import com.example.data.model.TargetDuration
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

data class GeminiGenerationRequest(
    val apiKey: String,
    val modelId: String,
    val projectName: String,
    val productNotes: String,
    val duration: TargetDuration,
    val aspectRatio: AspectRatioOption,
    val preset: StudioPresetEntity?,
    val skills: List<SkillEntity>,
    val productImageMime: String,
    val productImageBase64: String,
    val modelImageMime: String?,
    val modelImageBase64: String?
)

class GeminiApiException(
    val httpCode: Int,
    val statusText: String,
    override val message: String
) : Exception(message)

class GeminiRestClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val bundleAdapter = moshi.adapter(GeneratedPromptBundle::class.java)

    fun serializeBundle(bundle: GeneratedPromptBundle): String =
        bundleAdapter.toJson(bundle)

    fun deserializeBundle(json: String): GeneratedPromptBundle? =
        runCatching { bundleAdapter.fromJson(json) }.getOrNull()

    suspend fun testConnection(apiKey: String, modelId: String): String = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            throw GeminiApiException(0, "MISSING_KEY", "API Key belum diisi. Masukkan API Key Google AI Studio di Pengaturan.")
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$cleanKey"
        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", "Reply with only: OK"))
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("maxOutputTokens", 12)
                put("temperature", 0.0)
            })
        }

        val request = Request.Builder()
            .url(url)
            .post(bodyJson.toString().toRequestBody(JSON_MEDIA))
            .build()

        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw parseGeminiHttpError(response.code, raw)
            }
            val text = extractCandidateText(raw)
            "Koneksi berhasil ke $modelId (Respon: ${text.trim().ifBlank { "OK" }})"
        }
    }

    suspend fun fetchAvailableModels(apiKey: String): List<GeminiModelInfo> = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            throw GeminiApiException(
                0,
                "MISSING_KEY",
                "API Key belum diisi. Masukkan API Key Google AI Studio untuk menyinkronkan model."
            )
        }

        val collected = mutableListOf<GeminiModelInfo>()
        var nextPageToken: String? = null
        var pageCount = 0

        do {
            val urlBuilder = StringBuilder("https://generativelanguage.googleapis.com/v1beta/models?pageSize=100&key=$cleanKey")
            if (!nextPageToken.isNullOrBlank()) {
                urlBuilder.append("&pageToken=").append(java.net.URLEncoder.encode(nextPageToken, "UTF-8"))
            }

            val request = Request.Builder()
                .url(urlBuilder.toString())
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw parseGeminiHttpError(response.code, raw)
                }

                val root = JSONObject(raw)
                val modelsArr = root.optJSONArray("models")
                if (modelsArr != null) {
                    for (i in 0 until modelsArr.length()) {
                        val obj = modelsArr.optJSONObject(i) ?: continue
                        val methodsArr = obj.optJSONArray("supportedGenerationMethods")
                        var supportsGenerate = false
                        if (methodsArr != null) {
                            for (m in 0 until methodsArr.length()) {
                                if (methodsArr.optString(m) == "generateContent") {
                                    supportsGenerate = true
                                    break
                                }
                            }
                        }
                        if (!supportsGenerate) continue

                        val rawName = obj.optString("name")
                        val modelId = rawName.removePrefix("models/").trim()
                        if (modelId.isBlank()) continue

                        val displayName = obj.optString("displayName").ifBlank { modelId }
                        val description = obj.optString("description").trim()
                        val inputLimit = obj.optInt("inputTokenLimit", 0)

                        collected.add(
                            GeminiModelInfo(
                                modelId = modelId,
                                displayName = displayName,
                                subtitle = description.ifBlank { "Model multimodal generateContent" },
                                family = inferFamily(modelId),
                                inputTokenLimit = inputLimit,
                                isSyncedFromApi = true
                            )
                        )
                    }
                }
                nextPageToken = root.optString("nextPageToken").takeIf { it.isNotBlank() }
            }
            pageCount++
        } while (!nextPageToken.isNullOrBlank() && pageCount < 3)

        collected
            .distinctBy { it.modelId }
            .sortedWith(compareByDescending<GeminiModelInfo> { modelPriorityScore(it.modelId) }.thenBy { it.modelId })
    }

    private fun inferFamily(modelId: String): String {
        val lower = modelId.lowercase()
        return when {
            lower.contains("gemini-4") -> "Gemini 4"
            lower.contains("gemini-3") -> "Gemini 3"
            lower.contains("gemini-2") -> "Gemini 2"
            lower.contains("gemma") -> "Gemma"
            else -> "Gemini API"
        }
    }

    private fun modelPriorityScore(modelId: String): Int {
        val lower = modelId.lowercase()
        var score = 0
        if (lower.startsWith("gemini-4")) score += 400
        else if (lower.startsWith("gemini-3.8")) score += 380
        else if (lower.startsWith("gemini-3.5")) score += 350
        else if (lower.startsWith("gemini-3.1")) score += 310
        else if (lower.startsWith("gemini-3")) score += 300
        else if (lower.startsWith("gemini-2")) score += 200
        if (lower.contains("flash")) score += 20
        if (lower.contains("pro") || lower.contains("carbon") || lower.contains("neon") || lower.contains("hydrogen")) score += 15
        if (lower.contains("exp") || lower.contains("preview")) score -= 5
        return score
    }

    suspend fun generateAffiliatePrompts(req: GeminiGenerationRequest): GeneratedPromptBundle =
        withContext(Dispatchers.IO) {
            val cleanKey = req.apiKey.trim()
            if (cleanKey.isBlank()) {
                throw GeminiApiException(
                    0,
                    "MISSING_KEY",
                    "Gemini API Key belum diatur. Buka tab Pengaturan untuk mengisi API Key Anda."
                )
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/${req.modelId}:generateContent?key=$cleanKey"
            val promptText = buildInstructionPrompt(req)

            val partsArray = JSONArray().apply {
                put(JSONObject().put("text", promptText))
                put(JSONObject().put("text", "[IMAGE 1: MANDATORY PRODUCT REFERENCE PHOTO]"))
                put(JSONObject().put("inlineData", JSONObject().apply {
                    put("mimeType", req.productImageMime)
                    put("data", req.productImageBase64)
                }))
                if (!req.modelImageBase64.isNullOrBlank() && !req.modelImageMime.isNullOrBlank()) {
                    put(JSONObject().put("text", "[IMAGE 2: MODEL / FACE REFERENCE FOR CHARACTER CONSISTENCY]"))
                    put(JSONObject().put("inlineData", JSONObject().apply {
                        put("mimeType", req.modelImageMime)
                        put("data", req.modelImageBase64)
                    }))
                }
            }

            val payload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", partsArray)
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                    put("responseMimeType", "application/json")
                    put("responseSchema", buildResponseSchema())
                })
            }

            val request = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody(JSON_MEDIA))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw parseGeminiHttpError(response.code, raw)
                }
                val candidateText = extractCandidateText(raw)
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                bundleAdapter.fromJson(candidateText)
                    ?: throw GeminiApiException(
                        500,
                        "PARSE_ERROR",
                        "Respons JSON Gemini tidak sesuai skema. Coba ulangi generasi."
                    )
            }
        }

    private fun buildInstructionPrompt(req: GeminiGenerationRequest): String {
        val presetSection = req.preset?.let {
            """
            STUDIO & FUSION PRESET:
            - Name: ${it.name}
            - Room Style: ${it.roomStyle}
            - Lighting Setup: ${it.lightingSetup}
            - Fusion Algorithm: ${it.fusionAlgorithm}
            - Directives: ${it.promptDirectives}
            """.trimIndent()
        } ?: "STUDIO & FUSION PRESET: Clean modern editorial affiliate studio with natural soft key lighting."

        val skillsSection = if (req.skills.isEmpty()) {
            "ACTIVE SKILLS: Standard TikTok/Shopee high-converting affiliate creator style."
        } else {
            req.skills.joinToString("\n\n") { skill ->
                "SKILL [${skill.slashCommand} | ${skill.category.uppercase()} - ${skill.name}]:\n${skill.markdownContent}"
            }
        }

        val modelConsistencyInstruction = if (!req.modelImageBase64.isNullOrBlank()) {
            "IMAGE 2 (Model/Face Reference) IS PROVIDED. Maintain strict Character Consistency (facial structure, hairstyle, skin tone, and expression) in lookbook & video prompts whenever a person appears."
        } else {
            "No separate Model Reference photo was provided; follow selected skill rules (e.g. faceless hands-only POV or natural creator framing)."
        }

        val segmentGuidance = when (req.duration) {
            TargetDuration.SEC_15 -> "Provide 5 second-by-second video segments covering 00:00 to 00:15 (e.g., 00:00 - 00:03 [Hook Visual], 00:03 - 00:06 [Detail Tekstur & Bahan], 00:06 - 00:10 [Pemakaian / Demonstrasi], 00:10 - 00:13 [Transisi / Angle Dinamis], 00:13 - 00:15 [Closing & CTA]) aligned for 3 clips @5s."
            TargetDuration.SEC_20 -> "Provide 6 second-by-second video segments covering 00:00 to 00:20 aligned for 4 clips @5s with zero time gaps."
            TargetDuration.SEC_30 -> "Provide 8 second-by-second video segments covering 00:00 to 00:30 aligned for 6 clips @5s with zero time gaps."
        }

        return """
            You are Kruzen Affiliate Studio (AFSKIL Engine), an expert multimodal AI commercial director and affiliate conversion strategist.
            Analyze the uploaded product photo carefully (and model photo if provided) and generate a precision JSON production package.

            PROJECT INFO:
            - Product / Project Name: ${req.projectName.ifBlank { "Affiliate Hero Product" }}
            - Product Highlights / Notes: ${req.productNotes.ifBlank { "Highlight authentic texture, visual quality, and everyday value." }}
            - Target Video Duration: ${req.duration.label} (${req.duration.seconds} seconds total, ${req.duration.clipCount} clips @5s)
            - Target Aspect Ratio: ${req.aspectRatio.ratio} (${req.aspectRatio.platformHint})
            - Model Consistency: $modelConsistencyInstruction

            $presetSection

            $skillsSection

            STRICT OUTPUT REQUIREMENTS:
            1. visualAnalysis (in Indonesian, clear & technical):
               - dominantColors: exact observed color palette & accents on the product.
               - materialTexture: matte/glossy/glass/fabric/metallic texture details.
               - packagingShape: exact silhouette, cap/nozzle/stitching, label placement.
               - originalLighting: lighting direction & reflections observed in Image 1.
               - consistencyNotes: strict visual anchors to keep product identical across all prompts.
            2. lookbookPrompts (EXACTLY 3 distinct high-converting variations):
               - promptEn MUST be ultra-detailed English ready to paste into Whisk / Imagen / Midjourney, explicitly incorporating lens (e.g., 50mm f/2.0, 85mm macro), studio preset backdrop, lighting, fusion grounding, and "--ar ${req.aspectRatio.ratio}" / aspect ratio ${req.aspectRatio.ratio}.
            3. videoScenes (second-by-second breakdown for Google Flow / Veo / Kling):
               - $segmentGuidance
               - subjectAction (Indonesian): specific hand/model movement interacting with the product.
               - cameraMovement (Indonesian + technical term): e.g. Slow macro push-in, Smooth 30-degree orbit, Handheld natural shake, Speed-ramp whip-pan.
               - lightingAtmosphere (Indonesian): strictly following the selected Studio/Lighting preset.
               - promptEn (English): complete ready-to-paste AI video generator prompt per time segment including aspect ratio ${req.aspectRatio.ratio}, camera motion, subject action, lighting, and product fidelity.
            4. voiceOverAndCopy (Indonesian persuasive affiliate creator tone):
               - onScreenHooks: EXACTLY 3 punchy on-screen hook text options for the first 3 seconds.
               - voiceOverSegments: synchronized 1-to-1 with every timeRange in videoScenes, including intonationCue (e.g., "[Antusias, cepat]", "[Pelan & meyakinkan, jeda 0.5 dtk]") and natural spoken scriptId.
               - affiliateCaption: high-converting TikTok Shop / Shopee Video caption.
               - hashtags: 6-10 relevant hashtags starting with #.
        """.trimIndent()
    }

    private fun buildResponseSchema(): JSONObject {
        fun strProp(desc: String) = JSONObject().put("type", "STRING").put("description", desc)
        fun arrOf(itemSchema: JSONObject) = JSONObject().put("type", "ARRAY").put("items", itemSchema)
        fun objOf(props: Map<String, JSONObject>, req: List<String>) = JSONObject().apply {
            put("type", "OBJECT")
            put("properties", JSONObject().apply { props.forEach { (k, v) -> put(k, v) } })
            put("required", JSONArray(req))
        }

        val visualAnalysisSchema = objOf(
            mapOf(
                "dominantColors" to strProp("Observed dominant colors and brand accents"),
                "materialTexture" to strProp("Surface material and tactile texture"),
                "packagingShape" to strProp("Packaging form factor, label and silhouette"),
                "originalLighting" to strProp("Observed lighting and shadows in product photo"),
                "consistencyNotes" to strProp("Visual anchor rules for consistency")
            ),
            listOf("dominantColors", "materialTexture", "packagingShape", "originalLighting", "consistencyNotes")
        )

        val lookbookItemSchema = objOf(
            mapOf(
                "title" to strProp("Short variation title"),
                "lensAndFraming" to strProp("Lens focal length and framing"),
                "lightingSetup" to strProp("Studio lighting setup"),
                "promptEn" to strProp("Detailed English prompt ready for Whisk/Imagen/Midjourney")
            ),
            listOf("title", "lensAndFraming", "lightingSetup", "promptEn")
        )

        val videoSceneSchema = objOf(
            mapOf(
                "timeRange" to strProp("Second-by-second timestamp e.g. 00:00 - 00:03"),
                "segmentLabel" to strProp("Segment role e.g. Hook Visual"),
                "subjectAction" to strProp("Detailed hand/model action with product"),
                "cameraMovement" to strProp("Specific camera movement"),
                "lightingAtmosphere" to strProp("Lighting & mood following preset"),
                "promptEn" to strProp("Ready-to-paste English AI video prompt for Veo/Kling/Flow")
            ),
            listOf("timeRange", "segmentLabel", "subjectAction", "cameraMovement", "lightingAtmosphere", "promptEn")
        )

        val voLineSchema = objOf(
            mapOf(
                "timeRange" to strProp("Matching timestamp e.g. 00:00 - 00:03"),
                "intonationCue" to strProp("Intonation and pause cue"),
                "scriptId" to strProp("Indonesian spoken voice-over line")
            ),
            listOf("timeRange", "intonationCue", "scriptId")
        )

        val voAndCopySchema = objOf(
            mapOf(
                "onScreenHooks" to arrOf(strProp("3-second on-screen text hook")),
                "voiceOverSegments" to arrOf(voLineSchema),
                "affiliateCaption" to strProp("Persuasive TikTok/Shopee caption"),
                "hashtags" to arrOf(strProp("Hashtag"))
            ),
            listOf("onScreenHooks", "voiceOverSegments", "affiliateCaption", "hashtags")
        )

        return objOf(
            mapOf(
                "visualAnalysis" to visualAnalysisSchema,
                "lookbookPrompts" to arrOf(lookbookItemSchema),
                "videoScenes" to arrOf(videoSceneSchema),
                "voiceOverAndCopy" to voAndCopySchema
            ),
            listOf("visualAnalysis", "lookbookPrompts", "videoScenes", "voiceOverAndCopy")
        )
    }

    private fun extractCandidateText(rawJson: String): String {
        val root = JSONObject(rawJson)
        val candidates = root.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            val blockReason = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            throw GeminiApiException(
                422,
                "EMPTY_CANDIDATE",
                if (blockReason.isNotBlank()) "Permintaan diblokir filter keamanan ($blockReason)."
                else "Gemini tidak mengembalikan respons teks."
            )
        }
        val first = candidates.getJSONObject(0)
        val parts = first.optJSONObject("content")?.optJSONArray("parts")
        val sb = StringBuilder()
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val t = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (t.isNotBlank()) sb.append(t)
            }
        }
        return sb.toString()
    }

    private fun parseGeminiHttpError(code: Int, rawBody: String): GeminiApiException {
        val parsed = runCatching {
            val err = JSONObject(rawBody).optJSONObject("error")
            val msg = err?.optString("message").orEmpty()
            val status = err?.optString("status").orEmpty()
            status to msg
        }.getOrNull()

        val statusText = parsed?.first?.ifBlank { "HTTP_$code" } ?: "HTTP_$code"
        val rawMsg = parsed?.second.orEmpty()

        val friendly = when {
            code == 400 && rawMsg.contains("API key", ignoreCase = true) ->
                "API Key tidak valid. Periksa kembali key AIza… Anda di tab Pengaturan."
            code == 403 ->
                "Akses ditolak (403). Pastikan Gemini API aktif dan API Key memiliki izin yang benar."
            code == 429 || statusText == "RESOURCE_EXHAUSTED" ->
                "Kuota / Rate Limit Gemini API tercapai (429). Tunggu sebentar atau ganti ke model Flash terbaru (gemini-3.8-flash / gemini-3.5-flash-lite)."
            code == 404 ->
                "Model tidak ditemukan atau sudah tidak aktif (404). Tekan 'Sinkronkan API' di Pengaturan untuk memilih model terbaru."
            rawMsg.isNotBlank() -> "Error Gemini ($code): $rawMsg"
            else -> "Gagal menghubungi Gemini API (HTTP $code)."
        }
        return GeminiApiException(code, statusText, friendly)
    }

    companion object {
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    }
}
