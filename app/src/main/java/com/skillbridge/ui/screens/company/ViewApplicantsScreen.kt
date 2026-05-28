package com.skillbridge.ui.screens.company

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.ui.components.EmptyStateScreen
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.components.StatusBadge
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.ApplicationViewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Interview
import com.skillbridge.ui.components.EditInterviewDialog
import com.skillbridge.ui.viewmodel.InterviewViewModel
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

@Composable
fun ViewApplicantsScreen(
    jobId: String,
    onNavigateToScheduleInterview: (userId: String, applicationId: String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ApplicationViewModel = viewModel(),
    interviewViewModel: InterviewViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value
    val interviewState = interviewViewModel.state.value
    val context = LocalContext.current

    var editingInterview by remember { mutableStateOf<Interview?>(null) }
    var interviewToDelete by remember { mutableStateOf<Interview?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, jobId, currentUserId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (currentUserId.isNotEmpty()) {
                    viewModel.loadJobApplications(jobId, currentUserId)
                    interviewViewModel.loadCompanyInterviews(currentUserId)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Job Applicants",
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
                    icon = "👥",
                    title = "No applications received",
                    subtitle = "When candidates submit their profiles for this job, they will show up here"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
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
                                            text = application.userName,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = application.userEmail,
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                    StatusBadge(status = application.status)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Cover Letter
                                Text(
                                    text = "Cover Letter:",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = application.coverLetter,
                                    color = TextSecondary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                                    lineHeight = 18.sp
                                )

                                // CV Link
                                if (application.cvUrl.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(application.cvUrl))
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                // Handle no PDF viewer installed
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("View CV Document (PDF)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }

                                // Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (application.status.equals("Pending", ignoreCase = true)) {
                                        Button(
                                            onClick = { viewModel.updateStatus(application.applicationId, "Rejected") },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusError.copy(alpha = 0.15f), contentColor = StatusError),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Reject", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = { viewModel.updateStatus(application.applicationId, "Accepted") },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess.copy(alpha = 0.15f), contentColor = StatusSuccess),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Accept", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    if (application.status.equals("Accepted", ignoreCase = true)) {
                                        Button(
                                            onClick = { onNavigateToScheduleInterview(application.userId, application.applicationId) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Schedule Interview", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    if (application.status.equals("Interview Scheduled", ignoreCase = true)) {
                                        val matchingInterview = interviewState.interviews.find { it.userId == application.userId && it.jobId == application.jobId }
                                        if (matchingInterview != null) {
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(14.dp)) {
                                                        Text(
                                                            text = "🗓️ Scheduled Interview Details",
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
                                                                text = "📝 Notes: ${matchingInterview.notes}",
                                                                color = TextSecondary,
                                                                fontSize = 12.sp,
                                                                lineHeight = 16.sp
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Button(
                                                        onClick = { editingInterview = matchingInterview },
                                                        modifier = Modifier.weight(1f),
                                                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text("Reschedule", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    Button(
                                                        onClick = { interviewToDelete = matchingInterview },
                                                        modifier = Modifier.weight(1f),
                                                        colors = ButtonDefaults.buttonColors(containerColor = StatusError.copy(alpha = 0.15f), contentColor = StatusError),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
            }

            // Edit Interview Dialog overlay
            editingInterview?.let { interview ->
                EditInterviewDialog(
                    interview = interview,
                    onDismiss = { editingInterview = null },
                    onConfirm = { updated ->
                        interviewViewModel.updateInterview(updated)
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
                            text = "Cancel Interview?",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = "Are you sure you want to permanently cancel and delete the interview schedule for ${interview.userName}?",
                            color = TextSecondary
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val app = state.applications.find { it.userId == interview.userId && it.jobId == interview.jobId }
                                if (app != null) {
                                    viewModel.updateStatus(app.applicationId, "Accepted")
                                }
                                interviewViewModel.deleteInterview(interview.interviewId)
                                interviewToDelete = null
                            }
                        ) {
                            Text("Confirm Cancel", color = StatusError)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { interviewToDelete = null }) {
                            Text("No, Keep it", color = TextSecondary)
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
