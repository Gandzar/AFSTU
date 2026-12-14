package com.example

import com.example.data.local.DefaultAfskilLibrary
import com.example.data.model.GeminiModelCatalog
import com.example.data.model.PersonTypeOption
import com.example.data.model.PresetCategory
import com.example.data.model.RenderStyleOption
import com.example.data.model.TemplateJsonItem
import com.example.data.model.TemplatePackJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun verify_v3_preset_catalog_and_casting_counts() {
        val skills = DefaultAfskilLibrary.defaultSkills()
        assertEquals(48, skills.size)
        assertEquals(10, skills.count { it.category == PresetCategory.STUDIO_BG.folderKey })
        assertEquals(12, skills.count { it.category == PresetCategory.MOTION_CHOREO.folderKey })
        assertEquals(8, skills.count { it.category == PresetCategory.TEXT_MOTION.folderKey })
        assertEquals(8, skills.count { it.category == PresetCategory.CAMERA_EDIT.folderKey })
        assertEquals(4, skills.count { it.category == PresetCategory.LIGHTING_TEXTURE.folderKey })
        assertEquals(6, skills.count { it.category == PresetCategory.AUDIO_SFX.folderKey })
        assertEquals(48, skills.map { it.slashCommand }.distinct().size)

        assertEquals(10, DefaultAfskilLibrary.defaultPresets().size)
        assertEquals(5, RenderStyleOption.entries.size)
        assertEquals(5, PersonTypeOption.entries.size)
        assertEquals("gemini-3.8-flash", GeminiModelCatalog.DEFAULT_MODEL_ID)
    }

    @Test
    fun verify_template_pack_moshi_roundtrip() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(TemplatePackJson::class.java)
        val builtIn = DefaultAfskilLibrary.defaultSkills()
        val pack = TemplatePackJson(
            templates = builtIn.map {
                TemplateJsonItem(
                    id = it.id,
                    name = it.name,
                    iconKey = it.iconKey,
                    category = it.category,
                    slashCommand = it.slashCommand,
                    summary = it.summary,
                    promptInstructions = it.markdownContent,
                    motionTextGuide = it.motionTextGuide,
                    soundDesignGuide = it.soundDesignGuide,
                    isCustom = false
                )
            }
        )
        val json = adapter.toJson(pack)
        val parsed = adapter.fromJson(json)
        assertEquals(48, parsed?.templates?.size)
        assertTrue(parsed?.templates?.any { it.slashCommand == "/text-behind-subject" } == true)
    }
}
