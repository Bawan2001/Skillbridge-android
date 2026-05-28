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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Job
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.CompanyViewModel
import com.skillbridge.ui.viewmodel.PostJobViewModel

@Composable
fun PostJobScreen(
    onJobPosted: () -> Unit,
    onNavigateBack: () -> Unit,
    postJobViewModel: PostJobViewModel = viewModel(),
    companyViewModel: CompanyViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val postState = postJobViewModel.state.value
    val companyState = companyViewModel.state.value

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

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            companyViewModel.loadCompaniesByOwner(currentUserId)
        }
    }

    LaunchedEffect(postState.isSuccess) {
        if (postState.isSuccess) {
            postJobViewModel.resetSuccess()
            onJobPosted()
        }
    }

    val company = companyState.companies.firstOrNull()

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Post a Vacancy",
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
            if (companyState.isLoading) {
                CircularProgressIndicator(
                    color = PrimaryBlue,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (company == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "⚠️", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "You must create a company profile before posting a job.",
                        color = TextSecondary,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    GradientButton(
                        text = "Go to Profile Setup",
                        onClick = onNavigateBack,
                        modifier = Modifier.width(220.dp)
                    )
                }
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
                        label = "Salary (e.g. $5,000 / month)",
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
                        label = "Detailed Job Description",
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
                        label = "Key Requirements & Qualifications",
                        singleLine = false,
                        maxLines = 8,
                        minLines = 4,
                        isError = requirementsError != null,
                        errorMessage = requirementsError
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (postState.error != null) {
                        Text(
                            text = postState.error,
                            color = StatusError,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Post Button
                    GradientButton(
                        text = "Publish Job Listing",
                        isLoading = postState.isLoading,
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
                                val newJob = Job(
                                    title = title,
                                    location = location,
                                    salary = salary,
                                    type = selectedType,
                                    description = description,
                                    requirements = requirements,
                                    companyId = currentUserId, // companyId maps to corporate owner ID
                                    companyName = company.name,
                                    companyLogoUrl = company.logoUrl,
                                    isActive = true
                                )
                                postJobViewModel.createJob(newJob)
                            }
                        }
                    )
                }
            }
        }
    }
}
