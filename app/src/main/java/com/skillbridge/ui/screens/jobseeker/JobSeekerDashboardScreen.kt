package com.skillbridge.ui.screens.jobseeker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AuthViewModel
import com.skillbridge.ui.viewmodel.JobViewModel

@Composable
fun JobSeekerDashboardScreen(
    onNavigateToJobs: () -> Unit,
    onNavigateToApplications: () -> Unit,
    onNavigateToResources: () -> Unit,
    onNavigateToInterviews: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToContact: () -> Unit,
    onNavigateToJobDetail: (String) -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = viewModel(),
    jobViewModel: JobViewModel = viewModel()
) {
    val authState = authViewModel.state.value
    val jobState = jobViewModel.state.value
    val user = authState.user

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                jobViewModel.loadJobs()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(authState.isAuthenticated) {
        if (!authState.isAuthenticated) {
            onLogout()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "SkillBridge Seeker",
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Header card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Hello, ${user?.name ?: "Seeker"}",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Let's build your professional career today",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // Stats Section
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DashboardStatCard(
                            title = "Applications",
                            value = "Active",
                            icon = "📁",
                            gradientColors = listOf(PrimaryBlue, AccentPurple),
                            modifier = Modifier.weight(1f)
                        )
                        DashboardStatCard(
                            title = "Interviews",
                            value = "Upcoming",
                            icon = "🗓️",
                            gradientColors = listOf(SecondaryTeal, SecondaryTealDark),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Quick Navigation Header
                item {
                    SectionHeader(title = "Manage Career Tools")
                }

                // Quick Actions
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardActionCard(
                            title = "Search & Apply Jobs",
                            subtitle = "Find jobs matching your skills",
                            icon = "🔍",
                            onClick = onNavigateToJobs,
                            accentColor = PrimaryBlue
                        )
                        DashboardActionCard(
                            title = "Manage Applications",
                            subtitle = "Track your submitted applications",
                            icon = "📄",
                            onClick = onNavigateToApplications,
                            accentColor = SecondaryTeal
                        )
                        DashboardActionCard(
                            title = "CV & Resume Resources",
                            subtitle = "Optimize CV and LinkedIn profile",
                            icon = "⚡",
                            onClick = onNavigateToResources,
                            accentColor = AccentPurple
                        )
                        DashboardActionCard(
                            title = "My Interview Schedules",
                            subtitle = "View and respond to requests",
                            icon = "🤝",
                            onClick = onNavigateToInterviews,
                            accentColor = AccentOrange
                        )
                        DashboardActionCard(
                            title = "Update My Profile",
                            subtitle = "Keep your details up to date",
                            icon = "👤",
                            onClick = onNavigateToProfile,
                            accentColor = AccentPink
                        )
                        DashboardActionCard(
                            title = "Contact Support",
                            subtitle = "Get help from platform admin",
                            icon = "📬",
                            onClick = onNavigateToContact,
                            accentColor = TextSecondary
                        )
                    }
                }

                // Recommended Jobs Header
                item {
                    SectionHeader(
                        title = "Recent Job Postings",
                        action = "View All",
                        onAction = onNavigateToJobs
                    )
                }

                // Jobs List
                if (jobState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryBlue)
                        }
                    }
                } else if (jobState.jobs.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No jobs posted yet. Check back later!",
                                    color = TextSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                } else {
                    items(jobState.jobs.take(3)) { job ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            shape = RoundedCornerShape(16.dp),
                            onClick = { onNavigateToJobDetail(job.jobId) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            color = PrimaryBlue.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "🏢", fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = job.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "${job.companyName} • ${job.location}",
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                Text(
                                    text = job.salary,
                                    color = SecondaryTeal,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
