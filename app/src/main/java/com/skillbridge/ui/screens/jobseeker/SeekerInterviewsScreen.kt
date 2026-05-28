package com.skillbridge.ui.screens.jobseeker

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
import androidx.compose.runtime.remember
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
import com.skillbridge.ui.viewmodel.InterviewViewModel

@Composable
fun SeekerInterviewsScreen(
    onNavigateBack: () -> Unit,
    viewModel: InterviewViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && currentUserId.isNotEmpty()) {
                viewModel.loadUserInterviews(currentUserId)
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
                title = "Interview Invites",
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
            } else if (state.interviews.isEmpty()) {
                EmptyStateScreen(
                    icon = "🗓️",
                    title = "No interviews scheduled",
                    subtitle = "When employers schedule interviews with you, they will appear here"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.interviews) { interview ->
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
                                            text = interview.jobTitle,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = interview.companyName,
                                            color = PrimaryBlue,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(top = 2.dp),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    StatusBadge(status = interview.status)
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Details: Date, Time, Type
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

                                // Interactive accept/reject controls if scheduled
                                if (interview.status.equals("Scheduled", ignoreCase = true)) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Button(
                                            onClick = { viewModel.updateStatus(interview.interviewId, "Rejected") },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StatusError.copy(alpha = 0.15f),
                                                contentColor = StatusError
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Reject", fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = { viewModel.updateStatus(interview.interviewId, "Accepted") },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StatusSuccess.copy(alpha = 0.15f),
                                                contentColor = StatusSuccess
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Accept", fontWeight = FontWeight.Bold)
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
