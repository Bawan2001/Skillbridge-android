package com.skillbridge.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.model.User
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageUsersScreen(
    onNavigateBack: () -> Unit,
    adminViewModel: AdminViewModel = viewModel()
) {
    val adminState = adminViewModel.state.value
    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf("All") }
    var userToDelete by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(Unit) {
        adminViewModel.loadUsers()
    }

    // Filter users based on query and role
    val filteredUsers = remember(adminState.users, searchQuery, selectedRoleFilter) {
        adminState.users.filter { user ->
            val matchesQuery = user.name.contains(searchQuery, ignoreCase = true) ||
                    user.email.contains(searchQuery, ignoreCase = true)
            val matchesRole = when (selectedRoleFilter) {
                "Job Seeker" -> user.role == "job_seeker"
                "Company" -> user.role == "company"
                "Admin" -> user.role == "admin"
                else -> true
            }
            matchesQuery && matchesRole
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "User Directory",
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                // Search Bar
                SkillBridgeTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search by name or email",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                // Role Filter Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf("All", "Job Seeker", "Company", "Admin")
                    filters.forEach { role ->
                        val isSelected = selectedRoleFilter == role
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedRoleFilter = role },
                            label = { Text(role) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DarkCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = PrimaryBlue.copy(alpha = 0.2f),
                                selectedLabelColor = PrimaryBlue
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = DarkSurfaceVariant,
                                selectedBorderColor = PrimaryBlue
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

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
                        onRetry = { adminViewModel.loadUsers() }
                    )
                } else if (filteredUsers.isEmpty()) {
                    EmptyStateScreen(
                        icon = "👥",
                        title = "No Users Found",
                        subtitle = "No accounts match your criteria."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filteredUsers) { user ->
                            UserItemCard(
                                user = user,
                                onDeleteClick = { userToDelete = user }
                            )
                        }
                    }
                }
            }

            // Delete Confirmation Dialog
            userToDelete?.let { user ->
                AlertDialog(
                    onDismissRequest = { userToDelete = null },
                    title = {
                        Text(
                            text = "Delete User?",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = "Are you sure you want to delete ${user.name}? This will remove their Firestore document. Firebase Auth account deletion requires admin SDK tools.",
                            color = TextSecondary
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                adminViewModel.deleteUser(user.userId)
                                userToDelete = null
                            }
                        ) {
                            Text("Delete", color = StatusError)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { userToDelete = null }) {
                            Text("Cancel", color = TextSecondary)
                        }
                    },
                    containerColor = DarkSurface,
                    textContentColor = TextSecondary,
                    titleContentColor = Color.White
                )
            }
        }
    }
}

@Composable
fun UserItemCard(
    user: User,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // User Avatar Placeholder
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(PrimaryBlue.copy(alpha = 0.2f), AccentPurple.copy(alpha = 0.2f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.name.take(1).uppercase(),
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = user.email,
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                val roleDisplay = when (user.role) {
                    "job_seeker" -> "Job Seeker"
                    "company" -> "Company/Employer"
                    "admin" -> "Administrator"
                    else -> user.role
                }
                StatusBadge(status = roleDisplay)
            }

            // Delete Button (Admins cannot delete other admins)
            if (user.role != "admin") {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete User",
                        tint = StatusError.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
