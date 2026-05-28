package com.skillbridge.ui.screens.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AdminViewModel

@Composable
fun SystemReportsScreen(
    onNavigateBack: () -> Unit,
    adminViewModel: AdminViewModel = viewModel()
) {
    val adminState = adminViewModel.state.value

    LaunchedEffect(Unit) {
        adminViewModel.loadStats()
        adminViewModel.loadUsers() // Load users to get role distribution
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "System Analytics",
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
            if (adminState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryBlue)
                }
            } else if (adminState.error != null) {
                ErrorScreen(
                    message = adminState.error,
                    onRetry = {
                        adminViewModel.loadStats()
                        adminViewModel.loadUsers()
                    }
                )
            } else {
                val totalUsers = adminState.users.size
                val seekerCount = remember(adminState.users) { adminState.users.count { it.role == "job_seeker" } }
                val employerCount = remember(adminState.users) { adminState.users.count { it.role == "company" } }
                val adminCount = remember(adminState.users) { adminState.users.count { it.role == "admin" } }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                ) {
                    // Title section
                    item {
                        Column {
                            Text(
                                text = "Platform Activity Report",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Real-time system database distribution logs",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // Numeric stats overview
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Overview Stats",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    ReportStatItem(label = "Total Logins", value = totalUsers.toString(), color = PrimaryBlue)
                                    ReportStatItem(label = "Jobs Listed", value = adminState.stats.totalJobs.toString(), color = SecondaryTeal)
                                    ReportStatItem(label = "Applications", value = adminState.stats.totalApplications.toString(), color = AccentPurple)
                                    ReportStatItem(label = "Verified Orgs", value = adminState.stats.totalCompanies.toString(), color = AccentOrange)
                                }
                            }
                        }
                    }

                    // User Roles Distribution Graph
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "User Roles Distribution",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Seekers vs. Employers vs. Administrators",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(20.dp))

                                // Render the stacked progress bar using Canvas
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(24.dp)
                                ) {
                                    val width = size.width
                                    val height = size.height
                                    val cornerRadius = 12.dp.toPx()

                                    val seekerPct = if (totalUsers > 0) seekerCount.toFloat() / totalUsers else 0f
                                    val employerPct = if (totalUsers > 0) employerCount.toFloat() / totalUsers else 0f
                                    val adminPct = if (totalUsers > 0) adminCount.toFloat() / totalUsers else 0f

                                    val seekerWidth = width * seekerPct
                                    val employerWidth = width * employerPct
                                    val adminWidth = width * adminPct

                                    // Draw seekers (Left segment)
                                    drawRoundRect(
                                        color = PrimaryBlue,
                                        size = Size(width, height),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
                                    )

                                    // Overlay employers (Middle/right segment)
                                    if (employerWidth + adminWidth > 0) {
                                        drawRoundRect(
                                            color = SecondaryTeal,
                                            topLeft = Offset(seekerWidth, 0f),
                                            size = Size(employerWidth + adminWidth, height),
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
                                        )
                                    }

                                    // Overlay admins (Right segment)
                                    if (adminWidth > 0) {
                                        drawRoundRect(
                                            color = AccentPurple,
                                            topLeft = Offset(seekerWidth + employerWidth, 0f),
                                            size = Size(adminWidth, height),
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Legend
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LegendItem(
                                        label = "Job Seekers",
                                        count = seekerCount,
                                        percentage = if (totalUsers > 0) (seekerCount * 100) / totalUsers else 0,
                                        color = PrimaryBlue
                                    )
                                    LegendItem(
                                        label = "Employers/Companies",
                                        count = employerCount,
                                        percentage = if (totalUsers > 0) (employerCount * 100) / totalUsers else 0,
                                        color = SecondaryTeal
                                    )
                                    LegendItem(
                                        label = "Administrators",
                                        count = adminCount,
                                        percentage = if (totalUsers > 0) (adminCount * 100) / totalUsers else 0,
                                        color = AccentPurple
                                    )
                                }
                            }
                        }
                    }

                    // System health card
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⚡",
                                    fontSize = 28.sp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = "Firebase Server Services",
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "All database read/writes operational",
                                        color = StatusSuccess,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportStatItem(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = TextTertiary,
            fontSize = 11.sp
        )
    }
}

@Composable
fun LegendItem(
    label: String,
    count: Int,
    percentage: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        Text(
            text = "$count ($percentage%)",
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
