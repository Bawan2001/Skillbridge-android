package com.skillbridge.data.model

data class Interview(
    val interviewId: String = "",
    val userId: String = "",
    val userName: String = "",
    val companyId: String = "",
    val companyName: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val date: String = "",
    val time: String = "",
    val type: String = "", // In-person, Video, Phone
    val notes: String = "",
    val status: String = "Scheduled", // Scheduled, Accepted, Rejected, Completed
    val timestamp: Long = System.currentTimeMillis()
)
