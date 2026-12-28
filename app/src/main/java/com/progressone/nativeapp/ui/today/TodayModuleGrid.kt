package com.progressone.nativeapp.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.ui.*

private fun tileIconFor(id: String): ImageVector = when (id) {
    "track" -> Icons.Rounded.TrackChanges
    "tasks" -> Icons.Rounded.Checklist
    "challenges" -> Icons.Rounded.Flag
    "food" -> Icons.Rounded.Restaurant
    "gym" -> Icons.Rounded.FitnessCenter
    "sleep" -> Icons.Rounded.Bedtime
    "lookmax" -> Icons.Rounded.Spa
    "wardrobe" -> Icons.Rounded.Checkroom
    "school" -> Icons.Rounded.School
    "culture" -> Icons.AutoMirrored.Rounded.MenuBook
    "money" -> Icons.Rounded.AccountBalanceWallet
    "social" -> Icons.Rounded.SelfImprovement
    else -> Icons.Rounded.Apps
}

@Composable
private fun tileAccent(tone: TileTone): Color = when (tone) {
    TileTone.COMPLETE -> Mint
    TileTone.ACTIVE -> Ice
    TileTone.ATTENTION -> Warning
    TileTone.NEUTRAL -> Mist
}

/** Calm, flat editorial live grid exposing every enabled module in 1 tap from Home. */
@Composable
internal fun TodayModuleSection(
    groups: List<HomeModuleGroup>,
    onOpen: (AppRoute) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SpaceMd)) {
        groups.forEach { group ->
            Column(verticalArrangement = Arrangement.spacedBy(SpaceSm)) {
                group.domain?.let { domain ->
                    Eyebrow(domain.labelKey, Mist)
                }
                val pairTiles = if (group.promoteLastToWide) group.tiles.dropLast(1) else group.tiles
                val wideTile = if (group.promoteLastToWide) group.tiles.lastOrNull() else null

                pairTiles.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { tile ->
                            TodayModuleTileCard(
                                tile = tile,
                                isWide = false,
                                onClick = { onOpen(tile.route) },
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                }
                wideTile?.let { tile ->
                    TodayModuleTileCard(
                        tile = tile,
                        isWide = true,
                        onClick = { onOpen(tile.route) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayModuleTileCard(
    tile: HomeModuleTile,
    isWide: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = tileAccent(tile.tone)
    val iconTint = if (tile.isEmpty && tile.tone == TileTone.NEUTRAL) Mist else accent

    FrostCard(
        modifier = modifier.heightIn(min = if (isWide) 68.dp else 84.dp),
        onClick = onClick,
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    tileIconFor(tile.id),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        tr(tile.titleKey),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        tile.kpiText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tile.tone == TileTone.ATTENTION) Warning else Mist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                tile.progress?.let { pct ->
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier.width(64.dp).height(3.dp).clip(RoundedCornerShape(RadiusSm)),
                        color = accent,
                        trackColor = GlassLight,
                    )
                }
                Box(Modifier.size(6.dp).background(accent, CircleShape))
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Mist,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        tileIconFor(tile.id),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp),
                    )
                    Box(Modifier.size(6.dp).background(accent, CircleShape))
                }
                Text(
                    tr(tile.titleKey),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    tile.kpiText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (tile.tone == TileTone.ATTENTION) Warning else Mist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                tile.progress?.let { pct ->
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(RadiusSm)),
                        color = accent,
                        trackColor = GlassLight,
                    )
                }
            }
        }
    }
}
