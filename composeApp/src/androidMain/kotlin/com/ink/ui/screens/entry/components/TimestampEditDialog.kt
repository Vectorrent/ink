package com.ink.ui.screens.entry.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimestampEditDialog(
    currentTimestamp: LocalDateTime,
    onDismiss: () -> Unit,
    onConfirm: (LocalDateTime) -> Unit
) {
    var selectedHour by remember { mutableIntStateOf(currentTimestamp.hour) }
    var selectedMinute by remember { mutableIntStateOf(currentTimestamp.minute) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = currentTimestamp
            .toInstant(TimeZone.currentSystemDefault())
            .toEpochMilliseconds()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Timestamp") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Date picker
                DatePicker(
                    state = datePickerState,
                    modifier = Modifier.fillMaxWidth()
                )

                // Time picker (simple hour and minute selectors)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column {
                        Text("Hour", style = MaterialTheme.typography.labelSmall)
                        OutlinedTextField(
                            value = selectedHour.toString().padStart(2, '0'),
                            onValueChange = { value ->
                                value.toIntOrNull()?.let { hour ->
                                    if (hour in 0..23) selectedHour = hour
                                }
                            },
                            modifier = Modifier.width(80.dp)
                        )
                    }

                    Column {
                        Text("Minute", style = MaterialTheme.typography.labelSmall)
                        OutlinedTextField(
                            value = selectedMinute.toString().padStart(2, '0'),
                            onValueChange = { value ->
                                value.toIntOrNull()?.let { minute ->
                                    if (minute in 0..59) selectedMinute = minute
                                }
                            },
                            modifier = Modifier.width(80.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedDateMillis = datePickerState.selectedDateMillis
                    if (selectedDateMillis != null) {
                        val date = Instant.fromEpochMilliseconds(selectedDateMillis)
                            .toLocalDateTime(TimeZone.UTC).date

                        val newTimestamp = LocalDateTime(
                            year = date.year,
                            monthNumber = date.monthNumber,
                            dayOfMonth = date.dayOfMonth,
                            hour = selectedHour,
                            minute = selectedMinute,
                            second = 0,
                            nanosecond = 0
                        )
                        onConfirm(newTimestamp)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
