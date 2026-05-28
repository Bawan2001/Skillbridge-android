package com.skillbridge.data.model

import com.google.firebase.firestore.PropertyName

data class Company(
    val companyId: String = "",
    val name: String = "",
    val email: String = "",
    val description: String = "",
    val industry: String = "",
    val location: String = "",
    val website: String = "",
    val logoUrl: String = "",
    val ownerId: String = "",
    @get:PropertyName("isApproved")
    @field:PropertyName("isApproved")
    val isApproved: Boolean = false,
    val employeeCount: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
