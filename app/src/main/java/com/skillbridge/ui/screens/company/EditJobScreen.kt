package com.skillbridge.ui.screens.company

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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.model.Job
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.PostJobViewModel

@Composable
fun EditJobScreen(
    jobId: String,
    onJobUpdated: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: PostJobViewModel = viewModel()
) {
    val state = viewModel.state.value

    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var requirements by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Full-time") }

    var titleError by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var salaryError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }
    var requirementsError by remember { mutableStateOf<String?>(null) }

    val jobTypes = listOf("Full-time", "Part-time", "Remote", "Contract")

    LaunchedEffect(jobId) {
        viewModel.loadJob(jobId)
    }

    // Populate fields when job is loaded
    LaunchedEffect(state.job) {
        state.job?.let { job ->
            title = job.title
            location = job.location
            salary = job.salary
            selectedType = job.type
            description = job.description
            requirements = job.requirements
        }
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.resetSuccess()
            onJobUpdated()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Modify Vacancy",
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
            if (state.isLoading && state.job == null) {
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
                    // Title
                    SkillBridgeTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = null
                        },
                        label = "Job Title",
                        isError = titleError != null,
                        errorMessage = titleError
                    )

                    // Location
                    SkillBridgeTextField(
                        value = location,
                        onValueChange = {
                            location = it
                            locationError = null
                        },
                        label = "Location (City, Country or 'Remote')",
                        isError = locationError != null,
                        errorMessage = locationError
                    )

                    // Salary
                    SkillBridgeTextField(
                        value = salary,
                        onValueChange = {
                            salary = it
                            salaryError = null
                        },
                        label = "Salary",
                        isError = salaryError != null,
                        errorMessage = salaryError
                    )

                    // Job Type selector label
                    Text(
                        text = "Job Employment Type",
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
                        items(jobTypes) { type ->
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

                    // Description
                    SkillBridgeTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            descriptionError = null
                        },
                        label = "Job Description",
                        singleLine = false,
                        maxLines = 8,
                        minLines = 4,
                        isError = descriptionError != null,
                        errorMessage = descriptionError
                    )

                    // Requirements
                    SkillBridgeTextField(
                        value = requirements,
                        onValueChange = {
                            requirements = it
                            requirementsError = null
                        },
                        label = "Requirements",
                        singleLine = false,
                        maxLines = 8,
                        minLines = 4,
                        isError = requirementsError != null,
                        errorMessage = requirementsError
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.error != null) {
                        Text(
                            text = state.error,
                            color = StatusError,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Post Button
                    GradientButton(
                        text = "Save Vacancy Details",
                        isLoading = state.isLoading,
                        onClick = {
                            var hasError = false
                            if (title.isBlank()) {
                                titleError = "Job title is required"
                                hasError = true
                            }
                            if (location.isBlank()) {
                                locationError = "Location is required"
                                hasError = true
                            }
                            if (salary.isBlank()) {
                                salaryError = "Salary details are required"
                                hasError = true
                            }
                            if (description.isBlank()) {
                                descriptionError = "Job description is required"
                                hasError = true
                            }
                            if (requirements.isBlank()) {
                                requirementsError = "Qualifications are required"
                                hasError = true
                            }

                            if (!hasError) {
                                val currentJob = state.job
                                if (currentJob != null) {
                                    val updatedJob = currentJob.copy(
                                        title = title,
                                        location = location,
                                        salary = salary,
                                        type = selectedType,
                                        description = description,
                                        requirements = requirements
                                    )
                                    viewModel.updateJob(updatedJob)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
