package com.skillbridge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.skillbridge.data.model.Interview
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
    var notes by remember { mutableStateOf(interview.notes) }
    var selectedType by remember { mutableStateOf(interview.type) }
    var selectedStatus by remember { mutableStateOf(interview.status) }

    var dateError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }

    val interviewTypes = listOf("Video Call", "In-person", "Phone Call")
    val interviewStatuses = listOf("Scheduled", "Accepted", "Rejected", "Completed")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Edit Interview Invitation",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.align(Alignment.Start)
                )

                // Info Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Candidate: ${interview.userName}",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Company: ${interview.companyName}",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Text(
                            text = "Job Role: ${interview.jobTitle}",
                            color = PrimaryBlue,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // Date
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

                // Time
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

                // Format Label
                Text(
                    text = "Interview Format",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Start)
                )

                // Choice Chips for Format
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(interviewTypes) { type ->
                        val isSelected = selectedType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedType = type },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DarkCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                // Status Label
                Text(
                    text = "Interview Status",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Start)
                )

                // Choice Chips for Status
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(interviewStatuses) { status ->
                        val isSelected = selectedStatus == status
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStatus = status },
                            label = { Text(status) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DarkCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = SecondaryTeal,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                // Notes
                SkillBridgeTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Notes (link, address, details)",
                    singleLine = false,
                    maxLines = 4,
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = TextSecondary, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            var hasError = false
                            if (date.isBlank()) {
                                dateError = "Date is required"
                                hasError = true
                            }
                            if (time.isBlank()) {
                                timeError = "Time is required"
                                hasError = true
                            }

                            if (!hasError) {
                                onConfirm(
                                    interview.copy(
                                        date = date,
                                        time = time,
                                        type = selectedType,
                                        status = selectedStatus,
                                        notes = notes
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Details", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
