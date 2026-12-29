@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.progressone.nativeapp.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

/** Single unified typeface used across every surface and text style in the app. */
val AppFontFamily: FontFamily = FontFamily.SansSerif

/** Spacing & corner radius scales shared across the editorial design system. */
val SpaceXs: Dp = 4.dp
val SpaceSm: Dp = 8.dp
val SpaceMd: Dp = 16.dp
val SpaceLg: Dp = 24.dp

val RadiusSm: Dp = 8.dp
val RadiusMd: Dp = 12.dp
val RadiusLg: Dp = 16.dp

/** Central appearance tokens; screen code never writes theme-dependent hex values. */
data class VisualStyle(
    val key: String,
    val title: String,
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val raised: Color,
    val border: Color,
    val accent: Color,
    val second: Color,
    val third: Color,
    val danger: Color,
    val text: Color,
    val muted: Color,
    val roundness: Int,
    val glass: Boolean = false,
    val pine: Color = Color(0xFF206055),
    val highlight: Color = Color(0xFFE3FFF7),
    val container: Color = Color(0xFF163B34)
)

object ThemeCatalog {
    val themes = listOf(
        // Pure AMOLED Black dark theme with logo green strictly on focal details
        VisualStyle(
            key = "oled",
            title = "AMOLED Black",
            dark = true,
            background = Color(0xFF000000),
            surface = Color(0xFF101211),
            raised = Color(0xFF191D1B),
            border = Color(0xFF242A27),
            accent = Color(0xFF92F8D5),
            second = Color(0xFF3DD69E),
            third = Color(0xFFE0A446),
            danger = Color(0xFFF07171),
            text = Color(0xFFF1F5F3),
            muted = Color(0xFF8FA39C),
            roundness = 20,
            glass = false,
            pine = Color(0xFF206055),
            highlight = Color(0xFFE3FFF7),
            container = Color(0xFF12332C)
        ),
        // Botanical Paper light theme paired with deepened logo pine (AA contrast >= 4.5:1)
        VisualStyle(
            key = "light",
            title = "Botanical Paper",
            dark = false,
            background = Color(0xFFF4F7F5),
            surface = Color(0xFFFFFFFF),
            raised = Color(0xFFE8F0EC),
            border = Color(0xFFD1DFD8),
            accent = Color(0xFF165C4F),
            second = Color(0xFF17724F),
            third = Color(0xFF9E5E12),
            danger = Color(0xFFB83232),
            text = Color(0xFF0F1916),
            muted = Color(0xFF4B5E57),
            roundness = 14,
            glass = false,
            pine = Color(0xFF206055),
            highlight = Color(0xFF58D8B0),
            container = Color(0xFFD6F5EA)
        )
    )

    fun find(key: String): VisualStyle =
        if (key == "light" || key == "pixel_light" || key == "neutral") themes[1] else themes[0]
}

val LocalVisualStyle = staticCompositionLocalOf { ThemeCatalog.themes.first() }
val Night: Color @Composable get() = LocalVisualStyle.current.background
val Glass: Color @Composable get() = LocalVisualStyle.current.surface
val GlassLight: Color @Composable get() = LocalVisualStyle.current.raised
val Ice: Color @Composable get() = LocalVisualStyle.current.accent
val Pine: Color @Composable get() = LocalVisualStyle.current.pine
val BrandHighlight: Color @Composable get() = LocalVisualStyle.current.highlight
val AccentWash: Color @Composable get() = LocalVisualStyle.current.container
val Mint: Color @Composable get() = LocalVisualStyle.current.second
val Lavender: Color @Composable get() = LocalVisualStyle.current.third
val Mist: Color @Composable get() = LocalVisualStyle.current.muted
val Danger: Color @Composable get() = LocalVisualStyle.current.danger
val Warning: Color @Composable get() = LocalVisualStyle.current.third
val Success: Color @Composable get() = LocalVisualStyle.current.second
val OutlineSubtle: Color @Composable get() = LocalVisualStyle.current.border

@Composable
fun ProgressTheme(theme: String = "oled", language: String = "en", content: @Composable () -> Unit) {
    val style = ThemeCatalog.find(theme)
    val scheme = if (style.dark) darkColorScheme(
        primary = style.accent,
        onPrimary = style.background,
        primaryContainer = style.container,
        onPrimaryContainer = style.accent,
        secondary = style.second,
        onSecondary = style.background,
        secondaryContainer = style.container,
        onSecondaryContainer = style.accent,
        tertiary = style.third,
        error = style.danger,
        onError = style.background,
        background = style.background,
        onBackground = style.text,
        surface = style.surface,
        onSurface = style.text,
        surfaceVariant = style.raised,
        onSurfaceVariant = style.muted,
        surfaceContainerLowest = style.background,
        surfaceContainerLow = style.surface,
        surfaceContainer = style.surface,
        surfaceContainerHigh = style.raised,
        surfaceContainerHighest = style.raised,
        outline = style.border,
        outlineVariant = style.border
    ) else lightColorScheme(
        primary = style.accent,
        onPrimary = Color.White,
        primaryContainer = style.container,
        onPrimaryContainer = style.text,
        secondary = style.second,
        onSecondary = Color.White,
        secondaryContainer = style.container,
        onSecondaryContainer = style.text,
        tertiary = style.third,
        error = style.danger,
        onError = Color.White,
        background = style.background,
        onBackground = style.text,
        surface = style.surface,
        onSurface = style.text,
        surfaceVariant = style.raised,
        onSurfaceVariant = style.muted,
        surfaceContainerLowest = style.background,
        surfaceContainerLow = style.surface,
        surfaceContainer = style.surface,
        surfaceContainerHigh = style.raised,
        surfaceContainerHighest = style.raised,
        outline = style.border,
        outlineVariant = style.border
    )
    val typography = Typography(
        displayLarge = MaterialTheme.typography.displayLarge.copy(
            fontFamily = AppFontFamily,
            fontFeatureSettings = "tnum"
        ),
        displayMedium = MaterialTheme.typography.displayMedium.copy(
            fontFamily = AppFontFamily,
            fontFeatureSettings = "tnum"
        ),
        displaySmall = MaterialTheme.typography.displaySmall.copy(
            fontFamily = AppFontFamily,
            fontSize = 36.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-1.0).sp,
            fontFeatureSettings = "tnum"
        ),
        headlineLarge = MaterialTheme.typography.headlineLarge.copy(
            fontFamily = AppFontFamily,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            fontFeatureSettings = "tnum"
        ),
        headlineMedium = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = AppFontFamily,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
            fontFeatureSettings = "tnum"
        ),
        headlineSmall = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = AppFontFamily,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum"
        ),
        titleLarge = MaterialTheme.typography.titleLarge.copy(
            fontFamily = AppFontFamily,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum"
        ),
        titleMedium = MaterialTheme.typography.titleMedium.copy(
            fontFamily = AppFontFamily,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium
        ),
        titleSmall = MaterialTheme.typography.titleSmall.copy(
            fontFamily = AppFontFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium
        ),
        bodyLarge = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = AppFontFamily,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal
        ),
        bodyMedium = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = AppFontFamily,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Normal
        ),
        bodySmall = MaterialTheme.typography.bodySmall.copy(
            fontFamily = AppFontFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Normal
        ),
        labelLarge = MaterialTheme.typography.labelLarge.copy(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Medium,
            fontFeatureSettings = "tnum"
        ),
        labelMedium = MaterialTheme.typography.labelMedium.copy(
            fontFamily = AppFontFamily,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            fontFeatureSettings = "tnum"
        ),
        labelSmall = MaterialTheme.typography.labelSmall.copy(
            fontFamily = AppFontFamily,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp,
            fontFeatureSettings = "tnum"
        )
    )
    CompositionLocalProvider(LocalVisualStyle provides style, LocalAppLanguage provides language) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

/** Unified editorial style for Knowledge lesson titles and quotes sharing AppFontFamily. */
@Composable
fun editorialSerifStyle(
    fontSize: androidx.compose.ui.unit.TextUnit = 20.sp,
    lineHeight: androidx.compose.ui.unit.TextUnit = 27.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    fontStyle: androidx.compose.ui.text.font.FontStyle = androidx.compose.ui.text.font.FontStyle.Normal
) = MaterialTheme.typography.headlineSmall.copy(
    fontFamily = AppFontFamily,
    fontSize = fontSize,
    lineHeight = lineHeight,
    fontWeight = fontWeight,
    fontStyle = fontStyle,
    letterSpacing = (-0.2).sp
)

/** Material 3 hero surface with restrained logo-pine hairline border. */
@Composable
fun HeroSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val style = LocalVisualStyle.current
    val shape = RoundedCornerShape(24.dp)
    val borderColor = style.pine.copy(alpha = if (style.dark) 0.45f else 0.25f)
    Column(
        modifier = modifier
            .clip(shape)
            .background(style.surface)
            .border(1.dp, borderColor, shape)
            .then(
                if (onClick != null) Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(onClick = onClick)
                else Modifier
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(SpaceSm),
        content = content
    )
}

/** Miniature 1% split-arc brand emblem echoing ic_launcher_foreground.png. */
@Composable
fun BrandArcMark(modifier: Modifier = Modifier, sizeDp: Dp = 22.dp) {
    val style = LocalVisualStyle.current
    Canvas(modifier = modifier.size(sizeDp)) {
        val stroke = (sizeDp.value * 0.14f).coerceAtLeast(2.2f).dp.toPx()
        val inset = stroke / 2f
        val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
        val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
        val capStyle = Stroke(width = stroke, cap = StrokeCap.Round)
        drawArc(style.pine, 135f, 270f, false, topLeft = topLeft, size = arcSize, style = capStyle)
        drawArc(style.accent, 135f, 178f, false, topLeft = topLeft, size = arcSize, style = capStyle)
        drawArc(style.highlight, 313f, 26f, false, topLeft = topLeft, size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Butt))
    }
}

/** Material 3 capsule tab strip shared by merged Body, Mind and Life hubs. */
@Composable
fun <T> HubTabBar(
    tabs: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceSm),
        horizontalArrangement = Arrangement.spacedBy(SpaceSm)
    ) {
        items(tabs.size) { index ->
            val (tab, label) = tabs[index]
            val active = tab == selected
            val shape = RoundedCornerShape(50)
            val bg = if (active) AccentWash else Glass
            val fg = if (active) Ice else Mist
            Box(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clip(shape)
                    .background(bg)
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tr(label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}

/** Material 3 equal-width segmented capsule row for sub-sections inside hubs. */
@Composable
fun <T> SegmentedTabRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Glass)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (active) AccentWash else Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tr(label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (active) Ice else Mist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Material 3 filled tonal card: pure tonal elevation on AMOLED black, hairline only on light theme. */
@Composable
fun FrostCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val style = LocalVisualStyle.current
    val shape = RoundedCornerShape(20.dp)
    val bg = if (highlighted) style.raised else style.surface
    Column(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .then(
                if (!style.dark) Modifier.border(1.dp, style.border, shape)
                else Modifier
            )
            .then(
                if (onClick != null) Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(onClick = onClick)
                else Modifier
            )
            .padding(SpaceMd),
        verticalArrangement = Arrangement.spacedBy(SpaceSm),
        content = content
    )
}

@Composable
fun SectionDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = OutlineSubtle
    )
}

@Composable
fun Eyebrow(text: String, color: Color = Mist) {
    Text(
        tr(text).uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
        color = color
    )
}

@Composable
fun PageHeading(eyebrow: String, name: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(SpaceXs)) {
        if (eyebrow.isNotBlank()) Eyebrow(eyebrow)
        Text(
            tr(name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (detail.isNotBlank()) {
            Text(tr(detail), color = Mist, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun SectionHeading(title: String, caption: String = "", trailing: (@Composable () -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                tr(title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (caption.isNotBlank()) {
                Text(tr(caption), color = Mist, style = MaterialTheme.typography.bodySmall)
            }
        }
        trailing?.invoke()
    }
}

/** Signature 270-degree open-bottom split-arc gauge echoing the Progress 1% emblem. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    caption: String = "",
    sizeDp: Dp = 124.dp,
    valueTextStyle: TextStyle? = null
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "ring"
    )
    val style = LocalVisualStyle.current
    val track = if (style.dark) style.pine else style.container
    val active = style.accent
    val highlight = style.highlight
    val totalSweep = 270f
    val startAngle = 135f
    val defaultNumeralStyle = when {
        sizeDp >= 140.dp -> MaterialTheme.typography.displaySmall.copy(
            fontFamily = AppFontFamily,
            fontSize = 42.sp,
            lineHeight = 46.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-1.2).sp,
            fontFeatureSettings = "tnum"
        )
        sizeDp >= 110.dp -> MaterialTheme.typography.headlineLarge.copy(
            fontFamily = AppFontFamily,
            fontSize = 29.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.8).sp,
            fontFeatureSettings = "tnum"
        )
        else -> MaterialTheme.typography.headlineSmall.copy(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum"
        )
    }
    Box(modifier = modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = (when {
                sizeDp >= 140.dp -> (sizeDp.value * 0.085f).coerceIn(6f, 13f)
                sizeDp >= 110.dp -> 9f
                else -> (sizeDp.value * 0.082f).coerceIn(5.5f, 10f)
            }).dp.toPx()
            val inset = stroke / 2f
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
            val trackStroke = Stroke(stroke, cap = StrokeCap.Round)
            drawArc(track, startAngle, totalSweep, false, topLeft = topLeft, size = arcSize, style = trackStroke)
            if (animated > 0f) {
                val activeSweep = (totalSweep * animated).coerceIn(0f, totalSweep)
                val tipSweep = if (animated > 0.02f) 12f.coerceAtMost(activeSweep) else 0f
                val mainSweep = (activeSweep - tipSweep).coerceAtLeast(0f)
                if (mainSweep > 0f) {
                    drawArc(active, startAngle, mainSweep, false, topLeft = topLeft, size = arcSize, style = trackStroke)
                }
                if (tipSweep > 0f) {
                    drawArc(
                        highlight,
                        startAngle + mainSweep,
                        tipSweep,
                        false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${(animated * 100).toInt()}%",
                style = valueTextStyle ?: defaultNumeralStyle,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            if (caption.isNotBlank()) {
                Text(tr(caption), color = Mist, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun SmallStat(label: String, value: String, modifier: Modifier = Modifier, tint: Color = Ice) {
    val style = LocalVisualStyle.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(style.surface)
            .then(if (!style.dark) Modifier.border(1.dp, style.border, shape) else Modifier)
            .padding(SpaceMd),
        verticalArrangement = Arrangement.spacedBy(SpaceSm)
    ) {
        Eyebrow(label)
        Text(
            value,
            color = tint,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptyPanel(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.Inbox,
    actionLabel: String = "Add your first",
    onAdd: (() -> Unit)? = null
) {
    FrostCard(Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceMd)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(RadiusSm))
                    .background(GlassLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Mist, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(tr(title), style = MaterialTheme.typography.titleSmall)
                Text(tr(subtitle), color = Mist, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (onAdd != null) {
            FilledTonalButton(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(RadiusSm)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(SpaceSm))
                Text(tr(actionLabel))
            }
        }
    }
}

/** Single consistent dialog pattern across the app. */
@Composable
fun AppDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String = "Cancel",
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = { Text(tr(title), style = MaterialTheme.typography.headlineSmall) },
        text = { Text(tr(message), style = MaterialTheme.typography.bodyMedium, color = Mist) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(
                    tr(confirmLabel),
                    color = if (destructive) Danger else Ice,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(tr(dismissLabel), color = Mist)
            }
        }
    )
}

@Composable
fun Chips(values: List<String>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
        items(values.size) { index ->
            val value = values[index]
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(tr(value)) },
                shape = RoundedCornerShape(RadiusSm)
            )
        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(tr(label)) },
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
fun BottomSheetFrame(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = OutlineSubtle) }
    ) {
        Column(
            Modifier.fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(tr(title), style = MaterialTheme.typography.headlineSmall)
            content()
        }
    }
}

fun JSONObject.str(key: String, default: String = ""): String =
    optString(key, default).let { if (it == "null") default else it }

fun JSONObject.num(key: String, default: Double = 0.0): Double = optDouble(key, default)

/** Parse a user-entered number while rejecting overflow values such as `1e309`. */
fun String.cleanNumber(): Double = replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0

fun euro(value: Double): String = "€%.2f".format(java.util.Locale.ITALY, value)

fun openSource(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
    }
}
