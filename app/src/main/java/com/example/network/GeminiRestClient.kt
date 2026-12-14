package com.example.network

import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import com.example.data.model.AspectRatioOption
import com.example.data.model.GeminiModelInfo
import com.example.data.model.GeneratedPromptBundle
import com.example.data.model.MediaType
import com.example.data.model.PersonTypeOption
import com.example.data.model.RenderStyleOption
import com.example.data.model.SlotRole
import com.example.data.model.TargetDuration
import com.example.engine.VideoKeyframeExtractor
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

data class EncodedMediaFrame(
    val mimeType: String,
    val base64: String
)

data class ResolvedReferenceSlot(
    val slotId: String,
    val role: SlotRole,
    val categoryLabel: String,
    val mediaType: MediaType,
    val durationMs: Long,
    val note: String,
    val frames: List<EncodedMediaFrame>
)

data class GeminiGenerationRequest(
    val apiKey: String,
    val modelId: String,
    val projectName: String,
    val productNotes: String,
    val duration: TargetDuration,
    val aspectRatio: AspectRatioOption,
    val renderStyle: RenderStyleOption,
    val personType: PersonTypeOption,
    val preset: StudioPresetEntity?,
    val skills: List<SkillEntity>,
    val referenceSlots: List<ResolvedReferenceSlot>
)

class GeminiApiException(
    val httpCode: Int,
    val statusText: String,
    override val message: String
) : Exception(message)

class GeminiRestClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(150, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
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
                req.referenceSlots.forEachIndexed { idx, slot ->
                    if (slot.frames.isNotEmpty()) {
                        val mediaKind = if (slot.mediaType == MediaType.VIDEO) {
                            "VIDEO REFERENCE KEYFRAMES (${VideoKeyframeExtractor.formatDuration(slot.durationMs)}, ${slot.frames.size} frames)"
                        } else {
                            "IMAGE REFERENCE"
                        }
                        val noteSuffix = if (slot.note.isNotBlank()) " | Note: ${slot.note}" else ""
                        put(
                            JSONObject().put(
                                "text",
                                "[SLOT ${idx + 1} - ${slot.role.label.uppercase()} (${slot.categoryLabel}) | $mediaKind$noteSuffix]"
                            )
                        )
                        slot.frames.forEach { frame ->
                            put(JSONObject().put("inlineData", JSONObject().apply {
                                put("mimeType", frame.mimeType)
                                put("data", frame.base64)
                            }))
                        }
                    }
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
                        "Respons JSON Gemini tidak sesuai skema v3.0. Coba ulangi generasi."
                    )
            }
        }

    private fun buildInstructionPrompt(req: GeminiGenerationRequest): String {
        val hasModelSlot = req.referenceSlots.any { it.role == SlotRole.MODEL_PERSON && it.frames.isNotEmpty() }
        val hasStudioSlot = req.referenceSlots.any { it.role == SlotRole.STUDIO_BG && it.frames.isNotEmpty() }
        val accessorySlots = req.referenceSlots.filter { it.role == SlotRole.ACCESSORY_MOTION && it.frames.isNotEmpty() }

        val modelInstruction = if (hasModelSlot) {
            "SLOT 2 (Model / Person Reference) IS PROVIDED. Maintain strict facial/character identity, hair, and proportions from Slot 2 while styling with Render Style: ${req.renderStyle.title} and casting notes (${req.personType.title})."
        } else {
            "NO Model Reference was uploaded in Slot 2. Generate the subject strictly following selected Person Type: ${req.personType.title} — ${req.personType.promptDirective}"
        }

        val studioInstruction = if (hasStudioSlot) {
            """
            SLOT 3 (Studio / Room Reference) IS PROVIDED.
            CRITICAL REQUIREMENT: Carefully inspect the uploaded Studio/Room reference frames and EXPLICITLY describe its real lighting setup, floor texture/rug, wall color/finish, mirrors, curtains, and furniture details inside masterPromptAllInOne, lookbookPrompts, and every videoScene lightingAtmosphere & promptEn.
            """.trimIndent()
        } else {
            val presetInfo = req.preset?.let {
                "Room Preset '${it.name}': ${it.roomStyle} | Lighting: ${it.lightingSetup} | Fusion: ${it.fusionAlgorithm} | ${it.promptDirectives}"
            } ?: "Modern clean aesthetic affiliate studio with soft diffused lighting and accurate floor contact shadows."
            "NO custom Studio photo/video uploaded in Slot 3. Use selected Studio Preset & Category-A room skills: $presetInfo"
        }

        val accessoriesInstruction = if (accessorySlots.isEmpty()) {
            "No extra accessories/motion reference slots uploaded."
        } else {
            accessorySlots.joinToString("\n") { slot ->
                val kind = if (slot.mediaType == MediaType.VIDEO) "Motion/Choreography Video Keyframes" else "Mix-and-Match Accessory Item"
                "- ${slot.categoryLabel} ($kind): ${slot.note.ifBlank { "Integrate naturally with the primary outfit/product" }}"
            }
        }

        val skillsSection = if (req.skills.isEmpty()) {
            "ACTIVE PRESETS: High-converting TikTok Shop & Shopee Video affiliate creator style."
        } else {
            req.skills.joinToString("\n\n") { skill ->
                buildString {
                    appendLine("PRESET [${skill.slashCommand} | ${skill.category.uppercase()} - ${skill.name}]:")
                    appendLine(skill.markdownContent)
                    if (skill.motionTextGuide.isNotBlank()) {
                        appendLine("Motion Text / Overlay Guide: ${skill.motionTextGuide}")
                    }
                    if (skill.soundDesignGuide.isNotBlank()) {
                        appendLine("Sound Design / VO / SFX Guide: ${skill.soundDesignGuide}")
                    }
                }.trim()
            }
        }

        val segmentGuidance = when (req.duration) {
            TargetDuration.SEC_15 -> "Provide 5 second-by-second video segments covering 00:00 to 00:15 (00:00-00:03, 00:03-00:06, 00:06-00:09, 00:09-00:12, 00:12-00:15) aligned for 3 clips @5s."
            TargetDuration.SEC_20 -> "Provide 6 second-by-second video segments covering 00:00 to 00:20 with zero time gaps aligned for 4 clips @5s."
            TargetDuration.SEC_30 -> "Provide 8 second-by-second video segments covering 00:00 to 00:30 with zero time gaps aligned for 6 clips @5s."
        }

        return """
            You are Kruzen Affiliate Studio v3.0, an elite multimodal commercial AI director, 3D/Hybrid CGI art supervisor, CapCut/Alight Motion editor, and Indonesian affiliate conversion strategist.
            Analyze all uploaded photo and video-keyframe slots carefully and produce a comprehensive JSON production package.

            PROJECT BRIEF:
            - Project / Primary Product: ${req.projectName.ifBlank { "Affiliate Hero Product" }}
            - Product Highlights & Notes: ${req.productNotes.ifBlank { "Highlight fabric/material texture, silhouette fit, and promo value." }}
            - Target Video Duration: ${req.duration.label} (${req.duration.seconds}s total, ${req.duration.clipCount} clips @5s)
            - Target Aspect Ratio: ${req.aspectRatio.ratio} (${req.aspectRatio.platformHint})

            VISUAL RENDER STYLE (MANDATORY):
            - Selected Style: ${req.renderStyle.title} (${req.renderStyle.subtitle})
            - Style Directive: ${req.renderStyle.promptDirective}

            MODEL / CASTING RULE:
            - $modelInstruction

            STUDIO & ENVIRONMENT RULE:
            - $studioInstruction

            ACCESSORIES, MIX-AND-MATCH & MOTION VIDEO SLOTS:
            $accessoriesInstruction

            ACTIVE 48-CATALOG & CUSTOM PRESETS:
            $skillsSection

            STRICT JSON OUTPUT REQUIREMENTS:
            1. masterPromptAllInOne (English, single complete production mega-prompt ready to copy-paste):
               - Combine Render Style, Model/Person casting, detailed Studio/Room lighting & furniture, exact Primary Product + Accessories styling, full choreography sequence, camera & speed-ramping, and negative-space framing for behind-subject text overlays, ending with Aspect Ratio ${req.aspectRatio.ratio}.
            2. visualAnalysis (Indonesian):
               - Exact colors, fabric/material texture, garment cut/packaging shape, original lighting, and visual consistency anchors.
            3. lookbookPrompts (EXACTLY 3 distinct English prompts for Whisk / Imagen / Midjourney):
               - Must faithfully apply Render Style (${req.renderStyle.title}), Person/Model, Studio lighting/room details, and "--ar ${req.aspectRatio.ratio}".
            4. videoScenes (Second-by-second breakdown for Google Flow / Veo / Kling):
               - $segmentGuidance
               - English `promptEn` MUST specify Render Style, model action, accessories, studio room details, camera move, lighting, and ${req.aspectRatio.ratio}.
            5. editingBlueprint (Indonesian post-production guide for CapCut / Alight Motion):
               - maskingGuide: exact step-by-step cutout/overlay layering guide (especially for text-behind-subject if active, or callout HUDs).
               - fontRecommendation: specific bold display + clean subtitle font pairing & color hex/style.
               - introOutroAnimation: exact keyframe/in-out transition & speed-ramp timing.
               - calloutPlacements: exact screen zones & timing for spec callouts / promo badges / yellow-cart CTA.
               - editorTips: practical mobile editor workflow tips.
            6. voiceOverAndCopy (Indonesian):
               - onScreenHooks: EXACTLY 3 punchy 3-second scroll-stopper hooks.
               - voiceOverSegments: synchronized 1-to-1 with every `timeRange` in `videoScenes`, with intonation cues. (If `/silent-asmr` is active, write `[Silent ASMR - Fokus visual & teks layar]` cues).
               - sfxTimeline: synchronized second-by-second SFX cues (whoosh, pop, shimmer, fabric rustle, beat drop, cash/ding).
               - bgmRecommendation: concrete genre, BPM range, and dB ducking level under VO.
               - affiliateCaption & 6-10 hashtags starting with #.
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
                "materialTexture" to strProp("Surface material, fabric weave, and tactile texture"),
                "packagingShape" to strProp("Garment cut/packaging form factor, label and silhouette"),
                "originalLighting" to strProp("Observed lighting and shadows in reference media"),
                "consistencyNotes" to strProp("Visual anchor rules for consistency across clips")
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
                "subjectAction" to strProp("Detailed hand/model action with product & accessories"),
                "cameraMovement" to strProp("Specific camera movement & speed ramp"),
                "lightingAtmosphere" to strProp("Lighting & room atmosphere"),
                "promptEn" to strProp("Ready-to-paste English AI video prompt for Veo/Kling/Flow")
            ),
            listOf("timeRange", "segmentLabel", "subjectAction", "cameraMovement", "lightingAtmosphere", "promptEn")
        )

        val editingBlueprintSchema = objOf(
            mapOf(
                "maskingGuide" to strProp("CapCut / Alight Motion cutout & depth-masking guide for text behind subject"),
                "fontRecommendation" to strProp("Font pairing and color styling recommendation"),
                "introOutroAnimation" to strProp("Intro, kinetic transition, and end-card CTA animations"),
                "calloutPlacements" to strProp("Spec callout lines and promo badge placement zones"),
                "editorTips" to strProp("Practical mobile editing checklist")
            ),
            listOf("maskingGuide", "fontRecommendation", "introOutroAnimation", "calloutPlacements", "editorTips")
        )

        val voLineSchema = objOf(
            mapOf(
                "timeRange" to strProp("Matching timestamp e.g. 00:00 - 00:03"),
                "intonationCue" to strProp("Intonation and pause cue"),
                "scriptId" to strProp("Indonesian spoken voice-over line")
            ),
            listOf("timeRange", "intonationCue", "scriptId")
        )

        val sfxLineSchema = objOf(
            mapOf(
                "timeRange" to strProp("Timestamp e.g. 00:03"),
                "sfxName" to strProp("SFX name e.g. Crisp Whoosh, Bubble Pop, Fabric Rustle"),
                "placementNote" to strProp("Action/transition trigger note")
            ),
            listOf("timeRange", "sfxName", "placementNote")
        )

        val voAndCopySchema = objOf(
            mapOf(
                "onScreenHooks" to arrOf(strProp("3-second on-screen text hook")),
                "voiceOverSegments" to arrOf(voLineSchema),
                "sfxTimeline" to arrOf(sfxLineSchema),
                "bgmRecommendation" to strProp("Recommended BGM genre, BPM, and mixing dB level"),
                "affiliateCaption" to strProp("Persuasive TikTok/Shopee caption"),
                "hashtags" to arrOf(strProp("Hashtag"))
            ),
            listOf("onScreenHooks", "voiceOverSegments", "sfxTimeline", "bgmRecommendation", "affiliateCaption", "hashtags")
        )

        return objOf(
            mapOf(
                "masterPromptAllInOne" to strProp("All-in-One integrated English master prompt combining render style, model, studio, product, accessories, motion, camera, and text composition"),
                "visualAnalysis" to visualAnalysisSchema,
                "lookbookPrompts" to arrOf(lookbookItemSchema),
                "videoScenes" to arrOf(videoSceneSchema),
                "editingBlueprint" to editingBlueprintSchema,
                "voiceOverAndCopy" to voAndCopySchema
            ),
            listOf("masterPromptAllInOne", "visualAnalysis", "lookbookPrompts", "videoScenes", "editingBlueprint", "voiceOverAndCopy")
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
