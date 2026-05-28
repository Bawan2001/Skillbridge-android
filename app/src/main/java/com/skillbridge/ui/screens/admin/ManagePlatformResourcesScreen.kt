package com.skillbridge.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.model.AdminResource
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AdminResourceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagePlatformResourcesScreen(
    onNavigateBack: () -> Unit,
    viewModel: AdminResourceViewModel = viewModel()
) {
    val state = viewModel.state.value
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var selectedResource by remember { mutableStateOf<AdminResource?>(null) }
    var resourceToDelete by remember { mutableStateOf<AdminResource?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadResources()
    }

    val filteredResources = remember(state.resources, searchQuery) {
        state.resources.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.type.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Platform Resources",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedResource = null
                    showDialog = true
                },
                containerColor = PrimaryBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Resource")
            }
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
                SkillBridgeTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search by title or category",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                if (state.isLoading && state.resources.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryBlue)
                    }
                } else if (state.error != null) {
                    ErrorScreen(message = state.error, onRetry = { viewModel.loadResources() })
                } else if (filteredResources.isEmpty()) {
                    EmptyStateScreen(
                        icon = "📂",
                        title = "No Resources Found",
                        subtitle = "Add platform resources for job seekers."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(filteredResources) { resource ->
                            ResourceAdminCard(
                                resource = resource,
                                onEdit = {
                                    selectedResource = it
                                    showDialog = true
                                },
                                onDelete = { resourceToDelete = it }
                            )
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AdminResourceDialog(
                resource = selectedResource,
                onDismiss = { showDialog = false },
                onConfirm = { resource ->
                    if (selectedResource == null) {
                        viewModel.createResource(resource)
                    } else {
                        viewModel.updateResource(resource)
                    }
                    showDialog = false
                }
            )
        }

        resourceToDelete?.let { resource ->
            AlertDialog(
                onDismissRequest = { resourceToDelete = null },
                title = { Text("Delete Resource?", color = Color.White) },
                text = { Text("Are you sure you want to delete '${resource.title}'?", color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteResource(resource.resourceId)
                        resourceToDelete = null
                    }) {
                        Text("Delete", color = StatusError)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { resourceToDelete = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = DarkSurface
            )
        }
    }
}

@Composable
fun ResourceAdminCard(
    resource: AdminResource,
    onEdit: (AdminResource) -> Unit,
    onDelete: (AdminResource) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = resource.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = resource.type, color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                if (resource.isPremium) {
                    StatusBadge(status = "Premium 💎")
                } else {
                    StatusBadge(status = "Free")
                }
            }
            Row {
                IconButton(onClick = { onEdit(resource) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = SecondaryTeal)
                }
                IconButton(onClick = { onDelete(resource) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusError)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminResourceDialog(
    resource: AdminResource?,
    onDismiss: () -> Unit,
    onConfirm: (AdminResource) -> Unit
) {
    var title by remember { mutableStateOf(resource?.title ?: "") }
    var description by remember { mutableStateOf(resource?.description ?: "") }
    var type by remember { mutableStateOf(resource?.type ?: "CV_TEMPLATE") }
    var url by remember { mutableStateOf(resource?.url ?: "") }
    var isPremium by remember { mutableStateOf(resource?.isPremium ?: false) }

    val resourceTypes = listOf("CV_TEMPLATE", "COVER_LETTER", "LINKEDIN_GUIDE", "INTERVIEW_TIP")

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.9f).wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (resource == null) "Add Resource" else "Edit Resource",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.align(Alignment.Start)
                )

                SkillBridgeTextField(value = title, onValueChange = { title = it }, label = "Title")
                SkillBridgeTextField(value = description, onValueChange = { description = it }, label = "Description", singleLine = false, maxLines = 3)
                SkillBridgeTextField(value = url, onValueChange = { url = it }, label = "Content URL / Download Link")

                Text("Resource Type", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Simplified type selection
                    resourceTypes.take(2).forEach { rType ->
                        FilterChip(
                            selected = type == rType,
                            onClick = { type = rType },
                            label = { Text(rType.replace("_", " "), fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    resourceTypes.drop(2).forEach { rType ->
                        FilterChip(
                            selected = type == rType,
                            onClick = { type = rType },
                            label = { Text(rType.replace("_", " "), fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Premium Resource 💎", color = Color.White, fontSize = 14.sp)
                    Switch(checked = isPremium, onCheckedChange = { isPremium = it })
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && url.isNotBlank()) {
                                onConfirm(
                                    AdminResource(
                                        resourceId = resource?.resourceId ?: "",
                                        title = title,
                                        description = description,
                                        type = type,
                                        url = url,
                                        isPremium = isPremium
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
