package com.progressone.nativeapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

internal object DateTimePickerMath {
    private val HOUR_MINUTE_REGEX = Regex("^\\d{2}:\\d{2}$")

    fun isoDateToEpochMillis(iso: String): Long? {
        val trimmed = iso.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            LocalDate.parse(trimmed).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }.getOrNull()
    }

    fun epochMillisToIsoDate(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

    fun parseHourMinute(hhmm: String): Pair<Int, Int>? {
        val trimmed = hhmm.trim()
        if (!HOUR_MINUTE_REGEX.matches(trimmed)) return null
        val hour = trimmed.substring(0, 2).toIntOrNull() ?: return null
        val minute = trimmed.substring(3, 5).toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour to minute
    }

    fun formatHourMinute(hour: Int, minute: Int): String =
        "%02d:%02d".format(Locale.US, hour, minute)
}

@Composable
private fun PickerReadOnlyField(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = true,
            singleLine = true,
            label = { Text(tr(label)) },
            trailingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = tr(label),
                )
            },
            shape = shape,
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .clickable(onClick = onClick)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatePickerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowClear: Boolean = false,
    showTodayButton: Boolean = false,
) {
    var showDialog by remember { mutableStateOf(false) }

    PickerReadOnlyField(
        label = label,
        value = value,
        icon = Icons.Rounded.CalendarToday,
        modifier = modifier,
        onClick = { showDialog = true },
    )

    if (showDialog) {
        val initialMillis = DateTimePickerMath.isoDateToEpochMillis(value)
            ?: DateTimePickerMath.isoDateToEpochMillis(LocalDate.now().toString())
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selected = pickerState.selectedDateMillis
                        if (selected != null) {
                            onValueChange(DateTimePickerMath.epochMillisToIsoDate(selected))
                        }
                        showDialog = false
                    }
                ) {
                    Text(tr("Confirm"))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (allowClear) {
                        TextButton(
                            onClick = {
                                onValueChange("")
                                showDialog = false
                            }
                        ) {
                            Text(tr("Clear"))
                        }
                    }
                    if (showTodayButton) {
                        TextButton(
                            onClick = {
                                onValueChange(LocalDate.now().toString())
                                showDialog = false
                            }
                        ) {
                            Text(tr("Today"))
                        }
                    }
                    TextButton(onClick = { showDialog = false }) {
                        Text(tr("Cancel"))
                    }
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimePickerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowClear: Boolean = false,
) {
    var showDialog by remember { mutableStateOf(false) }

    PickerReadOnlyField(
        label = label,
        value = value,
        icon = Icons.Rounded.Schedule,
        modifier = modifier,
        onClick = { showDialog = true },
    )

    if (showDialog) {
        val (initialHour, initialMinute) = DateTimePickerMath.parseHourMinute(value) ?: (9 to 0)
        val timeState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = true,
        )

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(tr(label)) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    TimePicker(state = timeState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onValueChange(DateTimePickerMath.formatHourMinute(timeState.hour, timeState.minute))
                        showDialog = false
                    }
                ) {
                    Text(tr("Confirm"))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (allowClear) {
                        TextButton(
                            onClick = {
                                onValueChange("")
                                showDialog = false
                            }
                        ) {
                            Text(tr("Clear"))
                        }
                    }
                    TextButton(onClick = { showDialog = false }) {
                        Text(tr("Cancel"))
                    }
                }
            },
        )
    }
}
