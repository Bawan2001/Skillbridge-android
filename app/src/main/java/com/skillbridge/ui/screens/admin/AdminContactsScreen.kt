package com.skillbridge.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillbridge.data.model.Contact
import com.skillbridge.ui.components.*
import com.skillbridge.ui.theme.*
import com.skillbridge.ui.viewmodel.AdminViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminContactsScreen(
    onNavigateBack: () -> Unit,
    adminViewModel: AdminViewModel = viewModel()
) {
    val adminState = adminViewModel.state.value
    var showUnreadOnly by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        adminViewModel.loadContacts()
    }

    val filteredContacts = remember(adminState.contacts, showUnreadOnly) {
        if (showUnreadOnly) {
            adminState.contacts.filter { !it.isRead }
        } else {
            adminState.contacts
        }
    }

    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "Contact Inquiries",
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
                // Filter Switch Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Show Unread Only",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = showUnreadOnly,
                        onCheckedChange = { showUnreadOnly = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PrimaryBlue,
                            checkedTrackColor = PrimaryBlue.copy(alpha = 0.4f),
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = DarkSurfaceVariant
                        )
                    )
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
                        onRetry = { adminViewModel.loadContacts() }
                    )
                } else if (filteredContacts.isEmpty()) {
                    EmptyStateScreen(
                        icon = "📬",
                        title = "No Inquiries",
                        subtitle = if (showUnreadOnly) "No unread messages found." else "No messages submitted yet."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filteredContacts) { contact ->
                            ContactInquiryCard(
                                contact = contact,
                                onMarkReadClick = { adminViewModel.markContactRead(contact.contactId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactInquiryCard(
    contact: Contact,
    onMarkReadClick: () -> Unit
) {
    val dateString = remember(contact.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
        sdf.format(Date(contact.timestamp))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (contact.isRead) DarkCard.copy(alpha = 0.6f) else DarkCard
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contact.name,
                        color = if (contact.isRead) TextSecondary else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = contact.email,
                        color = TextTertiary,
                        fontSize = 12.sp
                    )
                }
                
                if (!contact.isRead) {
                    StatusBadge(status = "New")
                } else {
                    StatusBadge(status = "Read")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = DarkSurfaceVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Subject: ${contact.subject}",
                color = if (contact.isRead) TextSecondary else TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = contact.message,
                color = if (contact.isRead) TextTertiary else TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateString,
                    color = TextTertiary,
                    fontSize = 11.sp
                )

                if (!contact.isRead) {
                    IconButton(
                        onClick = onMarkReadClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MarkEmailRead,
                            contentDescription = "Mark as Read",
                            tint = PrimaryBlueLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
