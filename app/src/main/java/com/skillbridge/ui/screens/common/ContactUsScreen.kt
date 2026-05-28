package com.skillbridge.ui.screens.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Contact
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTextField
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.ContactViewModel

@Composable
fun ContactUsScreen(
    onNavigateBack: () -> Unit,
    viewModel: ContactViewModel = viewModel()
) {
    val state = viewModel.state.value

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var subjectError by remember { mutableStateOf<String?>(null) }
    var messageError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Prepopulate name and email if authenticated
    LaunchedEffect(Unit) {
        val currentUserName = FirebaseModule.currentUserName
        val currentUserEmail = FirebaseModule.currentUserEmail
        if (currentUserName.isNotEmpty() && currentUserName != "Candidate") {
            name = currentUserName
        }
        if (currentUserEmail.isNotEmpty()) {
            email = currentUserEmail
        }
    }

    if (state.isSubmitSuccess) {
        LaunchedEffect(Unit) {
            snackbarHostState.showSnackbar("Your message has been sent successfully!")
            subject = ""
            message = ""
            viewModel.resetSubmitSuccess()
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Contact Support",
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
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "How can we help?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Start)
                )

                Text(
                    text = "Submit an inquiry or report a technical issue, and our team will get back to you as soon as possible.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 24.dp)
                        .align(Alignment.Start),
                    lineHeight = 20.sp
                )

                // Name
                SkillBridgeTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = "Your Name",
                    isError = nameError != null,
                    errorMessage = nameError
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Email
                SkillBridgeTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                    },
                    label = "Email Address",
                    isError = emailError != null,
                    errorMessage = emailError
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Subject
                SkillBridgeTextField(
                    value = subject,
                    onValueChange = {
                        subject = it
                        subjectError = null
                    },
                    label = "Subject",
                    isError = subjectError != null,
                    errorMessage = subjectError
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Message
                SkillBridgeTextField(
                    value = message,
                    onValueChange = {
                        message = it
                        messageError = null
                    },
                    label = "Message",
                    singleLine = false,
                    maxLines = 8,
                    minLines = 4,
                    isError = messageError != null,
                    errorMessage = messageError
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (state.error != null) {
                    Text(
                        text = state.error,
                        color = StatusError,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                // Submit Button
                GradientButton(
                    text = "Submit Message",
                    isLoading = state.isLoading,
                    onClick = {
                        var hasError = false
                        if (name.isBlank()) {
                            nameError = "Name is required"
                            hasError = true
                        }
                        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            emailError = "Valid email is required"
                            hasError = true
                        }
                        if (subject.isBlank()) {
                            subjectError = "Subject is required"
                            hasError = true
                        }
                        if (message.isBlank()) {
                            messageError = "Message is required"
                            hasError = true
                        }

                        if (!hasError) {
                            val contact = Contact(
                                name = name,
                                email = email,
                                subject = subject,
                                message = message
                            )
                            viewModel.submitContact(contact)
                        }
                    }
                )
            }
        }
    }
}
