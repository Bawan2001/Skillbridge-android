package com.skillbridge.ui.screens.company

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.ui.components.EmptyStateScreen
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.JobViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CompanyJobsScreen(
    onNavigateToEditJob: (String) -> Unit,
    onNavigateToViewApplicants: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: JobViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value
    var showDeleteDialog by remember { mutableStateOf(false) }
    var jobToDeleteId by remember { mutableStateOf("") }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && currentUserId.isNotEmpty()) {
                viewModel.loadJobsByCompany(currentUserId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "My Vacancies",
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
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = PrimaryBlue,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (state.error != null) {
                Text(
                    text = state.error,
                    color = StatusError,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )
            } else if (state.jobs.isEmpty()) {
                EmptyStateScreen(
                    icon = "💼",
                    title = "No vacancies published",
                    subtitle = "Tap 'Post Job' in your dashboard to publish a job vacancy"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.jobs) { job ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            shape = RoundedCornerShape(20.dp)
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
                                            text = job.title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = "Posted: ${dateFormatter.format(Date(job.timestamp))}",
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }

                                    Row {
                                        IconButton(onClick = { onNavigateToEditJob(job.jobId) }) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = PrimaryBlue
                                            )
                                        }
                                        IconButton(onClick = {
                                            jobToDeleteId = job.jobId
                                            showDeleteDialog = true
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = StatusError
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(job.location, fontSize = 11.sp) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                containerColor = DarkSurfaceVariant,
                                                labelColor = TextSecondary
                                            ),
                                            border = null
                                        )
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(job.type, fontSize = 11.sp) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                containerColor = PrimaryBlue.copy(alpha = 0.1f),
                                                labelColor = PrimaryBlue
                                            ),
                                            border = null
                                        )
                                    }

                                    Button(
                                        onClick = { onNavigateToViewApplicants(job.jobId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Applicants", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Vacancy", color = Color.White) },
                    text = { Text("Are you sure you want to delete this job posting? This action cannot be undone.", color = TextSecondary) },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteJob(jobToDeleteId)
                            showDeleteDialog = false
                        }) {
                            Text("Delete", color = StatusError)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Cancel", color = PrimaryBlue)
                        }
                    },
                    containerColor = DarkCard
                )
            }
        }
    }
}
