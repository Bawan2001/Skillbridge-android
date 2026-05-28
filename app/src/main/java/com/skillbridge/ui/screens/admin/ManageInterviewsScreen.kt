package com.skillbridge.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.model.Interview
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.InterviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageInterviewsScreen(
    onNavigateBack: () -> Unit,
    viewModel: InterviewViewModel = viewModel()
) {
    val state = viewModel.state.value
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var interviewToDelete by remember { mutableStateOf<Interview?>(null) }
    var editingInterview by remember { mutableStateOf<Interview?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadAllInterviews()
    }

    // Filter interviews based on search and status
    val filteredInterviews = remember(state.interviews, searchQuery, selectedStatusFilter) {
        state.interviews.filter { interview ->
            val matchesQuery = interview.userName.contains(searchQuery, ignoreCase = true) ||
                    interview.companyName.contains(searchQuery, ignoreCase = true) ||
                    interview.jobTitle.contains(searchQuery, ignoreCase = true)
            val matchesStatus = when (selectedStatusFilter) {
                "Scheduled" -> interview.status.equals("Scheduled", ignoreCase = true)
                "Accepted" -> interview.status.equals("Accepted", ignoreCase = true)
                "Rejected" -> interview.status.equals("Rejected", ignoreCase = true)
                "Completed" -> interview.status.equals("Completed", ignoreCase = true)
                else -> true
            }
            matchesQuery && matchesStatus
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Manage Schedules",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(DarkBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                // Search Bar
                SkillBridgeTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search by candidate, company or job role",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                // Status Filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf("All", "Scheduled", "Accepted", "Rejected", "Completed")
                    filters.forEach { filter ->
                        val isSelected = selectedStatusFilter == filter
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStatusFilter = filter },
                            label = { Text(filter) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DarkCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = PrimaryBlue.copy(alpha = 0.2f),
                                selectedLabelColor = PrimaryBlue
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = DarkSurfaceVariant,
                                selectedBorderColor = PrimaryBlue
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                if (state.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryBlue)
                    }
                } else if (state.error != null) {
                    ErrorScreen(
                        message = state.error,
                        onRetry = { viewModel.loadAllInterviews() }
                    )
                } else if (filteredInterviews.isEmpty()) {
                    EmptyStateScreen(
                        icon = "🗓️",
                        title = "No Schedules Found",
                        subtitle = "No platform interviews matched your criteria."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filteredInterviews) { interview ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkCard)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = interview.userName,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp
                                            )
                                            Text(
                                                text = "Company: ${interview.companyName}",
                                                color = TextSecondary,
                                                fontSize = 13.sp,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                            Text(
                                                text = "Role: ${interview.jobTitle}",
                                                color = PrimaryBlue,
                                                fontSize = 13.sp,
                                                modifier = Modifier.padding(top = 2.dp),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(onClick = { editingInterview = interview }) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Edit Schedule",
                                                    tint = SecondaryTeal
                                                )
                                            }

                                            IconButton(onClick = { interviewToDelete = interview }) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Cancel/Delete Schedule",
                                                    tint = StatusError
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Schedule Details
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "📅 Date: ${interview.date}",
                                            color = TextSecondary,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "⏰ Time: ${interview.time}",
                                            color = TextSecondary,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "📍 Format: ${interview.type}",
                                            color = TextSecondary,
                                            fontSize = 13.sp
                                        )
                                        if (interview.notes.isNotEmpty()) {
                                            Text(
                                                text = "📝 Notes: ${interview.notes}",
                                                color = TextSecondary,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        StatusBadge(status = interview.status)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Edit Interview Dialog overlay
            editingInterview?.let { interview ->
                EditInterviewDialog(
                    interview = interview,
                    onDismiss = { editingInterview = null },
                    onConfirm = { updated ->
                        viewModel.updateInterview(updated)
                        editingInterview = null
                    }
                )
            }

            // Delete Confirmation Dialog
            interviewToDelete?.let { interview ->
                AlertDialog(
                    onDismissRequest = { interviewToDelete = null },
                    title = {
                        Text(
                            text = "Cancel Interview Schedule?",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = "Are you sure you want to permanently cancel and delete the interview for ${interview.userName} with ${interview.companyName}?",
                            color = TextSecondary
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.deleteInterview(interview.interviewId)
                                interviewToDelete = null
                            }
                        ) {
                            Text("Delete / Cancel", color = StatusError)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { interviewToDelete = null }) {
                            Text("Dismiss", color = TextSecondary)
                        }
                    },
                    containerColor = DarkSurface,
                    textContentColor = TextSecondary,
                    titleContentColor = Color.White
                )
            }
        }
    }
}
