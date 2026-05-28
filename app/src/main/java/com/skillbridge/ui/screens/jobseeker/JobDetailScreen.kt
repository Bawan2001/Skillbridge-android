package com.skillbridge.ui.screens.jobseeker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.JobDetailViewModel

@Composable
fun JobDetailScreen(
    jobId: String,
    onNavigateToApply: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: JobDetailViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, jobId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadJob(jobId, currentUserId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Job Details",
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
            } else if (state.error != null) {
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
                        text = state.error,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    GradientButton(
                        text = "Go Back",
                        onClick = onNavigateBack,
                        modifier = Modifier.width(180.dp)
                    )
                }
            } else {
                state.job?.let { job ->
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Scrollable content
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Company logo representation
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(
                                        color = PrimaryBlue.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(20.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🏢", fontSize = 40.sp)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = job.title,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Text(
                                text = job.companyName,
                                fontSize = 16.sp,
                                color = PrimaryBlue,
                                modifier = Modifier.padding(top = 4.dp),
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Badges (Location, Type, Salary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(job.location) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = DarkSurfaceVariant,
                                            labelColor = TextSecondary
                                        ),
                                        border = null
                                    )
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(job.type) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = PrimaryBlue.copy(alpha = 0.1f),
                                            labelColor = PrimaryBlue
                                        ),
                                        border = null
                                    )
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(job.salary) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = SecondaryTeal.copy(alpha = 0.1f),
                                            labelColor = SecondaryTeal
                                        ),
                                        border = null
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            // Description card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = DarkCard),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Job Description",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = job.description,
                                        color = TextSecondary,
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Requirements card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = DarkCard),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Requirements",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = job.requirements,
                                        color = TextSecondary,
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }

                        // Bottom apply section
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = DarkCard,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val buttonText = if (state.hasApplied) "Applied" else "Apply For This Job"
                                GradientButton(
                                    text = buttonText,
                                    enabled = !state.hasApplied,
                                    onClick = onNavigateToApply,
                                    gradientColors = if (state.hasApplied) listOf(DarkSurfaceVariant, DarkSurfaceVariant) else listOf(PrimaryBlue, AccentPurple)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
