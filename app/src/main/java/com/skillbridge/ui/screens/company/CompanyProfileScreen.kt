package com.skillbridge.ui.screens.company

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Company
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.CompanyViewModel

@Composable
fun CompanyProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: CompanyViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val currentUserEmail = FirebaseModule.currentUserEmail
    val state = viewModel.state.value

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var industry by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var employeeCount by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var industryError by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            viewModel.loadCompaniesByOwner(currentUserId)
        }
    }

    val company = state.companies.firstOrNull()

    // Prepopulate
    LaunchedEffect(company) {
        company?.let {
            name = it.name
            description = it.description
            industry = it.industry
            location = it.location
            website = it.website
            employeeCount = it.employeeCount
        }
    }

    if (state.isCreateSuccess || state.isUpdateSuccess) {
        LaunchedEffect(Unit) {
            snackbarHostState.showSnackbar("Company profile saved successfully!")
            viewModel.resetCreateSuccess()
            viewModel.resetUpdateSuccess()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Company Profile",
                onNavigateBack = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(DarkBackground)
        ) {
            if (state.isLoading && company == null) {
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
                    // Name
                    SkillBridgeTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = null
                        },
                        label = "Company Name",
                        isError = nameError != null,
                        errorMessage = nameError
                    )

                    // Industry
                    SkillBridgeTextField(
                        value = industry,
                        onValueChange = {
                            industry = it
                            industryError = null
                        },
                        label = "Industry (e.g. IT, Healthcare)",
                        isError = industryError != null,
                        errorMessage = industryError
                    )

                    // Office Location
                    SkillBridgeTextField(
                        value = location,
                        onValueChange = {
                            location = it
                            locationError = null
                        },
                        label = "Location (City, Country)",
                        isError = locationError != null,
                        errorMessage = locationError
                    )

                    // Website URL
                    SkillBridgeTextField(
                        value = website,
                        onValueChange = { website = it },
                        label = "Company Website URL"
                    )

                    // Employee size
                    SkillBridgeTextField(
                        value = employeeCount,
                        onValueChange = { employeeCount = it },
                        label = "Number of Employees"
                    )

                    // Corporate Bio
                    SkillBridgeTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Company Description (Detailed)",
                        singleLine = false,
                        maxLines = 6,
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.error != null) {
                        Text(
                            text = state.error,
                            color = StatusError,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Save Button
                    GradientButton(
                        text = "Save Corporate Profile",
                        isLoading = state.isLoading,
                        onClick = {
                            var hasError = false
                            if (name.isBlank()) {
                                nameError = "Company name is required"
                                hasError = true
                            }
                            if (industry.isBlank()) {
                                industryError = "Industry sector is required"
                                hasError = true
                            }
                            if (location.isBlank()) {
                                locationError = "Office location is required"
                                hasError = true
                            }

                            if (!hasError) {
                                if (company != null) {
                                    val updatedCompany = company.copy(
                                        name = name,
                                        description = description,
                                        industry = industry,
                                        location = location,
                                        website = website,
                                        employeeCount = employeeCount
                                    )
                                    viewModel.updateCompany(updatedCompany)
                                } else {
                                    val newCompany = Company(
                                        name = name,
                                        description = description,
                                        industry = industry,
                                        location = location,
                                        website = website,
                                        employeeCount = employeeCount,
                                        ownerId = currentUserId,
                                        email = currentUserEmail,
                                        isApproved = false // Pending admin approval initially!
                                    )
                                    viewModel.createCompany(newCompany)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
