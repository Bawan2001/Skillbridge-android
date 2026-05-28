package com.skillbridge.ui.screens.common

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.User
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var skillsText by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.uploadProfileImage(currentUserId, it)
        }
    }

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            viewModel.loadProfile(currentUserId)
        }
    }

    // Populate fields when user loads
    LaunchedEffect(state.user) {
        state.user?.let { user ->
            name = user.name
            phone = user.phone
            bio = user.bio
            skillsText = user.skills.joinToString(", ")
            location = user.location
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    if (state.isUpdateSuccess) {
        LaunchedEffect(Unit) {
            snackbarHostState.showSnackbar("Profile updated successfully!")
            viewModel.resetUpdateSuccess()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Edit Profile",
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
            if (state.isLoading && state.user == null) {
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
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Image Selector
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        val imageUrl = state.profileImageUrl ?: state.user?.profileImageUrl
                        if (!imageUrl.isNullOrEmpty()) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Profile Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = if (name.isNotEmpty()) name.take(1).uppercase() else "U",
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Overlay Camera Icon
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change Photo",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Fields
                    SkillBridgeTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Full Name"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SkillBridgeTextField(
                        value = state.user?.email ?: "",
                        onValueChange = {},
                        label = "Email Address",
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SkillBridgeTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Phone Number",
                        keyboardType = KeyboardType.Phone
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SkillBridgeTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = "Location (City, Country)"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SkillBridgeTextField(
                        value = skillsText,
                        onValueChange = { skillsText = it },
                        label = "Skills (comma separated)",
                        imeAction = ImeAction.Next
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SkillBridgeTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = "About Me (Bio)",
                        singleLine = false,
                        maxLines = 4,
                        minLines = 3,
                        imeAction = ImeAction.Done
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Error display
                    if (state.error != null) {
                        Text(
                            text = state.error,
                            color = StatusError,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    // Save Button
                    GradientButton(
                        text = "Save Profile",
                        isLoading = state.isLoading,
                        onClick = {
                            val currentUser = state.user
                            if (currentUser != null) {
                                val updatedUser = currentUser.copy(
                                    name = name,
                                    phone = phone,
                                    location = location,
                                    bio = bio,
                                    skills = skillsText.split(",")
                                        .map { it.trim() }
                                        .filter { it.isNotEmpty() },
                                    profileImageUrl = state.profileImageUrl ?: currentUser.profileImageUrl
                                )
                                viewModel.updateProfile(updatedUser)
                            }
                        }
                    )
                }
            }
        }
    }
}
