package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.WorkoutPlan
import com.progressone.nativeapp.data.WorkoutPlanDay
import com.progressone.nativeapp.data.WorkoutPlanExercise
import com.progressone.nativeapp.data.WorkoutPlanValidator

internal fun workoutPlanSourceLabel(source: String): String = when (source) {
    "pdf" -> "PDF import"
    "ai" -> "AI generated"
    "ocr" -> "OCR import"
    "offline_template" -> "Offline template"
    else -> "Manual"
}

/** Editable review and save/apply sheet shared by PDF import, photo OCR and offline templates. */
@Composable
internal fun GymWorkoutPlanSheet(
    store: LocalStore,
    initialPlan: WorkoutPlan,
    onSaved: () -> Unit,
    onDismiss: () -> Unit,
) {
    var planName by remember(initialPlan.id) { mutableStateOf(initialPlan.name) }
    var planNotes by remember(initialPlan.id) { mutableStateOf(initialPlan.notes) }
    var days by remember(initialPlan.id) { mutableStateOf(initialPlan.days) }
    var errorMessage by remember(initialPlan.id) { mutableStateOf("") }

    val badgeTint = when (initialPlan.source) {
        "pdf", "ai" -> Ice
        "ocr" -> Mint
        else -> Mist
    }

    BottomSheetFrame("Review workout plan", onDismiss) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceSm)
        ) {
            Surface(
                shape = RoundedCornerShape(RadiusSm),
                color = badgeTint.copy(alpha = 0.16f)
            ) {
                Text(
                    tr(workoutPlanSourceLabel(initialPlan.source)),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeTint,
                )
            }
            Text(
                trf("%d days", days.size),
                style = MaterialTheme.typography.bodySmall,
                color = Mist,
            )
        }

        FormField("Plan name", planName, { planName = it.take(120) })
        if (planNotes.isNotBlank()) {
            Text(planNotes, style = MaterialTheme.typography.bodySmall, color = Mist)
        }

        days.forEachIndexed { dayIndex, day ->
            FrostCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FormField(
                        "Day ${dayIndex + 1}",
                        day.title,
                        { updatedTitle ->
                            days = days.mapIndexed { idx, d ->
                                if (idx == dayIndex) d.copy(title = updatedTitle.take(100)) else d
                            }
                        },
                        Modifier.weight(1f),
                    )
                    if (days.size > 1) {
                        IconButton(
                            onClick = { days = days.filterIndexed { idx, _ -> idx != dayIndex } },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("Delete day"), tint = Mist)
                        }
                    }
                }

                day.exercises.forEachIndexed { exIndex, ex ->
                    Column(verticalArrangement = Arrangement.spacedBy(SpaceXs)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FormField(
                                "Exercise",
                                ex.name,
                                { updated ->
                                    days = updateExercise(days, dayIndex, exIndex) { it.copy(name = updated.take(120)) }
                                },
                                Modifier.weight(1f),
                            )
                            if (day.exercises.size > 1) {
                                IconButton(
                                    onClick = {
                                        days = days.mapIndexed { dIdx, d ->
                                            if (dIdx != dayIndex) d
                                            else d.copy(exercises = d.exercises.filterIndexed { eIdx, _ -> eIdx != exIndex })
                                        }
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("Remove exercise"), tint = Mist)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                            FormField(
                                "Sets",
                                ex.sets.toString(),
                                { raw ->
                                    val parsed = raw.filter(Char::isDigit).toIntOrNull()?.coerceIn(1, 12) ?: ex.sets
                                    days = updateExercise(days, dayIndex, exIndex) { it.copy(sets = parsed) }
                                },
                                Modifier.weight(1f),
                            )
                            FormField(
                                "Reps",
                                ex.reps,
                                { raw ->
                                    days = updateExercise(days, dayIndex, exIndex) { it.copy(reps = raw.take(32)) }
                                },
                                Modifier.weight(1f),
                            )
                            FormField(
                                "Rest (s)",
                                ex.restSec.toString(),
                                { raw ->
                                    val parsed = raw.filter(Char::isDigit).toIntOrNull()?.coerceIn(15, 600) ?: ex.restSec
                                    days = updateExercise(days, dayIndex, exIndex) { it.copy(restSec = parsed) }
                                },
                                Modifier.weight(1f),
                            )
                        }
                    }
                    if (exIndex < day.exercises.lastIndex) SectionDivider()
                }

                if (day.exercises.size < 20) {
                    TextButton(
                        onClick = {
                            days = days.mapIndexed { idx, d ->
                                if (idx != dayIndex) d
                                else d.copy(
                                    exercises = d.exercises + WorkoutPlanExercise(
                                        name = "Exercise",
                                        sets = 3,
                                        reps = "10",
                                        restSec = 90,
                                    )
                                )
                            }
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(SpaceXs))
                        Text(tr("Add exercise"))
                    }
                }
            }
        }

        if (errorMessage.isNotBlank()) {
            Text(errorMessage, color = Danger, style = MaterialTheme.typography.bodySmall)
        }

        fun buildCleanedPlan(): WorkoutPlan = initialPlan.copy(
            name = planName.trim(),
            daysPerWeek = days.size,
            notes = planNotes.trim(),
            days = days.map { day ->
                day.copy(
                    title = day.title.trim(),
                    exercises = day.exercises.map { ex ->
                        ex.copy(
                            name = ex.name.trim(),
                            sets = ex.sets.coerceIn(1, 12),
                            reps = ex.reps.trim().ifBlank { "10" },
                            restSec = ex.restSec.coerceIn(15, 600),
                        )
                    }
                )
            }
        )

        fun persist(applyNow: Boolean) {
            val cleaned = buildCleanedPlan()
            val obj = WorkoutPlanValidator.toJson(cleaned)
            if (cleaned.name.isBlank() || cleaned.days.any { it.title.isBlank() || it.exercises.any { e -> e.name.isBlank() } }) {
                errorMessage = tr("Fill in the plan name, day titles and exercise names.")
            } else if (store.put("workout_plan", obj)) {
                if (applyNow) WorkoutPlanValidator.applyPlanAsTemplates(store, cleaned)
                onSaved()
            } else {
                errorMessage = tr("Could not save workout plan.")
            }
        }

        Button(
            onClick = { persist(applyNow = true) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            enabled = planName.isNotBlank() && days.isNotEmpty()
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(SpaceSm))
            Text(tr("Save & apply plan"))
        }
        OutlinedButton(
            onClick = { persist(applyNow = false) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            enabled = planName.isNotBlank() && days.isNotEmpty()
        ) {
            Text(tr("Save only"))
        }
    }
}

private fun updateExercise(
    days: List<WorkoutPlanDay>,
    dayIndex: Int,
    exIndex: Int,
    transform: (WorkoutPlanExercise) -> WorkoutPlanExercise,
): List<WorkoutPlanDay> = days.mapIndexed { dIdx, d ->
    if (dIdx != dayIndex) d
    else d.copy(exercises = d.exercises.mapIndexed { eIdx, e -> if (eIdx == exIndex) transform(e) else e })
}
