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
        // Keep built-in latest defaults first if not overridden, or update metadata when synced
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
data class VoTimestampLine(
    val timeRange: String = "",
    val intonationCue: String = "",
    val scriptId: String = ""
)

@JsonClass(generateAdapter = true)
data class VoiceOverAndCopy(
    val onScreenHooks: List<String> = emptyList(),
    val voiceOverSegments: List<VoTimestampLine> = emptyList(),
    val affiliateCaption: String = "",
    val hashtags: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GeneratedPromptBundle(
    val visualAnalysis: VisualAnalysis = VisualAnalysis(),
    val lookbookPrompts: List<LookbookVariation> = emptyList(),
    val videoScenes: List<VideoSceneSegment> = emptyList(),
    val voiceOverAndCopy: VoiceOverAndCopy = VoiceOverAndCopy()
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
