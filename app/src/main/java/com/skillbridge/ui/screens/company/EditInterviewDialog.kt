package com.skillbridge.ui.screens.company

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skillbridge.data.model.Interview
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditInterviewDialog(
    interview: Interview,
    onDismiss: () -> Unit,
    onConfirm: (Interview) -> Unit
) {
    var date by remember { mutableStateOf(interview.date) }
    var time by remember { mutableStateOf(interview.time) }
    var type by remember { mutableStateOf(interview.type) }
    var notes by remember { mutableStateOf(interview.notes) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Interview",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SkillBridgeTextField(
                    value = date,
                    onValueChange = {
                        date = it
                        dateError = null
                    },
                    label = "Date (e.g. June 15, 2026)",
                    isError = dateError != null,
                    errorMessage = dateError
                )
                SkillBridgeTextField(
                    value = time,
                    onValueChange = {
                        time = it
                        timeError = null
                    },
                    label = "Time (e.g. 2:30 PM)",
                    isError = timeError != null,
                    errorMessage = timeError
                )
                // Interview Type Dropdown (simple chip selection)
                val types = listOf("Video Call", "In-person", "Phone Call")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    types.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DarkCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                SkillBridgeTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Additional Notes",
                    singleLine = false,
                    maxLines = 5,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            GradientButton(
                text = "Save",
                onClick = {
                    var hasError = false
                    if (date.isBlank()) {
                        dateError = "Date required"
                        hasError = true
                    }
                    if (time.isBlank()) {
                        timeError = "Time required"
                        hasError = true
                    }
                    if (!hasError) {
                        val updated = interview.copy(
                            date = date,
                            time = time,
                            type = type,
                            notes = notes
                        )
                        onConfirm(updated)
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = DarkSurface,
        textContentColor = TextSecondary,
        titleContentColor = Color.White
    )
}
