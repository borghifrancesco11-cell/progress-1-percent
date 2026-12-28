package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.SocialBlockerService
import com.progressone.nativeapp.data.SocialLimit
import com.progressone.nativeapp.data.SocialUtils

/** Social monitor — local daily screen-time limits read from Android Digital Wellbeing usage stats. */
@Composable
fun SocialScreen(store: LocalStore) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val revision = store.revision
    val masterOn = remember(revision) { store.setting("social_master", "true") == "true" }
    var apps by remember(revision) { mutableStateOf(SocialUtils.loadApps(store)) }
    var permission by remember { mutableStateOf(SocialUtils.hasUsagePermission(context)) }
    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    val blockerEnabled = remember(revision) { store.setting("social_blocker_enabled", "false") == "true" }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permission = SocialUtils.hasUsagePermission(context)
                overlayGranted = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val installedMap = remember(apps) {
        apps.associate { it.packageName to SocialUtils.isPackageInstalled(context, it.packageName) }
    }
    val activeApps = apps.filter { it.enabled && it.limitMinutes > 0 && installedMap[it.packageName] == true }
    val usage = remember(apps, permission, revision) {
        if (!permission) emptyMap()
        else activeApps.associate { it.packageName to SocialUtils.usageMinutesToday(context, it.packageName) }
    }
    val withinLimits = activeApps.count { (usage[it.packageName] ?: 0) <= it.limitMinutes }
    val score = remember(apps, usage, permission, masterOn) {
        if (!masterOn || !permission || activeApps.isEmpty()) null
        else SocialUtils.calculateScore(
            activeApps.map { app -> (usage[app.packageName] ?: 0) to app.limitMinutes }
        )
    }

    fun persist(updated: List<SocialLimit>) {
        apps = updated
        SocialUtils.saveApps(store, updated)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeading(
                "DIGITAL WELLBEING",
                "Social monitor",
                "Track daily screen-time limits on this device (monitoring only, does not block apps)"
            )
        }

        item {
            FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Eyebrow(if (masterOn) "LIMITS ACTIVE" else "MONITOR PAUSED", Mint)
                        Text(
                            text = when {
                                !masterOn -> tr("Paused")
                                !permission -> tr("Permission needed")
                                activeApps.isEmpty() -> tr("No installed apps tracked")
                                else -> trf("%d / %d within limits", withinLimits, activeApps.size)
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Ice
                        )
                        Text(
                            text = tr("Usage is read on this device only. Uninstalled apps are excluded from your score."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist
                        )
                    }
                    if (score != null) ProgressRing(score / 100f, Modifier.size(92.dp), caption = "monitor", sizeDp = 92.dp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Enable social monitor"), style = MaterialTheme.typography.titleSmall)
                        Text(tr("Turn all screen-time limits on or off with one switch."), style = MaterialTheme.typography.bodySmall, color = Mist)
                    }
                    Switch(checked = masterOn, onCheckedChange = {
                        store.setSetting("social_master", it.toString())
                        SocialBlockerService.syncState(context, store)
                    })
                }
            }
        }

        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow(if (blockerEnabled && permission) "BLOCKER ACTIVE" else "OPT-IN BLOCKER", Mint)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Real-time blocker"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            tr("Shows a cooldown shield when a tracked app hits its daily limit (no Accessibility Service)."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist
                        )
                    }
                    Switch(
                        checked = blockerEnabled,
                        enabled = masterOn,
                        onCheckedChange = { on ->
                            store.setSetting("social_blocker_enabled", on.toString())
                            SocialBlockerService.syncState(context, store)
                        }
                    )
                }
                if (blockerEnabled && !overlayGranted) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tr("Allow display over other apps"))
                    }
                }
            }
        }

        if (!permission) {
            item {
                FrostCard(Modifier.fillMaxWidth()) {
                    Eyebrow("ONE-TIME SETUP", Mint)
                    Text(tr("Allow usage access"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        tr("Android needs Digital Wellbeing access to show how long each app has been used today. The app only reads totals."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist
                    )
                    Button(
                        onClick = { SocialUtils.openUsageSettings(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Open usage access settings"))
                    }
                    OutlinedButton(
                        onClick = { permission = SocialUtils.hasUsagePermission(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tr("I granted access · Check again")) }
                }
            }
        }

        item {
            SectionHeading("Daily limits", "Tap + or − to adjust by five minutes")
        }

        items(apps, key = { it.packageName }) { app ->
            val installed = installedMap[app.packageName] == true
            val used = usage[app.packageName] ?: 0
            val over = installed && permission && app.enabled && used > app.limitMinutes
            FrostCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(app.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = when {
                                !installed -> tr("Not installed · excluded from score")
                                !permission -> trf("Limit %d min", app.limitMinutes)
                                else -> trf("%d min today · limit %d min", used, app.limitMinutes)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (over) Color(0xFFFF6B6B) else Mist
                        )
                        if (over) {
                            Text(
                                trf("Limit exceeded by %d min", used - app.limitMinutes),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFF6B6B),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Switch(
                        checked = app.enabled,
                        onCheckedChange = { on ->
                            persist(apps.map { if (it.packageName == app.packageName) it.copy(enabled = on) else it })
                        }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            persist(apps.map {
                                if (it.packageName == app.packageName) it.copy(limitMinutes = (it.limitMinutes - 5).coerceAtLeast(5)) else it
                            })
                        },
                        enabled = app.enabled,
                        modifier = Modifier.weight(1f)
                    ) { Text(tr("− 5 min")) }
                    Text(
                        "${app.limitMinutes} min",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (app.enabled) Ice else Mist
                    )
                    OutlinedButton(
                        onClick = {
                            persist(apps.map {
                                if (it.packageName == app.packageName) it.copy(limitMinutes = (it.limitMinutes + 5).coerceAtMost(600)) else it
                            })
                        },
                        enabled = app.enabled,
                        modifier = Modifier.weight(1f)
                    ) { Text(tr("+ 5 min")) }
                }
            }
        }

        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("HOW IT WORKS")
                Text(
                    tr("Progress 1% compares today's foreground time with your limit. Stay under it and the module keeps the weekly score high; exceed it and the score drops proportionally."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
