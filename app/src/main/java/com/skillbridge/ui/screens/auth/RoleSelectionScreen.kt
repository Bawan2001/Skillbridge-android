package com.skillbridge.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.ui.theme.DarkBackground
import com.skillbridge.ui.theme.PrimaryBlue
import com.skillbridge.ui.theme.TextSecondary
import com.skillbridge.ui.viewmodel.AuthViewModel

@Composable
fun RoleSelectionScreen(
    onRoleSelected: (String) -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val state = authViewModel.state.value

    LaunchedEffect(state.user) {
        if (state.user != null) {
            onRoleSelected(state.user.role)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = PrimaryBlue,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Configuring your workspace...",
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
