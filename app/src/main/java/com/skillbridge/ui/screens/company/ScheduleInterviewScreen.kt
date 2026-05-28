package com.skillbridge.ui.screens.company

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Interview
import com.skillbridge.data.repository.JobRepository
import com.skillbridge.data.repository.UserRepository
import com.skillbridge.data.repository.ApplicationRepository
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.InterviewViewModel
import kotlinx.coroutines.launch

@Composable
fun ScheduleInterviewScreen(
    userId: String,
    jobId: String,
    onInterviewScheduled: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: InterviewViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value

    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Video Call") }

    var dateError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }

    var candidateName by remember { mutableStateOf("Candidate") }
    var jobTitle by remember { mutableStateOf("Job") }
    var companyName by remember { mutableStateOf("Company") }
    var isDataLoading by remember { mutableStateOf(true) }

    val interviewTypes = listOf("Video Call", "In-person", "Phone Call")

    val scope = rememberCoroutineScope()

    LaunchedEffect(userId, jobId) {
        scope.launch {
            try {
                val candidateResult = UserRepository().getUser(userId)
                candidateResult.fold(
                    onSuccess = { candidateName = it.name },
                    onFailure = {}
                )

                val jobResult = JobRepository().getJob(jobId)
                jobResult.fold(
                    onSuccess = {
                        jobTitle = it.title
                        companyName = it.companyName
                    },
                    onFailure = {}
                )
            } catch (e: Exception) {
                // Ignore
            } finally {
                isDataLoading = false
            }
        }
    }

    LaunchedEffect(state.isCreateSuccess) {
        if (state.isCreateSuccess) {
            viewModel.resetCreateSuccess()
            onInterviewScheduled()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Schedule Interview",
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
            if (isDataLoading || state.isLoading) {
                CircularProgressIndicator(
                    color = PrimaryBlue,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Candidate & Job Info Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Candidate: $candidateName",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Role: $jobTitle",
                                color = TextSecondary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    // Date Input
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

                    // Time Input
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

                    // Type label
                    Text(
                        text = "Interview Format",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    // Choice Chips Row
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

                    // Notes
                    SkillBridgeTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Additional Notes (e.g. link or location details)",
                        singleLine = false,
                        maxLines = 6,
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (state.error != null) {
                        Text(
                            text = state.error,
                            color = StatusError,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Submit Button
                    GradientButton(
                        text = "Book Interview Invite",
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
                                val interview = Interview(
                                    userId = userId,
                                    userName = candidateName,
                                    companyId = currentUserId,
                                    companyName = companyName,
                                    jobId = jobId,
                                    jobTitle = jobTitle,
                                    date = date,
                                    time = time,
                                    type = selectedType,
                                    notes = notes,
                                    status = "Scheduled"
                                )
                                viewModel.createInterview(interview)

                                // Update application status to "Interview Scheduled"
                                scope.launch {
                                    try {
                                        val appRepo = ApplicationRepository()
                                        appRepo.getApplicationsByUser(userId).fold(
                                            onSuccess = { apps ->
                                                val app = apps.find { it.jobId == jobId }
                                                if (app != null) {
                                                    appRepo.updateApplicationStatus(app.applicationId, "Interview Scheduled")
                                                }
                                            },
                                            onFailure = {}
                                        )
                                    } catch (e: Exception) {
                                        // Ignore
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
