package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.CoachInsight
import com.progressone.nativeapp.data.CoachTone

/** Compact presentation for deterministic on-device Coach insights + optional external AI reply. */
@Composable
fun CoachCard(
    insight: CoachInsight,
    modifier: Modifier = Modifier,
    onAction: (String) -> Unit,
    aiAvailable: Boolean = false,
    aiBusy: Boolean = false,
    aiSendingLabel: String = "",
    aiReplyText: String? = null,
    aiReplyTimestamp: String? = null,
    onAskAi: (() -> Unit)? = null
) {
    val accent = when (insight.tone) {
        CoachTone.POSITIVE -> Mint
        CoachTone.ACTION -> Ice
        CoachTone.RECOVERY -> Lavender
        CoachTone.NEUTRAL -> Mist
    }
    FrostCard(modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpaceSm)
                ) {
                    Eyebrow(
                        if (!aiReplyText.isNullOrBlank()) tr(insight.eyebrow)
                        else "${tr(insight.eyebrow)} · ${tr("ON-DEVICE")}",
                        accent
                    )
                    if (!aiReplyText.isNullOrBlank()) {
                        Surface(
                            color = Ice.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(RadiusSm)
                        ) {
                            Text(
                                buildString {
                                    append(tr("AI"))
                                    if (!aiReplyTimestamp.isNullOrBlank()) append(" · $aiReplyTimestamp")
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Ice
                            )
                        }
                    }
                }
                Text(
                    tr(insight.title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    if (!aiReplyText.isNullOrBlank()) aiReplyText else tr(insight.message),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist
                )
                if (aiBusy && aiSendingLabel.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpaceSm),
                        modifier = Modifier.padding(top = SpaceXs)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = Ice
                        )
                        Text(
                            aiSendingLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Ice
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpaceSm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (insight.actionLabel.isNotBlank() && insight.actionRoute.isNotBlank()) {
                        TextButton(
                            onClick = { onAction(insight.actionRoute) },
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(tr(insight.actionLabel), color = accent, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.width(5.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(16.dp), tint = accent)
                        }
                    }
                    if (aiAvailable && onAskAi != null) {
                        Spacer(Modifier.weight(1f))
                        OutlinedButton(
                            onClick = onAskAi,
                            enabled = !aiBusy,
                            shape = RoundedCornerShape(RadiusSm),
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(if (aiBusy) tr("Thinking…") else tr("Ask AI"))
                        }
                    }
                }
            }
        }
    }
}
