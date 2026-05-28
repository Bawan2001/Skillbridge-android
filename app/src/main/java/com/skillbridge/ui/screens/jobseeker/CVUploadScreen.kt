package com.skillbridge.ui.screens.jobseeker

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.ResourceViewModel

@Composable
fun CVUploadScreen(
    onUploadSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ResourceViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentUserId = FirebaseModule.currentUserId
    val state = viewModel.state.value

    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf("") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            // Resolve file name
            val returnCursor = context.contentResolver.query(it, null, null, null, null)
            if (returnCursor != null) {
                val nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                returnCursor.moveToFirst()
                selectedFileName = returnCursor.getString(nameIndex)
                returnCursor.close()
            } else {
                selectedFileName = "cv_document.pdf"
            }
        }
    }

    LaunchedEffect(state.isUploadSuccess) {
        if (state.isUploadSuccess) {
            viewModel.resetUploadSuccess()
            onUploadSuccess()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Upload CV",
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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Dashed Card Border Mock
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clickable { filePickerLauncher.launch("application/pdf") },
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (selectedFileUri != null) "📄" else "📤",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (selectedFileUri != null) selectedFileName else "Select CV Document (PDF)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (selectedFileUri != null) "Click to change document" else "Support format: PDF files only",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                if (state.error != null) {
                    Text(
                        text = state.error,
                        color = StatusError,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )
                }

                GradientButton(
                    text = "Upload to Profile",
                    isLoading = state.isLoading,
                    enabled = selectedFileUri != null,
                    onClick = {
                        val uri = selectedFileUri
                        if (uri != null && currentUserId.isNotEmpty()) {
                            viewModel.uploadCV(currentUserId, uri, selectedFileName)
                        }
                    }
                )
            }
        }
    }
}
