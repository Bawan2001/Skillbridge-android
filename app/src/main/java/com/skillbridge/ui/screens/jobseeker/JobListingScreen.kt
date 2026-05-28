package com.skillbridge.ui.screens.jobseeker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.ui.components.EmptyStateScreen
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.JobViewModel

@Composable
fun JobListingScreen(
    onNavigateToJobDetail: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: JobViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("All") }
    // Load jobs when screen appears
    LaunchedEffect(Unit) {
        viewModel.loadJobs()
    }
    val jobState = viewModel.state.value

    val jobTypes = listOf("All", "Full-time", "Part-time", "Remote", "Contract")

    // Filter jobs based on selected type
    val filteredJobs = remember(jobState.jobs, selectedType) {
        if (selectedType == "All") {
            jobState.jobs
        } else {
            jobState.jobs.filter { it.type.equals(selectedType, ignoreCase = true) }
        }
    }

    LaunchedEffect(searchQuery) {
        viewModel.searchJobs(searchQuery)
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Search Jobs",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(DarkBackground)
        ) {
            // Search Input
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                SkillBridgeTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search by job title or company...",
                    leadingIcon = Icons.Default.Search,
                    singleLine = true
                )
            }

            // Category/Type Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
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
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = DarkSurfaceVariant,
                            selectedBorderColor = PrimaryBlue
                        )
                    )
                }
            }

            // Results List
            if (jobState.isLoading) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryBlue)
                }
            } else if (filteredJobs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    EmptyStateScreen(
                        icon = "🔍",
                        title = "No jobs found",
                        subtitle = "Try altering your search text or type filters"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredJobs) { job ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            shape = RoundedCornerShape(20.dp),
                            onClick = { onNavigateToJobDetail(job.jobId) }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(
                                                color = PrimaryBlue.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(10.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "🏢", fontSize = 18.sp)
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
                                            text = job.companyName,
                                            color = TextSecondary,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Location & Type Tags
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(job.location, fontSize = 11.sp) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                containerColor = DarkSurfaceVariant,
                                                labelColor = TextSecondary
                                            ),
                                            border = null
                                        )
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(job.type, fontSize = 11.sp) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                containerColor = PrimaryBlue.copy(alpha = 0.1f),
                                                labelColor = PrimaryBlue
                                            ),
                                            border = null
                                        )
                                    }

                                    // Salary
                                    Text(
                                        text = job.salary,
                                        color = SecondaryTeal,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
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
