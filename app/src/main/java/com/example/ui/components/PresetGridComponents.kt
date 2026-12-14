package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Balcony
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.DoorSliding
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FeaturedPlayList
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SkillEntity
import com.example.data.model.PresetCategory
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KruzenHairline
import com.example.ui.theme.KruzenLavender
import com.example.ui.theme.KruzenLavenderContainer
import com.example.ui.theme.KruzenMint
import com.example.ui.theme.KruzenMintContainer
import com.example.ui.theme.KruzenOnLavenderContainer
import com.example.ui.theme.KruzenSurface
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextPrimary
import com.example.ui.theme.KruzenTextSecondary

object PresetIconMapper {
    fun resolve(key: String): ImageVector = when (key) {
        "door_sliding" -> Icons.Filled.DoorSliding
        "home" -> Icons.Filled.Home
        "wb_sunny" -> Icons.Filled.WbSunny
        "contrast" -> Icons.Filled.Contrast
        "checkroom" -> Icons.Filled.Checkroom
        "apartment" -> Icons.Filled.Apartment
        "palette" -> Icons.Filled.Palette
        "storefront" -> Icons.Filled.Storefront
        "balcony" -> Icons.Filled.Balcony
        "crop_free" -> Icons.Filled.CropFree
        "smartphone" -> Icons.Filled.Smartphone
        "accessibility_new" -> Icons.Filled.AccessibilityNew
        "directions_walk" -> Icons.Filled.DirectionsWalk
        "pan_tool" -> Icons.Filled.PanTool
        "chair" -> Icons.Filled.Chair
        "face" -> Icons.Filled.Face
        "thumb_up" -> Icons.Filled.ThumbUp
        "bolt" -> Icons.Filled.Bolt
        "layers" -> Icons.Filled.Layers
        "weekend" -> Icons.Filled.Weekend
        "zoom_in" -> Icons.Filled.ZoomIn
        "animation" -> Icons.Filled.Animation
        "linear_scale" -> Icons.Filled.LinearScale
        "sell" -> Icons.Filled.Sell
        "subtitles" -> Icons.Filled.Subtitles
        "compare" -> Icons.Filled.Compare
        "featured_play_list" -> Icons.Filled.FeaturedPlayList
        "shopping_cart" -> Icons.Filled.ShoppingCart
        "videocam" -> Icons.Filled.Videocam
        "arrow_upward" -> Icons.Filled.ArrowUpward
        "directions_run" -> Icons.Filled.DirectionsRun
        "center_focus_strong" -> Icons.Filled.CenterFocusStrong
        "speed" -> Icons.Filled.Speed
        "autorenew" -> Icons.Filled.Autorenew
        "flash_on" -> Icons.Filled.FlashOn
        "light_mode" -> Icons.Filled.LightMode
        "nights_stay" -> Icons.Filled.NightsStay
        "grain" -> Icons.Filled.Grain
        "record_voice_over" -> Icons.Filled.RecordVoiceOver
        "campaign" -> Icons.Filled.Campaign
        "hearing" -> Icons.Filled.Hearing
        "graphic_eq" -> Icons.Filled.GraphicEq
        "music_note" -> Icons.Filled.MusicNote
        "equalizer" -> Icons.Filled.Equalizer
        else -> Icons.Filled.AutoAwesome
    }
}

@Composable
fun PresetCategoryFilterRow(
    selectedCategory: PresetCategory?,
    totalCount: Int,
    onSelectCategory: (PresetCategory?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SelectablePill(
            label = "Semua ($totalCount)",
            selected = selectedCategory == null,
            onClick = { onSelectCategory(null) },
            modifier = Modifier.testTag("cat_filter_all")
        )
        PresetCategory.entries.forEach { cat ->
            SelectablePill(
                label = "${cat.code} • ${cat.shortTitle}",
                selected = selectedCategory == cat,
                onClick = { onSelectCategory(cat) },
                modifier = Modifier.testTag("cat_filter_${cat.folderKey}")
            )
        }
    }
}

@Composable
fun PresetGridCatalogSection(
    skills: List<SkillEntity>,
    selectedIds: Set<String>,
    onCardClick: (SkillEntity) -> Unit,
    emptyMessage: String = "Tidak ada preset yang cocok dengan filter."
) {
    if (skills.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(KruzenSurfaceElevated)
                .border(1.dp, KruzenHairline, RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = KruzenTextSecondary
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 560.dp) 3 else 2
        val rows = skills.chunked(columns)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { skill ->
                        BoxedPresetGridCard(
                            skill = skill,
                            selected = selectedIds.contains(skill.id),
                            onClick = { onCardClick(skill) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun BoxedPresetGridCard(
    skill: SkillEntity,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) KruzenLavenderContainer else KruzenSurfaceElevated
    val border = if (selected) KruzenLavender.copy(alpha = 0.8f) else KruzenHairline
    val titleColor = if (selected) KruzenOnLavenderContainer else KruzenTextPrimary
    val catBadge = PresetCategory.fromFolderOrCode(skill.category)?.code ?: "Z"

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 124.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("preset_grid_card_${skill.id}"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) KruzenLavender.copy(alpha = 0.25f) else KruzenSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PresetIconMapper.resolve(skill.iconKey),
                        contentDescription = skill.name,
                        tint = if (selected) KruzenOnLavenderContainer else KruzenLavender,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (skill.isCustomTemplate) {
                        TagBadge(
                            text = "Kustom",
                            containerColor = KruzenMintContainer,
                            textColor = KruzenMint
                        )
                    } else {
                        TagBadge(
                            text = catBadge,
                            containerColor = KruzenSurface,
                            textColor = if (selected) KruzenLavender else KruzenTextSecondary,
                            isMono = true
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Dipilih",
                            tint = KruzenLavender,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = skill.name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = skill.summary,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) KruzenOnLavenderContainer.copy(alpha = 0.85f) else KruzenTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = skill.slashCommand,
            fontFamily = JetBrainsMono,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) KruzenOnLavenderContainer else KruzenLavender,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
