package com.skillbridge.data.model

data class Application(
    val applicationId: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val companyId: String = "",
    val companyName: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val status: String = "Pending", // Pending, Accepted, Rejected
    val cvUrl: String = "",
    val coverLetter: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
