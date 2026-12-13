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

enum class GeminiModelOption(
    val modelId: String,
    val displayName: String,
    val subtitle: String
) {
    FLASH("gemini-2.5-flash", "Gemini 2.5 Flash", "Cepat, responsif & hemat kuota"),
    PRO("gemini-2.5-pro", "Gemini 2.5 Pro", "Analisis visual & storytelling mendalam");

    companion object {
        fun fromModelId(id: String): GeminiModelOption =
            entries.firstOrNull { it.modelId == id } ?: FLASH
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
