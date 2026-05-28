package com.skillbridge.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AdminViewModel
import com.skillbridge.ui.viewmodel.AuthViewModel

@Composable
fun AdminDashboardScreen(
    onNavigateToManageUsers: () -> Unit,
    onNavigateToApproveCompanies: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToManageInterviews: () -> Unit,
    onNavigateToManageResources: () -> Unit,
    onLogout: () -> Unit,
    adminViewModel: AdminViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val adminState = adminViewModel.state.value
    val authState = authViewModel.state.value

    LaunchedEffect(Unit) {
        adminViewModel.loadStats()
    }

    LaunchedEffect(authState.isAuthenticated) {
        if (!authState.isAuthenticated) {
            onLogout()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Admin Console",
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
            if (adminState.isLoading) {
                CircularProgressIndicator(
                    color = PrimaryBlue,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // Header welcome
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "System Administrator",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Monitor and manage the platform activity",
                                color = TextSecondary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    // Stat Cards Grid (2x2)
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                DashboardStatCard(
                                    title = "Total Users",
                                    value = adminState.stats.totalUsers.toString(),
                                    icon = "👥",
                                    gradientColors = listOf(PrimaryBlue, AccentPurple),
                                    modifier = Modifier.weight(1f)
                                )
                                DashboardStatCard(
                                    title = "Jobs Posted",
                                    value = adminState.stats.totalJobs.toString(),
                                    icon = "💼",
                                    gradientColors = listOf(SecondaryTeal, SecondaryTealDark),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                DashboardStatCard(
                                    title = "Companies",
                                    value = adminState.stats.totalCompanies.toString(),
                                    icon = "🏢",
                                    gradientColors = listOf(AccentPurple, AccentPink),
                                    modifier = Modifier.weight(1f)
                                )
                                DashboardStatCard(
                                    title = "Applications",
                                    value = adminState.stats.totalApplications.toString(),
                                    icon = "📄",
                                    gradientColors = listOf(AccentOrange, AccentPink),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Admin controls Header
                    item {
                        SectionHeader(title = "Management Panels")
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
                                title = "User Account Directory",
                                subtitle = "Monitor all seeker and employer logins",
                                icon = "👥",
                                onClick = onNavigateToManageUsers,
                                accentColor = PrimaryBlue
                            )
                            DashboardActionCard(
                                title = "Verify Company Profiles",
                                subtitle = "Approve pending employer registrations",
                                icon = "🏢",
                                onClick = onNavigateToApproveCompanies,
                                accentColor = SecondaryTeal
                            )
                            DashboardActionCard(
                                title = "Inquiry Inboxes",
                                subtitle = "Read messages submitted via Contact Us",
                                icon = "📬",
                                onClick = onNavigateToContacts,
                                accentColor = AccentPurple
                            )
                            DashboardActionCard(
                                title = "System Audit Reports",
                                subtitle = "View statistics ratios and data reports",
                                icon = "📈",
                                onClick = onNavigateToReports,
                                accentColor = AccentOrange
                            )
                            DashboardActionCard(
                                title = "Interview Scheduler",
                                subtitle = "View and manage all scheduled interviews",
                                icon = "🗓️",
                                onClick = onNavigateToManageInterviews,
                                accentColor = AccentPink
                            )
                            DashboardActionCard(
                                title = "Career Resource Library",
                                subtitle = "Manage CV templates and career guides",
                                icon = "📂",
                                onClick = onNavigateToManageResources,
                                accentColor = SecondaryTeal
                            )
                        }
                    }
                }
            }
        }
    }
}
