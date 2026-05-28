package com.skillbridge.ui.screens.jobseeker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.AdminResource
import com.skillbridge.data.model.Resource
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AdminResourceViewModel
import com.skillbridge.ui.viewmodel.ProfileViewModel
import com.skillbridge.ui.viewmodel.ResourceViewModel

@Composable
fun ResourcesScreen(
    onNavigateToCVUpload: () -> Unit,
    onNavigateToMembership: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ResourceViewModel = viewModel(),
    adminResourceViewModel: AdminResourceViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value
    val adminResourcesState = adminResourceViewModel.state.value
    val profileState = profileViewModel.state.value

    var coverLetter by remember { mutableStateOf("") }
    var linkedinUrl by remember { mutableStateOf("") }
    var linkedinScore by remember { mutableStateOf(0) }
    var mockInterviews by remember { mutableStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && currentUserId.isNotEmpty()) {
                viewModel.loadResource(currentUserId)
                adminResourceViewModel.loadResources()
                profileViewModel.loadProfile(currentUserId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(state.resource) {
        state.resource?.let { resource ->
            coverLetter = resource.coverLetter
            linkedinUrl = resource.linkedinUrl
            linkedinScore = resource.linkedinScore
            mockInterviews = resource.mockInterviewCount
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteCvDialog by remember { mutableStateOf(false) }
    if (state.isSaveSuccess) {
        LaunchedEffect(Unit) {
            snackbarHostState.showSnackbar("Career resources updated successfully!")
            viewModel.resetSaveSuccess()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Career Hub",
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Platform Resources Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp)
                ) {
                    Text(
                        text = "Professional Library",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Text(
                        text = "Expert templates and guides for your career",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (adminResourcesState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = PrimaryBlue
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(adminResourcesState.resources) { resource ->
                                PlatformResourceCard(
                                    resource = resource,
                                    userMembership = profileState.user?.membershipPlan ?: "Free",
                                    onClick = {
                                        if (resource.isPremium && (profileState.user?.membershipPlan ?: "Free") == "Free") {
                                            onNavigateToMembership()
                                        } else {
                                            // Handle opening the resource URL
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = DarkSurfaceVariant, thickness = 1.dp, modifier = Modifier.padding(horizontal = 24.dp))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "Personal Career Assets",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    // Card 1: CV Management
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "📄 CV / Resume Management",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            val cvName = state.resource?.cvFileName
                            if (!cvName.isNullOrEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cvName,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "PDF Document",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Button(
                                        onClick = { showDeleteCvDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusError.copy(alpha = 0.15f), contentColor = StatusError),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Delete", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            } else {
                                Text(
                                    text = "No CV uploaded yet. Having a CV uploaded helps you apply for jobs with a single click.",
                                    color = TextSecondary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                GradientButton(
                                    text = "Upload CV (PDF)",
                                    onClick = onNavigateToCVUpload
                                )
                            }
                        }
                    }

                    // Card 2: LinkedIn Profile Optimizer
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "🔗 LinkedIn Profile Optimizer",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            SkillBridgeTextField(
                                value = linkedinUrl,
                                onValueChange = { linkedinUrl = it },
                                label = "LinkedIn Profile URL"
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Profile Strength Score",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Based on profile details optimization",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(
                                            brush = Brush.linearGradient(
                                                colors = listOf(PrimaryBlue, AccentPurple, AccentPink)
                                            ),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$linkedinScore%",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            GradientButton(
                                text = "Analyze Profile",
                                onClick = {
                                    if (linkedinUrl.contains("linkedin.com/in/")) {
                                        linkedinScore = (70..98).random()
                                    } else {
                                        linkedinScore = 30
                                    }
                                }
                            )
                        }
                    }

                    // Card 3: Mock Interview Prep
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "🎙️ Mock Interview Preparation",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Common HR Prompts:",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "1. \"Tell me about yourself.\"\n2. \"What are your strengths and weaknesses?\"\n3. \"Describe a complex problem you resolved.\"",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Interviews Done: $mockInterviews",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Button(
                                    onClick = { mockInterviews++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Mark Complete", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Save All Changes Button
                    GradientButton(
                        text = "Save All Changes",
                        isLoading = state.isLoading,
                        onClick = {
                            val currentResource = state.resource ?: Resource(userId = currentUserId)
                            val updatedResource = currentResource.copy(
                                coverLetter = coverLetter,
                                linkedinUrl = linkedinUrl,
                                linkedinScore = linkedinScore,
                                mockInterviewCount = mockInterviews
                            )
                            viewModel.updateResource(updatedResource)
                        }
                    )
                }
            }

            if (showDeleteCvDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteCvDialog = false },
                    title = { Text("Delete CV", color = Color.White) },
                    text = { Text("Are you sure you want to delete your uploaded CV? You will need to upload a new one to apply for jobs.", color = TextSecondary) },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteCv(currentUserId)
                            showDeleteCvDialog = false
                        }) {
                            Text("Delete", color = StatusError)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteCvDialog = false }) {
                            Text("Cancel", color = PrimaryBlue)
                        }
                    },
                    containerColor = DarkCard
                )
            }
        }
    }
}

@Composable
fun PlatformResourceCard(
    resource: AdminResource,
    userMembership: String,
    onClick: () -> Unit
) {
    val isLocked = resource.isPremium && userMembership == "Free"

    Card(
        modifier = Modifier
            .width(160.dp)
            .height(200.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = if (isLocked) Color.Gray.copy(alpha = 0.2f) else PrimaryBlue.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (resource.type) {
                                "CV_TEMPLATE" -> "📄"
                                "COVER_LETTER" -> "✍️"
                                "LINKEDIN_GUIDE" -> "🔗"
                                else -> "💡"
                            },
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = resource.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 2
                    )

                    Text(
                        text = resource.type.replace("_", " "),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                if (resource.isPremium) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AccentPurple.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = AccentPurple,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PREMIUM",
                            color = AccentPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            if (isLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}
