package com.skillbridge.ui.screens.company

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AuthViewModel
import com.skillbridge.ui.viewmodel.CompanyViewModel
import com.skillbridge.ui.viewmodel.JobViewModel

@Composable
fun CompanyDashboardScreen(
    onNavigateToPostJob: () -> Unit,
    onNavigateToMyJobs: () -> Unit,
    onNavigateToInterviews: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToContact: () -> Unit,
    onNavigateToViewApplicants: (String) -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = viewModel(),
    companyViewModel: CompanyViewModel = viewModel(),
    jobViewModel: JobViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val authState = authViewModel.state.value
    val companyState = companyViewModel.state.value
    val jobState = jobViewModel.state.value

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            companyViewModel.loadCompaniesByOwner(currentUserId)
        }
    }

    LaunchedEffect(companyState.companies) {
        val company = companyState.companies.firstOrNull()
        if (company != null) {
            jobViewModel.loadJobsByCompany(currentUserId)
        }
    }

    LaunchedEffect(authState.isAuthenticated) {
        if (!authState.isAuthenticated) {
            onLogout()
        }
    }

    val company = companyState.companies.firstOrNull()

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Employer Portal",
                actions = {
                    IconButton(onClick = { authViewModel.signOut() }) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                }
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
            if (companyState.isLoading || jobState.isLoading) {
                CircularProgressIndicator(
                    color = PrimaryBlue,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // Profile/Branding header
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            if (company != null) {
                                Text(
                                    text = company.name,
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${company.industry} • ${company.location}",
                                    color = TextSecondary,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Status Badge
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Status: ", color = TextSecondary, fontSize = 13.sp)
                                    StatusBadge(status = if (company.isApproved) "Approved" else "Pending")
                                }

                                if (!company.isApproved) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 16.dp),
                                        colors = CardDefaults.cardColors(containerColor = StatusWarning.copy(alpha = 0.1f)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = "⚠️ Your company profile is pending admin approval. You can draft postings but candidates won't see them until approval.",
                                            color = StatusWarning,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(12.dp),
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "🏢 No Company Profile Found",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "You need to set up your corporate company details before you can post jobs.",
                                            color = TextSecondary,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        GradientButton(
                                            text = "Create Company Profile",
                                            onClick = onNavigateToProfile
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (company != null) {
                        // Quick Stats
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                val jobsCount = jobState.jobs.size
                                DashboardStatCard(
                                    title = "Active Jobs",
                                    value = jobsCount.toString(),
                                    icon = "💼",
                                    gradientColors = listOf(PrimaryBlue, AccentPurple),
                                    modifier = Modifier.weight(1f)
                                )
                                DashboardStatCard(
                                    title = "Applicants",
                                    value = "Check Jobs",
                                    icon = "👥",
                                    gradientColors = listOf(SecondaryTeal, SecondaryTealDark),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Navigation
                        item {
                            SectionHeader(title = "Employer Actions")
                        }

                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DashboardActionCard(
                                    title = "Post a New Job",
                                    subtitle = "Create active vacancy postings",
                                    icon = "➕",
                                    onClick = onNavigateToPostJob,
                                    accentColor = PrimaryBlue
                                )
                                DashboardActionCard(
                                    title = "Manage Job Postings",
                                    subtitle = "View applicant records & edit jobs",
                                    icon = "📋",
                                    onClick = onNavigateToMyJobs,
                                    accentColor = SecondaryTeal
                                )
                                DashboardActionCard(
                                    title = "Interviews Organizer",
                                    subtitle = "Check your scheduled dates",
                                    icon = "🗓️",
                                    onClick = onNavigateToInterviews,
                                    accentColor = AccentPurple
                                )
                                DashboardActionCard(
                                    title = "Edit Corporate Profile",
                                    subtitle = "Modify workspace details",
                                    icon = "🏢",
                                    onClick = onNavigateToProfile,
                                    accentColor = AccentPink
                                )
                                DashboardActionCard(
                                    title = "Submit Support Request",
                                    subtitle = "Send comments or queries to Admin",
                                    icon = "📬",
                                    onClick = onNavigateToContact,
                                    accentColor = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
