package com.example.data.local

import com.example.data.model.PresetCategory

object DefaultAfskilLibrary {

    val supportedSkillCategories = listOf(
        "studio", "motion", "text_motion", "camera", "lighting", "audio",
        "pose", "action", "faceless", "faceswap", "jj", "silent",
        "voice", "hook", "copy", "outfit", "product", "speed", "transition"
    )

    fun defaultPresets(now: Long = System.currentTimeMillis()): List<StudioPresetEntity> = listOf(
        StudioPresetEntity(
            id = "preset_studio_mirror_led",
            name = "Studio Mirror LED",
            roomStyle = "Cermin berdiri full-length, karpet bulu abu-abu gelap, dinding abu-abu minimalis, rak melayang putih dengan tanaman kecil",
            lightingSetup = "Cahaya kamar sejuk netral + LED strip cyan/biru di sepanjang bawah dinding",
            fusionAlgorithm = "Contact shadow alami di atas karpet bulu, pantulan cermin bersih & proporsi tubuh akurat",
            promptDirectives = "Modern creator room with full-length standing mirror, dark grey plush fur rug, minimalist matte grey wall, white floating shelf with small indoor plant, subtle cyan/blue under-wall LED strip glow.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_terracotta",
            name = "Terracotta Hangat",
            roomStyle = "Dinding kotak terakota hangat, rak baju gantung kayu, keranjang rotan, gorden putih tipis, karpet krem",
            lightingSetup = "Ring light meja hangat + sinar matahari lembut menembus gorden putih tipis",
            fusionAlgorithm = "Pencocokan tone hangat pada warna kain alami dan bayangan lembut lantai",
            promptDirectives = "Warm terracotta tile accent wall studio, wooden garment rack, woven rattan basket, sheer white curtains, cream rug, warm desk ring light bounce.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_korean_bright",
            name = "Korean Bright Cream",
            roomStyle = "Kamar ala Korea serba krem/putih, lantai kayu hangat, karpet bulu halus, dekorasi minimalis estetik",
            lightingSetup = "Jendela besar cahaya pagi alami yang terang, lembut, dan merata",
            fusionAlgorithm = "High-key soft daylight preservation dengan highlight kulit/kain natural tanpa overexposure",
            promptDirectives = "Bright Korean aesthetic bedroom in cream and off-white palette, large window streaming soft morning daylight, warm oak wood floor, fluffy cream rug.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_obsidian",
            name = "Obsidian Matte Rim",
            roomStyle = "Studio gelap matte obsidian dengan pedestal kaca buram dan aksen arsitektural minimalis",
            lightingSetup = "Key light lembut terarah + rim light ungu/lavender dramatis memisahkan siluet",
            fusionAlgorithm = "High-contrast dark studio rim separation & accurate specular reflection",
            promptDirectives = "Sleek matte obsidian dark studio, frosted glass pedestal, dramatic purple/lavender rim lighting separating subject silhouette and highlighting product edges.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_walkin_closet",
            name = "Walk-in Closet LED",
            roomStyle = "Lemari kaca minimalis modern dengan gantungan pakaian rapi",
            lightingSetup = "Lampu LED hangat tersembunyi di setiap rak pakaian + ambient fill lembut",
            fusionAlgorithm = "Warm interior shelf bounce & glass reflection preservation",
            promptDirectives = "Luxury minimalist glass-door walk-in closet with warm built-in shelf LED strip lighting, organized neutral wardrobe backdrop, crisp reflection control.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_industrial_loft",
            name = "Industrial Loft Concrete",
            roomStyle = "Dinding semen ekspos industrial, cermin bingkai besi hitam besar, tanaman monstera hijau",
            lightingSetup = "Cahaya jendela loft luas + kontras bayangan arsitektural lembut",
            fusionAlgorithm = "Crisp concrete micro-texture grounding & natural foliage shadow casting",
            promptDirectives = "Modern industrial loft studio, exposed concrete plaster wall, oversized black iron-framed standing mirror, lush green monstera plant, natural side daylight.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_pastel_aesthetic",
            name = "Pastel Sunset Aesthetic",
            roomStyle = "Kamar pastel soft pink-lavender dengan dekorasi cermin lengkung dan meja rias minimalis",
            lightingSetup = "Lampu sunset projection hangat keemasan berpadu glow pastel lembut",
            fusionAlgorithm = "Soft sunset gradient harmony preserving true product garment hue",
            promptDirectives = "Soft pink-lavender pastel creator room illuminated by warm golden sunset lamp glow, cozy aesthetic ambiance while keeping accurate product color fidelity.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_boutique",
            name = "Modern Boutique Gold",
            roomStyle = "Butik minimalis modern dengan gantungan baju kuningan (brass) & kursi bouclé krem",
            lightingSetup = "Track light butik hangat lembut + natural softbox fill",
            fusionAlgorithm = "Editorial fashion boutique depth with tactile fabric & brass specular fidelity",
            promptDirectives = "Upscale modern minimalist fashion boutique interior, brushed brass clothing rack, cream bouclé accent chair, warm gallery track lighting.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_outdoor_balcony",
            name = "Balcony Golden Hour",
            roomStyle = "Balkon apartemen estetik dengan railing minimalis, tanaman pot, dan latar kota blur",
            lightingSetup = "Cahaya golden hour sore hangat alami dengan flare halus",
            fusionAlgorithm = "Outdoor golden hour rim & natural ambient breeze garment drape",
            promptDirectives = "Aesthetic high-rise apartment balcony at golden hour late afternoon, warm natural sunlight, subtle bokeh city skyline background, natural wind movement on fabric.",
            isBuiltIn = true,
            updatedAt = now
        ),
        StudioPresetEntity(
            id = "preset_studio_clean_cyclorama",
            name = "Clean Cyclorama Studio",
            roomStyle = "Latar cyclorama polos putih/beige bersih ala studio e-commerce profesional",
            lightingSetup = "Dual diffused softbox merata + white balance netral akurat",
            fusionAlgorithm = "True-to-life e-commerce color accuracy & soft grounded floor contact shadow",
            promptDirectives = "Clean seamless white-beige cyclorama e-commerce studio backdrop, zero visual clutter, neutral true-to-life white balance, soft floor contact shadow.",
            isBuiltIn = true,
            updatedAt = now
        )
    )

    private fun presetSkill(
        slug: String,
        category: PresetCategory,
        name: String,
        slashCommand: String,
        iconKey: String,
        summary: String,
        markdownContent: String,
        motionTextGuide: String = "",
        soundDesignGuide: String = "",
        renderStyleHint: String = "",
        personTypeHint: String = "",
        now: Long
    ): SkillEntity = SkillEntity(
        id = "v3_$slug",
        name = name,
        category = category.folderKey,
        slashCommand = slashCommand,
        summary = summary,
        markdownContent = markdownContent,
        isBuiltIn = true,
        updatedAt = now,
        iconKey = iconKey,
        isCustomTemplate = false,
        renderStyleHint = renderStyleHint,
        personTypeHint = personTypeHint,
        motionTextGuide = motionTextGuide,
        soundDesignGuide = soundDesignGuide
    )

    fun defaultSkills(now: Long = System.currentTimeMillis()): List<SkillEntity> = listOf(
        // ==========================================
        // KATEGORI A — STUDIO & LATAR (10 PRESET)
        // ==========================================
        presetSkill(
            slug = "studio_mirror_led",
            category = PresetCategory.STUDIO_BG,
            name = "Mirror LED Studio",
            slashCommand = "/studio-mirror-led",
            iconKey = "door_sliding",
            summary = "Cermin berdiri, karpet bulu abu gelap, dinding abu minimalis, LED strip cyan/biru & rak putih + tanaman.",
            markdownContent = "# Studio Mirror LED\n- Full-length standing mirror in a minimalist dark-grey matte bedroom/studio.\n- Dark grey plush fur rug on the floor with accurate contact shadow.\n- Cyan/blue LED strip glow along the lower wall skirting, white floating shelf with a small potted green plant.",
            now = now
        ),
        presetSkill(
            slug = "studio_terracotta",
            category = PresetCategory.STUDIO_BG,
            name = "Terracotta Cozy",
            slashCommand = "/studio-terracotta",
            iconKey = "home",
            summary = "Dinding kotak terakota hangat, rak baju kayu, keranjang rotan, ring light meja, gorden putih & karpet krem.",
            markdownContent = "# Studio Terracotta\n- Warm terracotta square-tile accent wall, natural wooden hanging garment rack, woven rattan basket.\n- Sheer white curtains diffusing sunlight, cream floor rug, warm tabletop ring-light fill.",
            now = now
        ),
        presetSkill(
            slug = "studio_korean_bright",
            category = PresetCategory.STUDIO_BG,
            name = "Korean Bright",
            slashCommand = "/studio-korean-bright",
            iconKey = "wb_sunny",
            summary = "Kamar ala Korea serba krem/putih, jendela besar cahaya pagi, lantai kayu, karpet bulu halus.",
            markdownContent = "# Studio Korean Bright\n- Bright Korean-style room in cream and crisp white tones.\n- Large window pouring soft morning daylight across warm hardwood flooring and a plush fluffy rug.",
            now = now
        ),
        presetSkill(
            slug = "studio_obsidian",
            category = PresetCategory.STUDIO_BG,
            name = "Obsidian Lavender",
            slashCommand = "/studio-obsidian",
            iconKey = "contrast",
            summary = "Studio gelap matte obsidian, pedestal kaca buram, rim light ungu/lavender dramatis.",
            markdownContent = "# Studio Obsidian\n- Matte dark obsidian commercial backdrop with a frosted glass pedestal.\n- Dramatic lavender/purple edge rim lighting carving crisp separation around subject and product.",
            now = now
        ),
        presetSkill(
            slug = "studio_walkin_closet",
            category = PresetCategory.STUDIO_BG,
            name = "Walk-in Closet",
            slashCommand = "/studio-walkin-closet",
            iconKey = "checkroom",
            summary = "Lemari kaca minimalis dengan lampu LED hangat di rak pakaian.",
            markdownContent = "# Studio Walk-in Closet\n- Sleek glass-door minimalist closet with warm recessed LED strip lights illuminating neatly hung wardrobe shelves.",
            now = now
        ),
        presetSkill(
            slug = "studio_industrial_loft",
            category = PresetCategory.STUDIO_BG,
            name = "Industrial Loft",
            slashCommand = "/studio-industrial-loft",
            iconKey = "apartment",
            summary = "Dinding semen ekspos, cermin bingkai besi hitam besar, tanaman monstera.",
            markdownContent = "# Studio Industrial Loft\n- Exposed raw concrete wall, oversized black iron-framed leaning mirror, vibrant green monstera leaf shadows.",
            now = now
        ),
        presetSkill(
            slug = "studio_pastel_aesthetic",
            category = PresetCategory.STUDIO_BG,
            name = "Pastel Aesthetic",
            slashCommand = "/studio-pastel-aesthetic",
            iconKey = "palette",
            summary = "Kamar pastel soft pink-lavender, lampu sunset hangat.",
            markdownContent = "# Studio Pastel Aesthetic\n- Soft pink-lavender pastel bedroom interior bathed in a warm golden sunset lamp projection while keeping product hue accurate.",
            now = now
        ),
        presetSkill(
            slug = "studio_boutique",
            category = PresetCategory.STUDIO_BG,
            name = "Boutique Minimalis",
            slashCommand = "/studio-boutique",
            iconKey = "storefront",
            summary = "Butik minimalis modern dengan gantungan baju kuningan & kursi bouclé.",
            markdownContent = "# Studio Boutique\n- Modern minimalist fashion boutique with brushed brass garment rack, curved cream bouclé lounge chair, and soft warm ceiling spotlights.",
            now = now
        ),
        presetSkill(
            slug = "studio_outdoor_balcony",
            category = PresetCategory.STUDIO_BG,
            name = "Outdoor Balcony",
            slashCommand = "/studio-outdoor-balcony",
            iconKey = "balcony",
            summary = "Balkon apartemen estetik dengan cahaya golden hour sore.",
            markdownContent = "# Studio Outdoor Balcony\n- Aesthetic high-rise apartment balcony at golden hour sunset, warm sunlight rim, subtle breeze touching garment edges, soft bokeh skyline.",
            now = now
        ),
        presetSkill(
            slug = "studio_clean_cyclorama",
            category = PresetCategory.STUDIO_BG,
            name = "Clean Cyclorama",
            slashCommand = "/studio-clean-cyclorama",
            iconKey = "crop_free",
            summary = "Latar polos putih/beige bersih ala e-commerce profesional.",
            markdownContent = "# Studio Clean Cyclorama\n- Seamless matte off-white/beige cyclorama studio background, commercial e-commerce clarity, neutral white balance.",
            now = now
        ),

        // ==========================================
        // KATEGORI B — GERAKAN & KOREOGRAFI (12 PRESET)
        // ==========================================
        presetSkill(
            slug = "mirror_ootd",
            category = PresetCategory.MOTION_CHOREO,
            name = "Mirror OOTD Pose",
            slashCommand = "/mirror-ootd",
            iconKey = "smartphone",
            summary = "Pose mirror selfie alami, tubuh sedikit miring lalu menghadap cermin.",
            markdownContent = "# Mirror OOTD\n- Natural standing mirror selfie posture: body angled 20 degrees showing side silhouette, then turning to face the mirror cleanly.",
            now = now
        ),
        presetSkill(
            slug = "pocket_waist",
            category = PresetCategory.MOTION_CHOREO,
            name = "Pocket & Waist Check",
            slashCommand = "/pocket-waist",
            iconKey = "accessibility_new",
            summary = "Tangan masuk saku celana & menarik tali pinggang/waistband untuk tunjukkan cutting.",
            markdownContent = "# Pocket & Waistband Check\n- Hands slide smoothly into trouser pockets to demonstrate pocket depth, then gently tug the waistband/drawstring to show relaxed fit and tailoring cut.",
            now = now
        ),
        presetSkill(
            slug = "walk_turn",
            category = PresetCategory.MOTION_CHOREO,
            name = "Walk & 180° Turn",
            slashCommand = "/walk-turn",
            iconKey = "directions_walk",
            summary = "Melangkah maju 2 langkah lalu berputar 180 derajat menunjukkan jatuhnya kain/drape.",
            markdownContent = "# Walk & 180 Turn\n- Subject takes two confident casual steps forward toward the camera/mirror, then executes a smooth 180-degree pivot showing fabric flow, back cut, and drape.",
            now = now
        ),
        presetSkill(
            slug = "fabric_pinch",
            category = PresetCategory.MOTION_CHOREO,
            name = "Fabric Pinch Stretch",
            slashCommand = "/fabric-pinch",
            iconKey = "pan_tool",
            summary = "Tangan mencubit & merentangkan ujung kain baju/celana untuk tunjukkan kelenturan & ketebalan.",
            markdownContent = "# Fabric Pinch & Stretch\n- Fingers pinch the hem/sleeve fabric gently and stretch/release it slightly to prove elasticity, opacity, and substantial material weight.",
            now = now
        ),
        presetSkill(
            slug = "collar_sleeve_check",
            category = PresetCategory.MOTION_CHOREO,
            name = "Collar & Sleeve Check",
            slashCommand = "/collar-sleeve-check",
            iconKey = "checkroom",
            summary = "Merapikan kerah dan menggulung/menunjukkan jahitan lengan baju.",
            markdownContent = "# Collar & Sleeve Check\n- Hand neatly adjusts the collar or neckline, then rolls up or presents the sleeve cuff to highlight neat overdeck stitching and cuff elasticity.",
            now = now
        ),
        presetSkill(
            slug = "sit_stretch",
            category = PresetCategory.MOTION_CHOREO,
            name = "Sit & Comfort Test",
            slashCommand = "/sit-stretch",
            iconKey = "chair",
            summary = "Duduk santai di kursi/tepi sofa lalu berdiri untuk membuktikan celana/baju nyaman & tidak kaku.",
            markdownContent = "# Sit & Stretch Comfort Test\n- Model sits comfortably on a studio chair/sofa edge bending knees naturally, shifts posture, then stands back up smoothly proving zero stiffness or creasing.",
            now = now
        ),
        presetSkill(
            slug = "hair_tuck_wave",
            category = PresetCategory.MOTION_CHOREO,
            name = "Hair Tuck & Wave",
            slashCommand = "/hair-tuck-wave",
            iconKey = "face",
            summary = "Menyelipkan rambut ke belakang telinga, tersenyum natural, lalu melambaikan tangan ke cermin.",
            markdownContent = "# Hair Tuck & Wave\n- Natural candid creator moment: hand softly tucks hair behind the ear with a warm genuine smile, finishing with a friendly wave toward the mirror.",
            now = now
        ),
        presetSkill(
            slug = "thumbs_up_review",
            category = PresetCategory.MOTION_CHOREO,
            name = "Thumbs-Up Review",
            slashCommand = "/thumbs-up-review",
            iconKey = "thumb_up",
            summary = "Pose ekspresif mengacungkan jempol sambil menunjuk detail produk.",
            markdownContent = "# Thumbs-Up Honest Review\n- Expressive enthusiastic thumbs-up gesture paired with a clear index-finger point toward the garment pocket, texture, or hero detail.",
            now = now
        ),
        presetSkill(
            slug = "outfit_swap_snap",
            category = PresetCategory.MOTION_CHOREO,
            name = "Outfit Swap Snap",
            slashCommand = "/outfit-swap-snap",
            iconKey = "bolt",
            summary = "Jentikan jari / transisi ganti baju instan di posisi berdiri yang sama.",
            markdownContent = "# Outfit Swap Snap Transition\n- Subject snaps fingers or covers lens briefly in a locked standing position, triggering an instant seamless wardrobe/colorway swap in the exact same posture.",
            now = now
        ),
        presetSkill(
            slug = "mix_match_layer",
            category = PresetCategory.MOTION_CHOREO,
            name = "Mix & Match Layer",
            slashCommand = "/mix-match-layer",
            iconKey = "layers",
            summary = "Memadukan atasan, bawahan, tas, dan aksesoris dalam satu tampilan utuh.",
            markdownContent = "# Mix & Match Complete Styling\n- Full-outfit styling showcase seamlessly combining the primary top/bottom with uploaded accessory slots (bag, shoes, headwear, watch) in cohesive proportions.",
            now = now
        ),
        presetSkill(
            slug = "lean_casual",
            category = PresetCategory.MOTION_CHOREO,
            name = "Lean Casual Relax",
            slashCommand = "/lean-casual",
            iconKey = "weekend",
            summary = "Bersandar santai di tepi rak/meja sambil menyilangkan kaki dan memamerkan siluet celana.",
            markdownContent = "# Lean Casual Silhouette\n- Effortless editorial lean against a rack or desk edge with ankles casually crossed, showcasing relaxed leg drape and silhouette length.",
            now = now
        ),
        presetSkill(
            slug = "close_inspect",
            category = PresetCategory.MOTION_CHOREO,
            name = "Close-Up Step-In",
            slashCommand = "/close-inspect",
            iconKey = "zoom_in",
            summary = "Melangkah mendekat ke kamera/cermin lalu memiringkan bahu untuk memperlihatkan detail kerah & tekstur.",
            markdownContent = "# Close Inspect Step-In\n- Subject steps smoothly closer to the lens/mirror and tilts shoulder slightly forward so fine weave, buttons, and collar craftsmanship fill the frame.",
            now = now
        ),

        // ==========================================
        // KATEGORI C — TEKS ANIMASI & MOTION GRAPHICS (8 PRESET)
        // ==========================================
        presetSkill(
            slug = "text_behind_subject",
            category = PresetCategory.TEXT_MOTION,
            name = "Text Behind Subject",
            slashCommand = "/text-behind-subject",
            iconKey = "layers",
            summary = "Teks 3D besar di BELAKANG tubuh model (depth-masked) dengan bayangan realistis pada dinding.",
            markdownContent = "# Text Behind Subject (Depth-Masked)\n- Leave clean negative wall space at upper-chest/shoulder height for bold 3D typography placed BEHIND the subject silhouette via CapCut/Alight Motion cutout masking, with subtle cast wall shadow.",
            motionTextGuide = "CapCut: Duplikat klip utama ke Overlay -> Cutout / Hapus Latar -> sisipkan layer Teks Bold (Anton/Bebas/Jakarta Black) di antara Track Utama dan Overlay -> tambah Drop Shadow tipis ke dinding.",
            now = now
        ),
        presetSkill(
            slug = "text_kinetic_pop",
            category = PresetCategory.TEXT_MOTION,
            name = "Kinetic Pop Beat",
            slashCommand = "/text-kinetic-pop",
            iconKey = "animation",
            summary = "Tipografi kinetik muncul berirama mengikuti ketukan musik & gerakan tangan.",
            markdownContent = "# Kinetic Typography Pop\n- Sync punchy 1-3 word kinetic text pops to rhythmic beat drops and hand gestures.",
            motionTextGuide = "Gunakan animasi In: Pop-Up (0.2s) + Spring scale 90%->105%->100% tepat di momen jentikan tangan atau ketukan bass.",
            now = now
        ),
        presetSkill(
            slug = "callout_spec_lines",
            category = PresetCategory.TEXT_MOTION,
            name = "Callout Spec HUD",
            slashCommand = "/callout-spec-lines",
            iconKey = "linear_scale",
            summary = "Garis penunjuk melayang/HUD menunjuk langsung ke bahan, jahitan, dan saku dengan teks spesifikasi.",
            markdownContent = "# Callout Spec Lines HUD\n- Maintain clear visual framing around collar, stitching, and pockets for animated HUD leader lines pointing directly to material specs.",
            motionTextGuide = "Buat garis callout putih/lavender 2px dengan Keyframe Trim/Wipe dari titik kain ke kotak label spek (mis. 'Katun Combed 24s • Adem').",
            now = now
        ),
        presetSkill(
            slug = "floating_price_badge",
            category = PresetCategory.TEXT_MOTION,
            name = "Floating Promo Badge",
            slashCommand = "/floating-price-badge",
            iconKey = "sell",
            summary = "Lencana promo / harga / diskon 3D melayang lembut di samping bahu model.",
            markdownContent = "# Floating Promo Badge\n- Compose off-center headroom beside the model's shoulder for a floating 3D promo/discount tag badge.",
            motionTextGuide = "Tempatkan stiker badge harga/diskon melayang di area bahu kosong dengan animasi Loop: Pendulum / Float lembut + Motion Tracking ringan.",
            now = now
        ),
        presetSkill(
            slug = "lyric_subtitle_bounce",
            category = PresetCategory.TEXT_MOTION,
            name = "Subtitle Karaoke Bounce",
            slashCommand = "/lyric-subtitle-bounce",
            iconKey = "subtitles",
            summary = "Subtitle karaoke dinamis dengan animasi bounce, highlight warna, dan glow halus.",
            markdownContent = "# Dynamic Bounce Subtitles\n- Reserve lower-middle safe zone above TikTok caption bar for bouncy highlighted karaoke-style voice-over subtitles.",
            motionTextGuide = "Auto Captions 2-4 kata per baris -> font Tebal + Outline hitam 10% + Highlight warna Lavender/Kuning per kata yang diucap + animasi Bounce ringan.",
            now = now
        ),
        presetSkill(
            slug = "split_before_after",
            category = PresetCategory.TEXT_MOTION,
            name = "Split Before / After",
            slashCommand = "/split-before-after",
            iconKey = "compare",
            summary = "Efek layar terbelah/wipe transisi perbandingan sebelum & sesudah memakai produk.",
            markdownContent = "# Split Screen Before-After\n- Keep symmetrical body/product placement to allow clean vertical/diagonal wipe comparison between before and after wearing the product.",
            motionTextGuide = "Gunakan transisi CapCut Linear Wipe atau Split Mask vertikal dengan garis pembatas glow putih + label 'Before' vs 'After' di sisi atas.",
            now = now
        ),
        presetSkill(
            slug = "glass_card_overlay",
            category = PresetCategory.TEXT_MOTION,
            name = "Glass Card Info",
            slashCommand = "/glass-card-overlay",
            iconKey = "featured_play_list",
            summary = "Kartu informasi bahan/ukuran bergaya kaca transparan melayang mengikuti gerakan kamera.",
            markdownContent = "# Glassmorphism Floating Spec Card\n- Leave clean edge framing for a sleek translucent glass info card listing sizing, material GSM, and fit guidance.",
            motionTextGuide = "Buat kartu rounded glassmorphism (opacity 25% + blur background ringan) berisi Size Chart / Bahan, track ke gerakan pinggul/bahu dengan Keyframe posisi.",
            now = now
        ),
        presetSkill(
            slug = "end_card_cta",
            category = PresetCategory.TEXT_MOTION,
            name = "End-Card Keranjang CTA",
            slashCommand = "/end-card-cta",
            iconKey = "shopping_cart",
            summary = "Animasi panah & tombol keranjang kuning berdenyut di detik terakhir.",
            markdownContent = "# End-Card Checkout CTA\n- Final 2 seconds frame product cleanly in upper two-thirds while pointing toward lower-left TikTok/Shopee yellow cart corner.",
            motionTextGuide = "Tambahkan animasi panah menunjuk ke kiri bawah + stiker 'Cek Keranjang Kuning' dengan efek Pulse / Heartbeat di 2 detik terakhir.",
            now = now
        ),

        // ==========================================
        // KATEGORI D — KAMERA & EDITAN PRO (8 PRESET)
        // ==========================================
        presetSkill(
            slug = "cam_mirror_static",
            category = PresetCategory.CAMERA_EDIT,
            name = "Mirror Static Handheld",
            slashCommand = "/cam-mirror-static",
            iconKey = "videocam",
            summary = "Kamera diam sudut cermin berdiri rasio 9:16 dengan micro-handheld shake alami.",
            markdownContent = "# Static Mirror Camera\n- Locked full-length standing mirror camera framing with ultra-subtle organic handheld breathing micro-shake for authentic creator realism.",
            now = now
        ),
        presetSkill(
            slug = "cam_dolly_in",
            category = PresetCategory.CAMERA_EDIT,
            name = "Smooth Dolly-In",
            slashCommand = "/cam-dolly-in",
            iconKey = "zoom_in",
            summary = "Kamera mendekat perlahan dari full-body ke medium shot detail pakaian.",
            markdownContent = "# Smooth Dolly-In\n- Silky smooth motorized dolly push-in gliding from full-body outfit silhouette into a crisp chest-up fabric detail shot.",
            now = now
        ),
        presetSkill(
            slug = "cam_tilt_up",
            category = PresetCategory.CAMERA_EDIT,
            name = "Low-to-High Tilt-Up",
            slashCommand = "/cam-tilt-up",
            iconKey = "arrow_upward",
            summary = "Kamera bergerak perlahan dari sepatu, celana, hingga atasan.",
            markdownContent = "# Smooth Tilt-Up Reveal\n- Camera starts low near shoes/hem and tilts smoothly upward past trouser drape and waistband up to the upper garment.",
            now = now
        ),
        presetSkill(
            slug = "cam_tracking_walk",
            category = PresetCategory.CAMERA_EDIT,
            name = "Tracking Pull-Back",
            slashCommand = "/cam-tracking-walk",
            iconKey = "directions_run",
            summary = "Kamera mundur mengikuti langkah model yang berjalan ke depan.",
            markdownContent = "# Tracking Walk Pull-Back\n- Gimbal-stabilized backward tracking shot keeping steady distance as the model walks naturally forward.",
            now = now
        ),
        presetSkill(
            slug = "product_macro",
            category = PresetCategory.CAMERA_EDIT,
            name = "Macro Serat & Jahitan",
            slashCommand = "/product-macro",
            iconKey = "center_focus_strong",
            summary = "Zoom super dekat tekstur serat kain, jahitan overdeck, dan kancing.",
            markdownContent = "# Product Macro Detail\n- 85mm/100mm macro perspective revealing crisp fabric weave, overdeck seam precision, zipper teeth, and button texture.",
            now = now
        ),
        presetSkill(
            slug = "speed_ramp",
            category = PresetCategory.CAMERA_EDIT,
            name = "Speed Ramp 2x -> 0.5x",
            slashCommand = "/speed-ramp",
            iconKey = "speed",
            summary = "Gerakan cepat 2x saat berputar lalu melambat 0.5x saat kain berkibar dengan motion blur halus.",
            markdownContent = "# Speed Ramp Flow\n- Fast 2x spin entry ramping fluidly down to 0.5x slow-motion hero drape reveal with optical motion blur.",
            now = now
        ),
        presetSkill(
            slug = "match_cut_spin",
            category = PresetCategory.CAMERA_EDIT,
            name = "Match-Cut Whip Spin",
            slashCommand = "/match-cut-spin",
            iconKey = "autorenew",
            summary = "Transisi putaran cepat / whip-pan mulus antar warna atau antar pose baju.",
            markdownContent = "# Match-Cut Whip Spin\n- End clip with directional whip-pan/spin momentum and start the next clip finishing that exact rotational arc in a fresh angle or colorway.",
            now = now
        ),
        presetSkill(
            slug = "jj_beat_cut",
            category = PresetCategory.CAMERA_EDIT,
            name = "JJ Beat-Sync Punch",
            slashCommand = "/jj-beat-cut",
            iconKey = "flash_on",
            summary = "Potongan transisi jedag-jedug ritmis & zoom punch mengikuti ketukan bass.",
            markdownContent = "# JJ Beat-Sync Cut\n- High-energy beat-matched micro-zoom punches, rhythmic pose jump-cuts, and crisp flash transitions synchronized to bass drops.",
            now = now
        ),

        // ==========================================
        // KATEGORI E — PENCAHAYAAN & TEKSTUR (4 PRESET)
        // ==========================================
        presetSkill(
            slug = "light_natural_window",
            category = PresetCategory.LIGHTING_TEXTURE,
            name = "Natural Window Light",
            slashCommand = "/light-natural-window",
            iconKey = "wb_sunny",
            summary = "Cahaya matahari jendela sore alami + bayangan kontak lantai realistis.",
            markdownContent = "# Natural Window Light\n- Soft directional window daylight wrapping gently across garment folds with physically grounded floor contact shadows.",
            now = now
        ),
        presetSkill(
            slug = "light_softbox_rim",
            category = PresetCategory.LIGHTING_TEXTURE,
            name = "Softbox + Rim Light",
            slashCommand = "/light-softbox-rim",
            iconKey = "light_mode",
            summary = "Softbox lembut di depan + rim light tipis memisahkan tubuh dari latar.",
            markdownContent = "# Softbox + Edge Rim Light\n- Large diffused front octabox key light eliminating harsh hotspots, paired with a crisp thin backlight rim separating shoulders and fabric edges.",
            now = now
        ),
        presetSkill(
            slug = "light_cyber_neon",
            category = PresetCategory.LIGHTING_TEXTURE,
            name = "Cyber Neon Ambient",
            slashCommand = "/light-cyber-neon",
            iconKey = "nights_stay",
            summary = "Kombinasi lampu kamar netral + aksen LED strip cyan/ungu di sudut ruangan.",
            markdownContent = "# Cyber Neon Ambient\n- Neutral daylight-balanced subject key light ensuring accurate garment color, enhanced by cyan and lavender LED ambient strips along room corners.",
            now = now
        ),
        presetSkill(
            slug = "raw_phone_grain",
            category = PresetCategory.LIGHTING_TEXTURE,
            name = "Raw Smartphone Grain",
            slashCommand = "/raw-phone-grain",
            iconKey = "grain",
            summary = "Tekstur kamera HP asli, white balance natural, tanpa kilap CGI berlebihan.",
            markdownContent = "# Raw Smartphone Grain\n- Authentic modern smartphone sensor grain, natural skin pores, balanced unretouched white balance, zero synthetic plastic CGI gloss.",
            now = now
        ),

        // ==========================================
        // KATEGORI F — SUARA, VO & SFX (6 PRESET)
        // ==========================================
        presetSkill(
            slug = "voice_racun",
            category = PresetCategory.AUDIO_SFX,
            name = "VO Racun Keranjang",
            slashCommand = "/voice-racun",
            iconKey = "record_voice_over",
            summary = "Naskah VO santai meracuni keranjang kuning ala kreator TikTok/Shopee + intonasi natural.",
            markdownContent = "# VO Racun Keranjang Kuning\n- Relatable casual Indonesian affiliate voice-over ('jujurly ini jatuhnya cakep banget', 'mumpung stoknya masih aman') with natural breathing pauses.",
            soundDesignGuide = "Rekam VO dekat mic HP dengan gaya ngobrol ke teman, naikkan intonasi di kata keunggulan bahan & promo.",
            now = now
        ),
        presetSkill(
            slug = "hook_hard",
            category = PresetCategory.AUDIO_SFX,
            name = "Hook Hard 3 Detik",
            slashCommand = "/hook-hard",
            iconKey = "campaign",
            summary = "Hook 3 detik pertama yang langsung menonjolkan keunggulan bahan & harga.",
            markdownContent = "# Hard Selling Hook 3s\n- First 00:00-00:03 must deliver immediate scroll-stopping claim on material quality, fit transformation, or unbeatable value.",
            soundDesignGuide = "Buka detik 00:00 dengan intonasi tegas & cepat + efek Boom/Whoosh pendek agar viewer tidak swipe.",
            now = now
        ),
        presetSkill(
            slug = "silent_asmr",
            category = PresetCategory.AUDIO_SFX,
            name = "Silent ASMR Tactile",
            slashCommand = "/silent-asmr",
            iconKey = "hearing",
            summary = "Mode tanpa bicara, menonjolkan suara gesekan kain lembut, bunyi resleting/kancing, dan langkah sepatu.",
            markdownContent = "# Silent ASMR Review\n- Zero spoken narration; emphasize tactile hand interactions (fabric rustle, crisp zipper pull, button snap, soft footsteps).",
            soundDesignGuide = "Foley ASMR: gesekan kain katun/linen (-14 LUFS), bunyi resleting/kancing crisp, suara langkah sepatu lembut di lantai.",
            now = now
        ),
        presetSkill(
            slug = "sfx_whoosh_pop",
            category = PresetCategory.AUDIO_SFX,
            name = "SFX Whoosh & Pop",
            slashCommand = "/sfx-whoosh-pop",
            iconKey = "graphic_eq",
            summary = "Panduan efek suara transisi: whoosh saat berputar, pop saat teks/callout muncul, shimmer saat detail kain.",
            markdownContent = "# SFX Whoosh, Pop & Shimmer\n- Design visual cues aligned for crisp transitional audio markers: spin transitions, callout reveals, and macro texture showcases.",
            soundDesignGuide = "Whoosh (transisi putar/kamera), Bubble Pop (muncul teks/callout spek), Crisp Shimmer (close-up tekstur kain), Ding/Cash (CTA keranjang).",
            now = now
        ),
        presetSkill(
            slug = "bgm_chill_beat",
            category = PresetCategory.AUDIO_SFX,
            name = "BGM Lo-Fi / R&B Chill",
            slashCommand = "/bgm-chill-beat",
            iconKey = "music_note",
            summary = "Rekomendasi musik latar lo-fi / R&B chill aesthetic BPM sedang untuk review santai.",
            markdownContent = "# BGM Chill Lo-Fi / R&B\n- Match relaxed pacing and smooth editorial camera motion to medium-tempo aesthetic lo-fi or R&B instrumental groove.",
            soundDesignGuide = "BGM Lo-Fi / R&B Chill 85-98 BPM (volume -22 dB di bawah VO agar suara narator tetap jernih).",
            now = now
        ),
        presetSkill(
            slug = "bgm_phonk_upbeat",
            category = PresetCategory.AUDIO_SFX,
            name = "BGM Upbeat / Breakbeat",
            slashCommand = "/bgm-phonk-upbeat",
            iconKey = "equalizer",
            summary = "Rekomendasi musik latar beat cepat / breakbeat / phonk untuk transisi OOTD cepat.",
            markdownContent = "# BGM Upbeat Breakbeat / Phonk\n- Drive fast-paced outfit transitions, snap swaps, and dynamic camera punches synchronized to upbeat electronic drums.",
            soundDesignGuide = "BGM Upbeat Breakbeat / Clean Phonk 125-138 BPM; potong setiap klip tepat di ketukan snare/kick.",
            now = now
        )
    )
}
