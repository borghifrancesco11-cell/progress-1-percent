package com.progressone.nativeapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.R
import com.progressone.nativeapp.data.InputValidation
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.ModulePreferences
import com.progressone.nativeapp.data.moduleSelected
import com.progressone.nativeapp.data.setModuleEnabled

@Composable
fun FirstRunTutorial(store: LocalStore, onFinish: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var heightCm by rememberSaveable { mutableStateOf("") }
    var weightKg by rememberSaveable { mutableStateOf("") }
    val parsedHeight = if (heightCm.isBlank()) null else InputValidation.parseHeightCm(heightCm)
    val parsedWeight = if (weightKg.isBlank()) null else InputValidation.parseWeightKg(weightKg)
    val profileValid = (heightCm.isBlank() || parsedHeight != null) &&
        (weightKg.isBlank() || parsedWeight != null)

    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("WELCOME"), style = MaterialTheme.typography.labelMedium, color = Ice,
                modifier = Modifier.weight(1f))
            TextButton(onClick = onFinish) { Text(tr("Skip")) }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = tr("Progress 1%"),
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 180.dp),
                contentScale = ContentScale.Fit)
            when (step) {
                0 -> {
                    Text(tr("One percent at a time"), style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    Text(tr("Your goals, one quiet space. All from Home."), color = Mist)
                }
                1 -> {
                    Text(tr("Choose your focus"), style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    Text(tr("Start with a focused preset or customize individual modules. Your records are never deleted."), color = Mist)
                    val presetRevision = store.revision
                    val currentSelected = remember(presetRevision) {
                        ModulePreferences.main
                            .filter { store.moduleSelected(it.id) }
                            .map { it.id }
                            .toSet()
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModulePreferences.presets.chunked(2).forEach { rowPresets ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowPresets.forEach { preset ->
                                    val isActive = currentSelected == preset.enabledModules
                                    OutlinedButton(
                                        onClick = {
                                            ModulePreferences.main
                                                .filter { ModulePreferences.canDisable(it.id) }
                                                .forEach { mod ->
                                                    store.setModuleEnabled(mod.id, mod.id in preset.enabledModules)
                                                }
                                        },
                                        modifier = Modifier.weight(1f),
                                        border = androidx.compose.foundation.BorderStroke(
                                            width = if (isActive) 1.5.dp else 1.dp,
                                            color = if (isActive) Mint else GlassLight
                                        ),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (isActive) Mint.copy(alpha = 0.14f) else androidx.compose.ui.graphics.Color.Transparent,
                                            contentColor = if (isActive) Mint else Ice
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(tr(preset.title), fontWeight = FontWeight.SemiBold, maxLines = 1)
                                            Text(
                                                tr(preset.subtitle),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isActive) Ice else Mist,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = GlassLight)
                    ModulePreferences.main.filter { it.id !in listOf("track", "today") }.forEach { option ->
                        val revision = store.revision
                        val checked = remember(revision) { store.moduleSelected(option.id) }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tr(option.title), fontWeight = FontWeight.Medium)
                                Text(tr(option.description), style = MaterialTheme.typography.bodySmall, color = Mist)
                            }
                            Switch(checked = checked,
                                onCheckedChange = { store.setModuleEnabled(option.id, it) })
                        }
                    }
                }
                else -> {
                    Text(tr("Tell us about yourself"), style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    Text(tr("Your height and weight help estimate BMI, workout templates and food portions."), color = Mist)
                    FormField("Height (cm)", heightCm, { heightCm = it.take(4) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                    FormField("Weight (kg)", weightKg, { weightKg = it.take(5) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                    if (!profileValid) {
                        Text(
                            trf(
                                "Enter plausible values: height %d–%d cm and weight %d–%d kg.",
                                InputValidation.MIN_HEIGHT_CM.toInt(),
                                InputValidation.MAX_HEIGHT_CM.toInt(),
                                InputValidation.MIN_WEIGHT_KG.toInt(),
                                InputValidation.MAX_WEIGHT_KG.toInt(),
                            ),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step > 0) OutlinedButton(onClick = { step-- }) { Text(tr("Back")) }
            Button(onClick = {
                if (step == 2) {
                    if (!profileValid) return@Button
                    parsedHeight?.let { store.setSetting("user_height_cm", it.toString()) }
                    parsedWeight?.let { store.setSetting("user_weight_kg", it.toString()) }
                    store.setSetting("onboarding_complete", "true")
                    onFinish()
                } else step++
            }, Modifier.weight(1f), enabled = step != 2 || profileValid) {
                Text(if (step == 2) tr("Open Progress 1%") else tr("Continue"))
            }
        }
    }
}
