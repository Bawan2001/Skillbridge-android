package com.skillbridge.data.model

import com.google.firebase.firestore.PropertyName

data class Contact(
    val contactId: String = "",
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    @get:PropertyName("isRead")
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
