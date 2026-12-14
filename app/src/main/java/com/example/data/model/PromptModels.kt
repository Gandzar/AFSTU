package com.example.data.model

import com.squareup.moshi.JsonClass

enum class TargetDuration(
    val label: String,
    val shortLabel: String,
    val seconds: Int,
    val clipCount: Int
) {
    SEC_15("15 Detik (3 Klip @5dtk)", "15 Detik", 15, 3),
    SEC_20("20 Detik (4 Klip @5dtk)", "20 Detik", 20, 4),
    SEC_30("30 Detik (6 Klip @5dtk)", "30 Detik", 30, 6);

    companion object {
        fun fromName(value: String): TargetDuration =
            entries.firstOrNull { it.name == value } ?: SEC_15
    }
}

enum class AspectRatioOption(
    val ratio: String,
    val platformHint: String
) {
    RATIO_9_16("9:16", "TikTok / Reels / Shorts"),
    RATIO_1_1("1:1", "Katalog / Feed"),
    RATIO_16_9("16:9", "YouTube / Landscape");

    companion object {
        fun fromRatio(value: String): AspectRatioOption =
            entries.firstOrNull { it.ratio == value } ?: RATIO_9_16
    }
}

enum class RenderStyleOption(
    val key: String,
    val title: String,
    val subtitle: String,
    val promptDirective: String
) {
    REALISTIC_HUMAN(
        "REALISTIC_HUMAN",
        "Manusia Asli",
        "Hyper-Realistic Smartphone / Studio Camera",
        "Hyper-realistic live-action smartphone & commercial studio photography/video, authentic skin pores, natural fabric weave, real optical depth of field, physically accurate floor contact shadows."
    ),
    CGI_3D_UE5(
        "CGI_3D_UE5",
        "3D Asli / UE5 CGI",
        "Unreal Engine 5 Photorealistic CGI",
        "Unreal Engine 5 photorealistic 3D CGI render, Lumen global illumination, ray-traced reflections, physically-based fabric shaders, crisp contact shadows."
    ),
    ANIME_3D_STYLISED(
        "ANIME_3D_STYLISED",
        "3D Anime Stylised",
        "Blender / Hoyoverse / Pixar-Anime 3D Render",
        "High-end 3D stylised anime render (Blender / Hoyoverse / Pixar-Anime aesthetic), clean cel-shaded specular highlights, expressive stylized proportions, accurate studio lighting and grounded floor contact shadows."
    ),
    HYBRID_2D_IN_REAL_STUDIO(
        "HYBRID_2D_IN_REAL_STUDIO",
        "Hybrid 2D Anime + Studio Nyata",
        "Karakter 2D anime clean berpadu latar kamar foto realistis",
        "Mixed-media hybrid composition: crisp 2D clean-line anime character integrated seamlessly inside a photorealistic real-world studio room with matching environmental lighting bounce and natural cast shadows on the floor."
    ),
    HYBRID_ANIME_HEAD_REAL_BODY(
        "HYBRID_ANIME_HEAD_REAL_BODY",
        "Hybrid Kepala Anime + Tubuh Asli",
        "Wajah & rambut anime menyatu mulus dengan tubuh & baju nyata",
        "Seamless hybrid aesthetic: expressive stylized anime head, face, and hair blended cleanly onto realistic human body proportions wearing photorealistic real-world fabric textures and true garment drape."
    );

    companion object {
        fun fromKey(key: String): RenderStyleOption =
            entries.firstOrNull { it.key == key } ?: REALISTIC_HUMAN
    }
}

enum class PersonTypeOption(
    val key: String,
    val title: String,
    val subtitle: String,
    val promptDirective: String
) {
    INDO_CASUAL_GIRL(
        "INDO_CASUAL_GIRL",
        "Cewek Indo Casual-Aesthetic",
        "Rambut terurai/ikat setengah, proporsi natural",
        "Young Indonesian woman, casual-aesthetic styling, soft half-up or loose natural dark hair, warm natural skin tone, friendly relatable creator posture."
    ),
    INDO_CLEAN_GUY(
        "INDO_CLEAN_GUY",
        "Cowok Indo Clean-Streetwear",
        "Proporsi atletis/casual, gaya santai",
        "Young Indonesian man, clean-streetwear look, athletic-casual proportions, neat modern haircut, relaxed confident posture."
    ),
    HIJABERS_MINIMALIST(
        "HIJABERS_MINIMALIST",
        "Hijabers Modern Minimalist",
        "Styling hijab rapi, siluet modest anggun",
        "Young Indonesian hijabi woman, modern minimalist draped hijab, neat modest silhouette, graceful natural hand gestures."
    ),
    ANIME_VTUBER(
        "ANIME_VTUBER",
        "Karakter Anime / VTuber",
        "Ekspresif, mata berbinar, gestur lincah",
        "Expressive anime / VTuber character, sparkling detailed eyes, dynamic hair movement, lively energetic idol/creator gestures."
    ),
    FACELESS_NECK_DOWN(
        "FACELESS_NECK_DOWN",
        "Faceless / Neck-Down Mirror POV",
        "Leher ke bawah di depan cermin berdiri, satu tangan pegang HP",
        "Faceless neck-down mirror POV framing in front of a full-length standing mirror: one hand naturally holding a smartphone at chest height, the other hand interacting directly with the garment, fabric, or product."
    );

    companion object {
        fun fromKey(key: String): PersonTypeOption =
            entries.firstOrNull { it.key == key } ?: INDO_CASUAL_GIRL
    }
}

enum class PresetCategory(
    val code: String,
    val displayTitle: String,
    val shortTitle: String,
    val folderKey: String
) {
    STUDIO_BG("A", "Studio & Latar", "Studio", "studio"),
    MOTION_CHOREO("B", "Gerakan & Koreografi", "Gerakan", "motion"),
    TEXT_MOTION("C", "Teks Animasi & Motion", "Teks & HUD", "text_motion"),
    CAMERA_EDIT("D", "Kamera & Editan Pro", "Kamera", "camera"),
    LIGHTING_TEXTURE("E", "Pencahayaan & Tekstur", "Lighting", "lighting"),
    AUDIO_SFX("F", "Suara, VO & SFX", "Audio & SFX", "audio");

    companion object {
        fun fromFolderOrCode(raw: String): PresetCategory? {
            val lower = raw.trim().lowercase()
            return entries.firstOrNull {
                it.folderKey == lower || it.code.lowercase() == lower
            } ?: when (lower) {
                "pose", "action", "outfit", "product" -> MOTION_CHOREO
                "transition", "speed", "jj" -> CAMERA_EDIT
                "voice", "hook", "copy", "silent" -> AUDIO_SFX
                "faceless", "faceswap" -> MOTION_CHOREO
                else -> null
            }
        }
    }
}

enum class SlotRole(
    val label: String,
    val isMandatory: Boolean
) {
    PRIMARY_PRODUCT("Produk Utama", true),
    MODEL_PERSON("Model / Orang", false),
    STUDIO_BG("Studio / Latar", false),
    ACCESSORY_MOTION("Aksesoris / Gerakan", false)
}

enum class MediaType {
    IMAGE,
    VIDEO
}

@JsonClass(generateAdapter = true)
data class ReferenceSlotItem(
    val slotId: String,
    val role: SlotRole,
    val categoryLabel: String,
    val mediaType: MediaType = MediaType.IMAGE,
    val localMediaPath: String = "",
    val thumbnailPath: String = "",
    val keyframePaths: List<String> = emptyList(),
    val durationMs: Long = 0L,
    val metaText: String = "",
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class GeminiModelInfo(
    val modelId: String,
    val displayName: String,
    val subtitle: String = "",
    val family: String = "",
    val inputTokenLimit: Int = 0,
    val isSyncedFromApi: Boolean = false
)

object GeminiModelCatalog {
    const val DEFAULT_MODEL_ID = "gemini-3.8-flash"

    private val legacyDeprecatedIds = setOf(
        "gemini-2.5-flash",
        "gemini-2.5-pro",
        "gemini-2.0-flash",
        "gemini-1.5-flash",
        "gemini-1.5-pro",
        "gemini-3.7-flash"
    )

    val builtInLatestModels: List<GeminiModelInfo> = listOf(
        GeminiModelInfo(
            modelId = "gemini-3.8-flash",
            displayName = "Gemini 3.8 Flash",
            subtitle = "Cepat, cerdas & hemat kuota (Rekomendasi)",
            family = "Gemini 3.8",
            inputTokenLimit = 1048576
        ),
        GeminiModelInfo(
            modelId = "gemini-3.5-flash-lite",
            displayName = "Gemini 3.5 Flash-Lite",
            subtitle = "Latensi terendah & paling hemat kuota",
            family = "Gemini 3.5",
            inputTokenLimit = 1048576
        ),
        GeminiModelInfo(
            modelId = "gemini-3.1-pro",
            displayName = "Gemini 3.1 Pro",
            subtitle = "Penalaran & copywriting mendalam seri 3",
            family = "Gemini 3.1",
            inputTokenLimit = 1048576
        ),
        GeminiModelInfo(
            modelId = "gemini-4-hydrogen",
            displayName = "Gemini 4 Hydrogen",
            subtitle = "Seimbang untuk multimodal berat & output panjang",
            family = "Gemini 4",
            inputTokenLimit = 1048576
        ),
        GeminiModelInfo(
            modelId = "gemini-4-neon",
            displayName = "Gemini 4 Neon",
            subtitle = "Orkestrasi kompleks & akurasi detail tinggi",
            family = "Gemini 4",
            inputTokenLimit = 1048576
        ),
        GeminiModelInfo(
            modelId = "gemini-4-carbon",
            displayName = "Gemini 4 Carbon",
            subtitle = "Flagship penalaran terdalam & analisis produk kompleks",
            family = "Gemini 4",
            inputTokenLimit = 1048576
        )
    )

    fun normalizeModelId(rawId: String): String {
        val clean = rawId.trim().removePrefix("models/")
        if (clean.isBlank() || legacyDeprecatedIds.contains(clean)) {
            return DEFAULT_MODEL_ID
        }
        return clean
    }

    fun mergeWithBuiltIn(synced: List<GeminiModelInfo>): List<GeminiModelInfo> {
        val byId = LinkedHashMap<String, GeminiModelInfo>()
        val syncedMap = synced.associateBy { it.modelId }
        builtInLatestModels.forEach { builtIn ->
            val live = syncedMap[builtIn.modelId]
            byId[builtIn.modelId] = if (live != null) {
                builtIn.copy(
                    displayName = live.displayName.ifBlank { builtIn.displayName },
                    subtitle = live.subtitle.ifBlank { builtIn.subtitle },
                    inputTokenLimit = if (live.inputTokenLimit > 0) live.inputTokenLimit else builtIn.inputTokenLimit,
                    isSyncedFromApi = true
                )
            } else builtIn
        }
        synced.forEach { live ->
            if (!byId.containsKey(live.modelId)) {
                byId[live.modelId] = live
            }
        }
        return byId.values.toList()
    }

    fun resolveSelectedModel(modelId: String, available: List<GeminiModelInfo>): GeminiModelInfo {
        val normalized = normalizeModelId(modelId)
        return available.firstOrNull { it.modelId == normalized }
            ?: GeminiModelInfo(
                modelId = normalized,
                displayName = normalized,
                subtitle = "Model ID kustom",
                family = "Custom",
                isSyncedFromApi = false
            )
    }
}

@JsonClass(generateAdapter = true)
data class VisualAnalysis(
    val dominantColors: String = "",
    val materialTexture: String = "",
    val packagingShape: String = "",
    val originalLighting: String = "",
    val consistencyNotes: String = ""
)

@JsonClass(generateAdapter = true)
data class LookbookVariation(
    val title: String = "",
    val lensAndFraming: String = "",
    val lightingSetup: String = "",
    val promptEn: String = ""
)

@JsonClass(generateAdapter = true)
data class VideoSceneSegment(
    val timeRange: String = "",
    val segmentLabel: String = "",
    val subjectAction: String = "",
    val cameraMovement: String = "",
    val lightingAtmosphere: String = "",
    val promptEn: String = ""
)

@JsonClass(generateAdapter = true)
data class EditingBlueprint(
    val maskingGuide: String = "",
    val fontRecommendation: String = "",
    val introOutroAnimation: String = "",
    val calloutPlacements: String = "",
    val editorTips: String = ""
)

@JsonClass(generateAdapter = true)
data class VoTimestampLine(
    val timeRange: String = "",
    val intonationCue: String = "",
    val scriptId: String = ""
)

@JsonClass(generateAdapter = true)
data class SfxCueLine(
    val timeRange: String = "",
    val sfxName: String = "",
    val placementNote: String = ""
)

@JsonClass(generateAdapter = true)
data class VoiceOverAndCopy(
    val onScreenHooks: List<String> = emptyList(),
    val voiceOverSegments: List<VoTimestampLine> = emptyList(),
    val sfxTimeline: List<SfxCueLine> = emptyList(),
    val bgmRecommendation: String = "",
    val affiliateCaption: String = "",
    val hashtags: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GeneratedPromptBundle(
    val masterPromptAllInOne: String = "",
    val visualAnalysis: VisualAnalysis = VisualAnalysis(),
    val lookbookPrompts: List<LookbookVariation> = emptyList(),
    val videoScenes: List<VideoSceneSegment> = emptyList(),
    val editingBlueprint: EditingBlueprint = EditingBlueprint(),
    val voiceOverAndCopy: VoiceOverAndCopy = VoiceOverAndCopy()
)

@JsonClass(generateAdapter = true)
data class TemplateJsonItem(
    val id: String = "",
    val name: String = "",
    val iconKey: String = "auto_awesome",
    val category: String = "studio",
    val slashCommand: String = "",
    val summary: String = "",
    val renderStyleKey: String = "",
    val personTypeKey: String = "",
    val studioPresetId: String = "",
    val promptInstructions: String = "",
    val motionTextGuide: String = "",
    val soundDesignGuide: String = "",
    val isCustom: Boolean = true
)

@JsonClass(generateAdapter = true)
data class TemplatePackJson(
    val app: String = "Kruzen Affiliate Studio",
    val schemaVersion: Int = 3,
    val exportedAt: Long = 0L,
    val templates: List<TemplateJsonItem> = emptyList()
)

data class ApiLogEntry(
    val id: Long,
    val timestampFormatted: String,
    val level: LogLevel,
    val title: String,
    val detail: String
)

enum class LogLevel {
    INFO, SUCCESS, WARNING, ERROR
}
