package com.skillbridge.ui.screens.jobseeker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import com.skillbridge.ui.components.StatusBadge
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.ApplicationViewModel
import com.skillbridge.ui.viewmodel.InterviewViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MyApplicationsScreen(
    onNavigateBack: () -> Unit,
    viewModel: ApplicationViewModel = viewModel(),
    interviewViewModel: InterviewViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value
    val interviewState = interviewViewModel.state.value
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var applicationToWithdrawId by remember { mutableStateOf("") }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && currentUserId.isNotEmpty()) {
                viewModel.loadUserApplications(currentUserId)
                interviewViewModel.loadUserInterviews(currentUserId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "My Applications",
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
            } else if (state.applications.isEmpty()) {
                EmptyStateScreen(
                    icon = "📄",
                    title = "No applications submitted",
                    subtitle = "Search for jobs and apply to see them here"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.applications) { application ->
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
                                            text = application.jobTitle,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = application.companyName,
                                            color = PrimaryBlue,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(top = 2.dp),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            applicationToWithdrawId = application.applicationId
                                            showWithdrawDialog = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Withdraw",
                                            tint = TextTertiary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Applied on: ${dateFormatter.format(Date(application.timestamp))}",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                    StatusBadge(status = application.status)
                                }

                                if (application.status.equals("Interview Scheduled", ignoreCase = true)) {
                                    val matchingInterview = interviewState.interviews.find { it.jobId == application.jobId }
                                    if (matchingInterview != null) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Text(
                                                    text = "🤝 Interview Invitation",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = "📅 Date: ${matchingInterview.date}",
                                                    color = TextSecondary,
                                                    fontSize = 12.sp
                                                )
                                                Text(
                                                    text = "⏰ Time: ${matchingInterview.time}",
                                                    color = TextSecondary,
                                                    fontSize = 12.sp
                                                )
                                                Text(
                                                    text = "📍 Format: ${matchingInterview.type}",
                                                    color = TextSecondary,
                                                    fontSize = 12.sp
                                                )
                                                if (matchingInterview.notes.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = "📝 Info: ${matchingInterview.notes}",
                                                        color = TextSecondary,
                                                        fontSize = 12.sp,
                                                        lineHeight = 16.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showWithdrawDialog) {
                AlertDialog(
                    onDismissRequest = { showWithdrawDialog = false },
                    title = { Text("Withdraw Application", color = Color.White) },
                    text = { Text("Are you sure you want to withdraw this application? You may not be able to reapply.", color = TextSecondary) },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteApplication(applicationToWithdrawId)
                            showWithdrawDialog = false
                        }) {
                            Text("Withdraw", color = StatusError)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showWithdrawDialog = false }) {
                            Text("Cancel", color = PrimaryBlue)
                        }
                    },
                    containerColor = DarkCard
                )
            }
        }
    }
}
