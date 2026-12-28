package com.progressone.nativeapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/** Unified FAB "+" quick-add sheet filtered strictly to enabled modules. */
@Composable
fun QuickAddSheet(
    enabled: (String) -> Boolean,
    onSelect: (AppRoute) -> Unit,
    onDismiss: () -> Unit
) {
    val items = QuickAddCatalog.itemsFor(enabled)
    BottomSheetFrame(title = "Quick add", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(SpaceXs)) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(RadiusSm))
                        .clickable {
                            onDismiss()
                            onSelect(item.route)
                        }
                        .padding(horizontal = SpaceSm, vertical = SpaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpaceMd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(RadiusSm))
                            .background(GlassLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icon, contentDescription = null, tint = Ice, modifier = Modifier.size(20.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(item.title), style = MaterialTheme.typography.titleSmall)
                        Text(tr(item.subtitle), style = MaterialTheme.typography.bodySmall, color = Mist)
                    }
                }
            }
        }
    }
}
