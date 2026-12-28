package com.progressone.nativeapp.ui.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.progressone.nativeapp.data.CoachInsight
import com.progressone.nativeapp.ui.CoachCard

/** Block 3 of Home: wraps CoachCard so Task A can attach the optional external AI action cleanly. */
@Composable
internal fun TodayCoachSection(
    insight: CoachInsight,
    onAction: (String) -> Unit,
    modifier: Modifier = Modifier,
    aiAvailable: Boolean = false,
    aiBusy: Boolean = false,
    aiSendingLabel: String = "",
    aiReplyText: String? = null,
    aiReplyTimestamp: String? = null,
    onAskAi: (() -> Unit)? = null
) {
    CoachCard(
        insight = insight,
        modifier = modifier,
        onAction = onAction,
        aiAvailable = aiAvailable,
        aiBusy = aiBusy,
        aiSendingLabel = aiSendingLabel,
        aiReplyText = aiReplyText,
        aiReplyTimestamp = aiReplyTimestamp,
        onAskAi = onAskAi
    )
}
