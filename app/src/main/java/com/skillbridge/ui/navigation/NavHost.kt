package com.skillbridge.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.skillbridge.ui.screens.admin.*
import com.skillbridge.ui.screens.auth.*
import com.skillbridge.ui.screens.common.*
import com.skillbridge.ui.screens.company.*
import com.skillbridge.ui.screens.jobseeker.*
import com.skillbridge.ui.screens.splash.SplashScreen
import com.skillbridge.ui.screens.onboarding.OnboardingScreen

@Composable
fun SkillBridgeNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        // Splash & Onboarding
        composable(
            Screen.Splash.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToDashboard = { role ->
                    val destination = when (role) {
                        "job_seeker" -> Screen.JobSeekerDashboard.route
                        "company" -> Screen.CompanyDashboard.route
                        "admin" -> Screen.AdminDashboard.route
                        else -> Screen.Login.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            Screen.Onboarding.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            OnboardingScreen(
                onGetStarted = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Auth screens
        composable(
            Screen.Login.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) },
            popEnterTransition = { fadeIn(animationSpec = tween(300)) },
            popExitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            LoginScreen(
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                },
                onLoginSuccess = { role ->
                    val destination = when (role) {
                        "job_seeker" -> Screen.JobSeekerDashboard.route
                        "company" -> Screen.CompanyDashboard.route
                        "admin" -> Screen.AdminDashboard.route
                        else -> Screen.JobSeekerDashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onSignUpSuccess = { role ->
                    val destination = when (role) {
                        "job_seeker" -> Screen.JobSeekerDashboard.route
                        "company" -> Screen.CompanyDashboard.route
                        "admin" -> Screen.AdminDashboard.route
                        else -> Screen.JobSeekerDashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    val destination = when (role) {
                        "job_seeker" -> Screen.JobSeekerDashboard.route
                        "company" -> Screen.CompanyDashboard.route
                        "admin" -> Screen.AdminDashboard.route
                        else -> Screen.JobSeekerDashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.RoleSelection.route) { inclusive = true }
                    }
                }
            )
        }

        // ====== Job Seeker Screens ======
        composable(
            Screen.JobSeekerDashboard.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            JobSeekerDashboardScreen(
                onNavigateToJobs = { navController.navigate(Screen.JobListing.route) },
                onNavigateToApplications = { navController.navigate(Screen.MyApplications.route) },
                onNavigateToResources = { navController.navigate(Screen.Resources.route) },
                onNavigateToInterviews = { navController.navigate(Screen.SeekerInterviews.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToContact = { navController.navigate(Screen.ContactUs.route) },
                onNavigateToJobDetail = { jobId ->
                    navController.navigate(Screen.JobDetail.createRoute(jobId))
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.JobListing.route) {
            JobListingScreen(
                onNavigateToJobDetail = { jobId ->
                    navController.navigate(Screen.JobDetail.createRoute(jobId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.JobDetail.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobDetailScreen(
                jobId = jobId,
                onNavigateToApply = {
                    navController.navigate(Screen.ApplyJob.createRoute(jobId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ApplyJob.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ApplyJobScreen(
                jobId = jobId,
                onApplicationSubmitted = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.MyApplications.route) {
            MyApplicationsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Resources.route) {
            ResourcesScreen(
                onNavigateToCVUpload = { navController.navigate(Screen.CVUpload.route) },
                onNavigateToMembership = { navController.navigate(Screen.Membership.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CVUpload.route) {
            CVUploadScreen(
                onUploadSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SeekerInterviews.route) {
            SeekerInterviewsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ====== Company Screens ======
        composable(
            Screen.CompanyDashboard.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            CompanyDashboardScreen(
                onNavigateToPostJob = { navController.navigate(Screen.PostJob.route) },
                onNavigateToMyJobs = { navController.navigate(Screen.CompanyJobs.route) },
                onNavigateToInterviews = { navController.navigate(Screen.CompanyInterviews.route) },
                onNavigateToProfile = { navController.navigate(Screen.CompanyProfile.route) },
                onNavigateToContact = { navController.navigate(Screen.ContactUs.route) },
                onNavigateToViewApplicants = { jobId ->
                    navController.navigate(Screen.ViewApplicants.createRoute(jobId))
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.PostJob.route) {
            PostJobScreen(
                onJobPosted = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditJob.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            EditJobScreen(
                jobId = jobId,
                onJobUpdated = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CompanyJobs.route) {
            CompanyJobsScreen(
                onNavigateToEditJob = { jobId ->
                    navController.navigate(Screen.EditJob.createRoute(jobId))
                },
                onNavigateToViewApplicants = { jobId ->
                    navController.navigate(Screen.ViewApplicants.createRoute(jobId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ViewApplicants.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ViewApplicantsScreen(
                jobId = jobId,
                onNavigateToScheduleInterview = { userId, applicationId ->
                    navController.navigate(Screen.ScheduleInterview.createRoute(userId, jobId, applicationId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ScheduleInterview.route,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("jobId") { type = NavType.StringType },
                navArgument("applicationId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            val applicationId = backStackEntry.arguments?.getString("applicationId") ?: ""
            ScheduleInterviewScreen(
                userId = userId,
                jobId = jobId,
                onInterviewScheduled = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CompanyInterviews.route) {
            CompanyInterviewsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CompanyProfile.route) {
            CompanyProfileScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ====== Admin Screens ======
        composable(
            Screen.AdminDashboard.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            AdminDashboardScreen(
                onNavigateToManageUsers = { navController.navigate(Screen.ManageUsers.route) },
                onNavigateToApproveCompanies = { navController.navigate(Screen.ApproveCompanies.route) },
                onNavigateToContacts = { navController.navigate(Screen.AdminContacts.route) },
                onNavigateToReports = { navController.navigate(Screen.SystemReports.route) },
                onNavigateToManageInterviews = { navController.navigate(Screen.ManageInterviews.route) },
                onNavigateToManageResources = { navController.navigate(Screen.ManagePlatformResources.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ManageUsers.route) {
            ManageUsersScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ApproveCompanies.route) {
            ApproveCompaniesScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminContacts.route) {
            AdminContactsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SystemReports.route) {
            SystemReportsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ManageInterviews.route) {
            ManageInterviewsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ManagePlatformResources.route) {
            ManagePlatformResourcesScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ====== Common Screens ======
        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ContactUs.route) {
            ContactUsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Membership.route) {
            MembershipScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
