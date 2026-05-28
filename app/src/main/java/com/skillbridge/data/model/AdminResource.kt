package com.skillbridge.data.model

/**
 * Admin-managed career resource (e.g., CV template, cover-letter sample, LinkedIn guide).
 * Created and managed by admins; displayed read-only to job seekers.
 */
data class AdminResource(
    val resourceId: String = "",
    val title: String = "",
    val description: String = "",
    val type: String = "",          // CV_TEMPLATE, COVER_LETTER, LINKEDIN_GUIDE, INTERVIEW_TIP
    val url: String = "",           // Download / external link
    val thumbnailUrl: String = "",  // Preview thumbnail image URL
    val isPremium: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)
