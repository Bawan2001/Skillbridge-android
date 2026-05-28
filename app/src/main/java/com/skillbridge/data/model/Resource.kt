package com.skillbridge.data.model

data class Resource(
    val resourceId: String = "",
    val userId: String = "",
    val cvUrl: String = "",
    val cvFileName: String = "",
    val coverLetter: String = "",
    val linkedinUrl: String = "",
    val linkedinScore: Int = 0,
    val mockInterviewCount: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)
