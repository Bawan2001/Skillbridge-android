package com.skillbridge.data.model

data class User(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "", // "job_seeker", "company", "admin"
    val phone: String = "",
    val profileImageUrl: String = "",
    val bio: String = "",
    val skills: List<String> = emptyList(),
    val location: String = "",
    val membershipPlan: String = "Free",
    val createdAt: Long = System.currentTimeMillis()
)
