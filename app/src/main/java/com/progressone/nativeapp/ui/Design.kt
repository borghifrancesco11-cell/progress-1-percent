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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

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
    val glass: Boolean = false
)

object ThemeCatalog {
    val themes = listOf(
        // Sober neutral dark + single cobalt accent (AA contrast >= 4.5:1 on surfaces)
        VisualStyle(
            key = "oled",
            title = "OLED Dark",
            dark = true,
            background = Color(0xFF0A0B0D),
            surface = Color(0xFF141619),
            raised = Color(0xFF1D2025),
            border = Color(0xFF282C33),
            accent = Color(0xFF4F8EF7),
            second = Color(0xFF34B37E),
            third = Color(0xFFD99B38),
            danger = Color(0xFFF26D6D),
            text = Color(0xFFF2F4F7),
            muted = Color(0xFF9AA3B0),
            roundness = 12,
            glass = false
        ),
        // Equally refined neutral light theme (AA contrast >= 4.5:1)
        VisualStyle(
            key = "light",
            title = "Light",
            dark = false,
            background = Color(0xFFF6F7F9),
            surface = Color(0xFFFFFFFF),
            raised = Color(0xFFECEFF3),
            border = Color(0xFFDCE1E8),
            accent = Color(0xFF1E56C5),
            second = Color(0xFF1F7A52),
            third = Color(0xFFA66310),
            danger = Color(0xFFC22D2D),
            text = Color(0xFF111418),
            muted = Color(0xFF525C69),
            roundness = 12,
            glass = false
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
        secondary = style.second,
        onSecondary = style.background,
        tertiary = style.third,
        error = style.danger,
        onError = style.background,
        background = style.background,
        onBackground = style.text,
        surface = style.surface,
        onSurface = style.text,
        surfaceVariant = style.raised,
        onSurfaceVariant = style.muted,
        outline = style.border,
        outlineVariant = style.border
    ) else lightColorScheme(
        primary = style.accent,
        onPrimary = Color.White,
        secondary = style.second,
        onSecondary = Color.White,
        tertiary = style.third,
        error = style.danger,
        onError = Color.White,
        background = style.background,
        onBackground = style.text,
        surface = style.surface,
        onSurface = style.text,
        surfaceVariant = style.raised,
        onSurfaceVariant = style.muted,
        outline = style.border,
        outlineVariant = style.border
    )
    val typography = Typography(
        displaySmall = MaterialTheme.typography.displaySmall.copy(
            fontSize = 36.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-1.0).sp
        ),
        headlineLarge = MaterialTheme.typography.headlineLarge.copy(
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = MaterialTheme.typography.headlineMedium.copy(
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp
        ),
        headlineSmall = MaterialTheme.typography.headlineSmall.copy(
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleLarge = MaterialTheme.typography.titleLarge.copy(
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleMedium = MaterialTheme.typography.titleMedium.copy(
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium
        ),
        titleSmall = MaterialTheme.typography.titleSmall.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium
        ),
        bodyLarge = MaterialTheme.typography.bodyLarge.copy(
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal
        ),
        bodyMedium = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 14.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Normal
        ),
        bodySmall = MaterialTheme.typography.bodySmall.copy(
            fontSize = 13.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Normal
        ),
        labelMedium = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium
        ),
        labelSmall = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp
        )
    )
    CompositionLocalProvider(LocalVisualStyle provides style, LocalAppLanguage provides language) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

/** Flat editorial surface card; separation uses tonal hierarchy and spacing instead of glass/glow. */
@Composable
fun FrostCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val style = LocalVisualStyle.current
    val shape = RoundedCornerShape(RadiusMd)
    val bg = if (highlighted) style.raised else style.surface
    val needsBorder = highlighted || !style.dark
    Column(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .then(
                if (needsBorder) Modifier.border(1.dp, style.border, shape) else Modifier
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

/** Flat single-accent progress ring for the primary daily score metric. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    caption: String = "",
    sizeDp: Dp = 124.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "ring"
    )
    val style = LocalVisualStyle.current
    val track = style.raised
    val active = style.accent
    Box(modifier = modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = (sizeDp.value * 0.065f).coerceIn(5f, 10f).dp.toPx()
            drawArc(track, 0f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
            if (animated > 0f) {
                drawArc(active, -90f, 360f * animated, false, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${(animated * 100).toInt()}%",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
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
    FrostCard(modifier) {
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
        shape = RoundedCornerShape(RadiusLg),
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
        shape = RoundedCornerShape(RadiusSm)
    )
}

@Composable
fun BottomSheetFrame(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = RadiusLg, topEnd = RadiusLg),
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
