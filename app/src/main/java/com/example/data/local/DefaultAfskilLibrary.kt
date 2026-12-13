package com.example.data.local

object DefaultAfskilLibrary {

    val supportedSkillCategories = listOf(
        "studio", "camera", "lighting", "pose", "action",
        "faceless", "faceswap", "jj", "silent", "voice",
        "hook", "copy", "outfit", "product", "speed", "transition"
    )

    fun defaultPresets(now: Long = System.currentTimeMillis()): List<StudioPresetEntity> = listOf(
        StudioPresetEntity(
            id = "preset_soft_studio_carpet",
            name = "Soft Studio Carpet",
            roomStyle = "Minimalist warm boucle carpet backdrop with curved plaster cyclorama wall",
            lightingSetup = "Diffused large octabox key light at 45 degrees + soft warm rim fill",
            fusionAlgorithm = "Natural contact shadow grounding, preserving exact product label geometry and specular reflections",
            promptDirectives = "Editorial minimalist tabletop/floor studio on textured cream boucle rug, gentle diffused daylight window shadow, natural contact shadow, 50mm f/2.2 crisp product fidelity",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_tiktok_bedroom_warm",
            name = "Aesthetic Bedroom Desk",
            roomStyle = "Cozy modern Creator bedroom vanity with warm oak wood shelf and sheer linen curtains",
            lightingSetup = "Golden hour side window sunlight + subtle RGB lavender ambient accent behind mirror",
            fusionAlgorithm = "Handheld UGC authenticity blend with subtle depth-of-field bokeh and natural skin/hand tone match",
            promptDirectives = "Relatable TikTok Shop creator bedroom setting, warm oak desk, soft morning sunlight rays, authentic smartphone creator aesthetic, natural skin texture",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_obsidian_luxury_pedestal",
            name = "Obsidian Glass Pedestal",
            roomStyle = "Sleek dark matte obsidian architectural studio with frosted acrylic riser",
            lightingSetup = "High-contrast crisp overhead spotlight + cool lavender edge rim light",
            fusionAlgorithm = "High-gloss surface reflection preservation with crisp silhouette rim separation",
            promptDirectives = "Luxury commercial dark-tonal studio, matte charcoal stone surface, frosted glass pedestal, dramatic precision rim lighting highlighting packaging edges",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_sunlit_marble_vanity",
            name = "Sunlit Marble Skincare Vanity",
            roomStyle = "Bright Travertine & white Calacatta marble bathroom counter with botanical shadow",
            lightingSetup = "Crisp directional morning sunlight with dappled palm leaf gobo shadows",
            fusionAlgorithm = "Translucent liquid & glass refraction preservation, clean specular highlights",
            promptDirectives = "Clean skincare editorial on honed travertine stone counter, organic sunlight leaf shadows, dewy fresh atmosphere, macro texture clarity",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_street_lifestyle_cafe",
            name = "Urban Cafe Lifestyle",
            roomStyle = "Trendy outdoor urban coffee shop bistro table with blurred city street depth",
            lightingSetup = "Soft overcast natural daylight with warm interior cafe glow behind",
            fusionAlgorithm = "Environmental color cast harmony matching ambient daylight onto product surface",
            promptDirectives = "Candid lifestyle shot at modern sunlit cafe table, natural shallow depth of field, authentic everyday carry context",
            isBuiltIn = true,
            updatedAt = now
        )
    )

    fun defaultSkills(now: Long = System.currentTimeMillis()): List<SkillEntity> = listOf(
        SkillEntity(
            id = "faceless/faceless-pov",
            name = "Faceless POV Creator",
            category = "faceless",
            slashCommand = "/faceless",
            summary = "Fokus tangan & produk tanpa menampilkan wajah penuh, cocok untuk review jujur.",
            markdownContent = "# Faceless POV\n- Keep camera framed from chest-down or first-person POV hands.\n- Emphasize crisp finger grip, natural hand movement, and unobstructed product label visibility.\n- Never reveal full face unless Model slot is explicitly active for over-shoulder framing.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "jj/jedag-jedug-transition",
            name = "JJ / Jedag-Jedug Beat Cut",
            category = "jj",
            slashCommand = "/jj",
            summary = "Potongan ritmis sinkron beat, whip-pan cepat, dan zoom punch berenergi tinggi.",
            markdownContent = "# JJ Transition\n- Structure cuts with snappy speed-ramps and beat-matched micro-zoom punches.\n- Use whip-pan or hand-cover match-cuts between angles.\n- Keep high kinetic energy in the first 3 seconds.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "silent/silent-review-asmr",
            name = "Silent Review ASMR",
            category = "silent",
            slashCommand = "/silent",
            summary = "Visual tenang tanpa bicara, menonjolkan tekstur, unboxing, dan gerakan lambat.",
            markdownContent = "# Silent Review\n- Slow, deliberate tactile movements: cap twist, serum drop, fabric drape, or unboxing peel.\n- Rely on crisp macro close-ups and clean visual storytelling without rushed cuts.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "camera/tracking-camera",
            name = "Tracking & Macro Orbit",
            category = "camera",
            slashCommand = "/camera-track",
            summary = "Pergerakan kamera push-in makro, orbit halus, dan follow-focus dinamis.",
            markdownContent = "# Tracking Camera\n- Combine smooth dolly push-in on product hero details with 30-degree orbital parallax.\n- Maintain locked focus on brand typography and key texture.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "hook/hard-selling-hook",
            name = "Hard Selling Hook 3dtk",
            category = "hook",
            slashCommand = "/hook-hard",
            summary = "Pembuka 3 detik pertama yang memancing rasa penasaran dan urgensi checkout.",
            markdownContent = "# Hard Selling Hook\n- First 00:00-00:03 must present an immediate visual problem/transformation or bold price-value contrast.\n- On-screen hook text max 6 words, punchy Indonesian creator tone.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "lighting/soft-studio-key",
            name = "Softbox Rim & Diffused Key",
            category = "lighting",
            slashCommand = "/lighting-soft",
            summary = "Cahaya lembut merata dengan rim light pemisah latar agar produk tampak mahal.",
            markdownContent = "# Soft Studio Lighting\n- Soft wrap-around key light eliminating harsh blown-out glare on glossy labels.\n- Subtle edge rim light separating product silhouette from dark/neutral backdrop.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "pose/editorial-hand-hold",
            name = "Editorial Hold & Try-On",
            category = "pose",
            slashCommand = "/pose-hold",
            summary = "Pose tangan natural dan gestur pemakaian produk yang elegan & meyakinkan.",
            markdownContent = "# Editorial Pose\n- Relaxed natural fingers gently cradling product without covering primary label.\n- When model reference is provided, maintain exact facial identity, hair, and skin tone consistency.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "action/texture-swatch-demo",
            name = "Demonstrasi & Swatch",
            category = "action",
            slashCommand = "/action-demo",
            summary = "Aksi oles, tuang, semprot, atau uji ketahanan produk secara nyata di kamera.",
            markdownContent = "# Action Demo\n- Show tangible before-after or live texture swatch on skin/surface.\n- Capture realistic physics: droplet fall, fabric flow, or button click.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "transition/match-cut-spin",
            name = "Match-Cut & Snap Spin",
            category = "transition",
            slashCommand = "/transition-match",
            summary = "Transisi mulus antar klip lewat putaran produk atau sapuan tangan.",
            markdownContent = "# Match Cut Transition\n- End clip N with product rotating or hand sweeping toward lens; start clip N+1 completing that exact motion in a new angle or outfit.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "voice/racun-shopee-vo",
            name = "Gaya VO Racun Affiliate",
            category = "voice",
            slashCommand = "/voice-racun",
            summary = "Narasi bahasa Indonesia kasual, natural ala kreator FYP dengan jeda napas jelas.",
            markdownContent = "# Voice Over Racun\n- Conversational Indonesian ('serius ini...', 'jujurly teksturnya...', 'mumpung masih promo').\n- Match word count strictly to each 3-5s timestamp window.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "copy/fomo-cta-caption",
            name = "Copywriting Keranjang Kuning",
            category = "copy",
            slashCommand = "/copy-fomo",
            summary = "Caption persuasif dengan pain-point, bukti manfaat, dan ajakan cek keranjang.",
            markdownContent = "# Affiliate Copywriting\n- Highlight 2-3 core benefits succinctly, add social proof cue, and close with natural checkout CTA + niche hashtags.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "product/hero-macro-detail",
            name = "Makro Detail Produk",
            category = "product",
            slashCommand = "/product-macro",
            summary = "Menonjolkan detail bahan, emboss logo, jahitan, atau butiran formula.",
            markdownContent = "# Product Macro\n- 85mm or 100mm macro perspective revealing authentic surface micro-texture and true packaging geometry.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "speed/speed-ramp-dynamic",
            name = "Speed Ramp 0.5x - 2x",
            category = "speed",
            slashCommand = "/speed-ramp",
            summary = "Kontras gerak cepat saat transisi lalu melambat dramatis di momen hero produk.",
            markdownContent = "# Speed Ramp\n- Fast 2x approach motion ramping smoothly down to 0.5x slow-motion hero reveal.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "outfit/smart-casual-look",
            name = "Outfit Smart Casual Clean",
            category = "outfit",
            slashCommand = "/outfit-clean",
            summary = "Arahan busana netral (earth-tone / monochrome) agar warna produk paling menonjol.",
            markdownContent = "# Outfit Guidance\n- Dress model in clean earth-tone linen, soft knitwear, or minimal monochrome so product color pops.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "faceswap/character-lock",
            name = "Character Consistency Lock",
            category = "faceswap",
            slashCommand = "/faceswap-lock",
            summary = "Mengunci kemiripan wajah, rambut, dan tone kulit dari Slot 2 di setiap klip.",
            markdownContent = "# Character Consistency\n- Strictly anchor facial structure, eyes, hairstyle, and skin tone to the Slot 2 Model Reference across all lookbook and video scenes.",
            isBuiltIn = true,
            updatedAt = now
        ),
        SkillEntity(
            id = "studio/clean-ecommerce-set",
            name = "E-Commerce Clean Cyclorama",
            category = "studio",
            slashCommand = "/studio-clean",
            summary = "Set studio bersih serbaguna yang menjaga akurasi warna asli produk.",
            markdownContent = "# Clean Studio Set\n- Neutral matte backdrop with zero visual clutter, true-to-life white balance, accurate brand color reproduction.",
            isBuiltIn = true,
            updatedAt = now
        )
    )
}
