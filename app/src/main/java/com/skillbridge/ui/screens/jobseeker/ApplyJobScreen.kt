package com.skillbridge.ui.screens.jobseeker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Application
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.JobDetailViewModel
import com.skillbridge.ui.viewmodel.ResourceViewModel

@Composable
fun ApplyJobScreen(
    jobId: String,
    onApplicationSubmitted: () -> Unit,
    onNavigateBack: () -> Unit,
    jobDetailViewModel: JobDetailViewModel = viewModel(),
    resourceViewModel: ResourceViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val currentUserName = FirebaseModule.currentUserName
    val currentUserEmail = FirebaseModule.currentUserEmail

    val jobState = jobDetailViewModel.state.value
    val resourceState = resourceViewModel.state.value

    var coverLetter by remember { mutableStateOf("") }
    var coverLetterError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(jobId, currentUserId) {
        jobDetailViewModel.loadJob(jobId, currentUserId)
        if (currentUserId.isNotEmpty()) {
            resourceViewModel.loadResource(currentUserId)
        }
    }

    LaunchedEffect(jobState.isApplySuccess) {
        if (jobState.isApplySuccess) {
            jobDetailViewModel.resetApplySuccess()
            onApplicationSubmitted()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Submit Application",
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
            if (jobState.isLoading || resourceState.isLoading) {
                CircularProgressIndicator(
                    color = PrimaryBlue,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                val job = jobState.job
                val resource = resourceState.resource
                val cvUrl = resource?.cvUrl ?: ""
                val cvName = resource?.cvFileName ?: ""

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (job != null) {
                        // Job brief card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Applying For",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = job.title,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    text = "${job.companyName} • ${job.location}",
                                    color = PrimaryBlue,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // CV Attachment Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Your Curriculum Vitae (CV)",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                if (cvUrl.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = DarkSurfaceVariant,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "📄", fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column {
                                            Text(
                                                text = cvName,
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = "Ready to submit",
                                                color = StatusSuccess,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "No CV uploaded in your resources profile yet.",
                                            color = TextSecondary,
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Note: You can proceed applying with a mock text profile or upload a PDF under the CV upload screen.",
                                            color = StatusWarning,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Cover Letter Input
                        SkillBridgeTextField(
                            value = coverLetter,
                            onValueChange = {
                                coverLetter = it
                                coverLetterError = null
                            },
                            label = "Cover Letter / Pitch",
                            singleLine = false,
                            maxLines = 8,
                            minLines = 4,
                            isError = coverLetterError != null,
                            errorMessage = coverLetterError
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        if (jobState.error != null) {
                            Text(
                                text = jobState.error,
                                color = StatusError,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }

                        // Submit Button
                        GradientButton(
                            text = "Submit Application",
                            onClick = {
                                if (coverLetter.isBlank()) {
                                    coverLetterError = "Cover letter is required"
                                } else {
                                    val application = Application(
                                        jobId = job.jobId,
                                        jobTitle = job.title,
                                        companyId = job.companyId,
                                        companyName = job.companyName,
                                        userId = currentUserId,
                                        userName = currentUserName,
                                        userEmail = currentUserEmail,
                                        status = "Pending",
                                        cvUrl = cvUrl,
                                        coverLetter = coverLetter
                                    )
                                    jobDetailViewModel.applyForJob(application)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
