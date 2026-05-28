package com.skillbridge.data.model

import com.google.firebase.firestore.PropertyName

data class Job(
    val jobId: String = "",
    val title: String = "",
    val description: String = "",
    val requirements: String = "",
    val salary: String = "",
    val location: String = "",
    val type: String = "", // Full-time, Part-time, Remote, Contract
    val companyId: String = "",
    val companyName: String = "",
    val companyLogoUrl: String = "",
    @get:PropertyName("isActive")
    @field:PropertyName("isActive")
    val isActive: Boolean = true,
    val applicantCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
