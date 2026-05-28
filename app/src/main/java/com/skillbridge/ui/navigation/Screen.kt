package com.skillbridge.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object RoleSelection : Screen("role_selection")

    // Job Seeker
    object JobSeekerDashboard : Screen("job_seeker_dashboard")
    object JobListing : Screen("job_listing")
    object JobDetail : Screen("job_detail/{jobId}") {
        fun createRoute(jobId: String) = "job_detail/$jobId"
    }
    object ApplyJob : Screen("apply_job/{jobId}") {
        fun createRoute(jobId: String) = "apply_job/$jobId"
    }
    object MyApplications : Screen("my_applications")
    object Resources : Screen("resources")
    object CVUpload : Screen("cv_upload")
    object SeekerInterviews : Screen("seeker_interviews")

    // Company
    object CompanyDashboard : Screen("company_dashboard")
    object PostJob : Screen("post_job")
    object EditJob : Screen("edit_job/{jobId}") {
        fun createRoute(jobId: String) = "edit_job/$jobId"
    }
    object CompanyJobs : Screen("company_jobs")
    object ViewApplicants : Screen("view_applicants/{jobId}") {
        fun createRoute(jobId: String) = "view_applicants/$jobId"
    }
    object ScheduleInterview : Screen("schedule_interview/{userId}/{jobId}/{applicationId}") {
        fun createRoute(userId: String, jobId: String, applicationId: String) = "schedule_interview/$userId/$jobId/$applicationId"
    }
    object CompanyInterviews : Screen("company_interviews")
    object CompanyProfile : Screen("company_profile")

    // Admin
    object AdminDashboard : Screen("admin_dashboard")
    object ManageUsers : Screen("manage_users")
    object ApproveCompanies : Screen("approve_companies")
    object AdminContacts : Screen("admin_contacts")
    object SystemReports : Screen("system_reports")
    object ManageInterviews : Screen("manage_interviews")
    object ManagePlatformResources : Screen("manage_platform_resources")

    // Common
    object Profile : Screen("profile")
    object ContactUs : Screen("contact_us")
    object Membership : Screen("membership")
}
