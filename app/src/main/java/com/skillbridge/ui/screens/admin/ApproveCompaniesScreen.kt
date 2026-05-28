package com.skillbridge.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.model.Company
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AdminViewModel

@Composable
fun ApproveCompaniesScreen(
    onNavigateBack: () -> Unit,
    adminViewModel: AdminViewModel = viewModel()
) {
    val adminState = adminViewModel.state.value

    LaunchedEffect(Unit) {
        adminViewModel.loadPendingCompanies()
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Verify Companies",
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
                    onRetry = { adminViewModel.loadPendingCompanies() }
                )
            } else if (adminState.pendingCompanies.isEmpty()) {
                EmptyStateScreen(
                    icon = "🏢",
                    title = "All Caught Up",
                    subtitle = "No pending company registrations to review."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
                ) {
                    items(adminState.pendingCompanies) { company ->
                        PendingCompanyCard(
                            company = company,
                            onApproveClick = { adminViewModel.approveCompany(company.companyId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PendingCompanyCard(
    company: Company,
    onApproveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo placeholder
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(SecondaryTeal.copy(alpha = 0.2f), PrimaryBlue.copy(alpha = 0.2f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = company.name.take(1).uppercase(),
                        color = SecondaryTeal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = company.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "${company.industry} • ${company.location}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Details
            Text(
                text = "Company Description",
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = company.description,
                color = TextSecondary,
                fontSize = 13.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = DarkSurfaceVariant, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Size: ${company.employeeCount} Employees",
                        color = TextTertiary,
                        fontSize = 12.sp
                    )
                    if (company.website.isNotEmpty()) {
                        Text(
                            text = company.website,
                            color = PrimaryBlueLight,
                            fontSize = 12.sp
                        )
                    }
                }

                Button(
                    onClick = onApproveClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Verify",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextOnPrimary
                    )
                }
            }
        }
    }
}
