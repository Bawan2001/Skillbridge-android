package com.skillbridge.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Application
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ApplicationRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    companion object {
        private const val TAG = "ApplicationRepository"
        private const val APPLICATIONS_COLLECTION = "applications"
    }

    /**
     * Creates a new job application in Firestore with an auto-generated ID.
     * @param application The Application object to create.
     * @return Result containing the created Application with its assigned ID.
     */
    suspend fun createApplication(application: Application): Result<Application> {
        return try {
            Log.d(TAG, "Creating application for job: ${application.jobId} by user: ${application.userId}")
            val docRef = firestore.collection(APPLICATIONS_COLLECTION).document()
            val newApplication = application.copy(applicationId = docRef.id)
            docRef.set(newApplication).await()
            Log.d(TAG, "Application created successfully: ${docRef.id}")
            Result.success(newApplication)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create application", e)
            Result.failure(Exception("Failed to create application: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all applications submitted by a specific user, ordered by timestamp descending.
     * @param userId The user's ID.
     * @return Result containing the list of applications.
     */
    suspend fun getApplicationsByUser(userId: String): Result<List<Application>> {
        return try {
            Log.d(TAG, "Fetching applications for user: $userId")
            val snapshot = firestore.collection(APPLICATIONS_COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .await()
            val applications = snapshot.documents.mapNotNull { it.toObject(Application::class.java) }
                .sortedByDescending { it.timestamp }
            Log.d(TAG, "Fetched ${applications.size} applications for user: $userId")
            Result.success(applications)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch applications for user: $userId", e)
            Result.failure(Exception("Failed to fetch applications: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes applications for a specific user in real-time.
     */
    fun observeApplicationsByUser(userId: String): Flow<Result<List<Application>>> {
        return callbackFlow {
            Log.d(TAG, "Observing applications for user: $userId")
            val listener = firestore.collection(APPLICATIONS_COLLECTION)
                .whereEqualTo("userId", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing user applications", error)
                        trySend(Result.failure(Exception("Error observing applications: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val applications = snapshot?.documents?.mapNotNull { it.toObject(Application::class.java) } ?: emptyList()
                    val sorted = applications.sortedByDescending { it.timestamp }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing user applications: $userId")
                listener.remove()
            }
        }
    }

    /**
     * Retrieves all applications for a specific job, ordered by timestamp descending.
     * @param jobId The job's ID.
     * @param companyId The company's user ID (used for logging/validation).
     * @return Result containing the list of applications for the job.
     */
    suspend fun getApplicationsByJob(jobId: String, companyId: String): Result<List<Application>> {
        return try {
            Log.d(TAG, "Fetching applications for job: $jobId, company: $companyId")
            val snapshot = firestore.collection(APPLICATIONS_COLLECTION)
                .whereEqualTo("jobId", jobId)
                .get()
                .await()
            val applications = snapshot.documents.mapNotNull { it.toObject(Application::class.java) }
                .sortedByDescending { it.timestamp }
            Log.d(TAG, "Fetched ${applications.size} applications for job: $jobId")
            Result.success(applications)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch applications for job: $jobId", e)
            Result.failure(Exception("Failed to fetch job applications: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes applications for a specific job in real-time.
     */
    fun observeApplicationsByJob(jobId: String): Flow<Result<List<Application>>> {
        return callbackFlow {
            Log.d(TAG, "Observing applications for job: $jobId")
            val listener = firestore.collection(APPLICATIONS_COLLECTION)
                .whereEqualTo("jobId", jobId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing job applications", error)
                        trySend(Result.failure(Exception("Error observing job applications: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val applications = snapshot?.documents?.mapNotNull { it.toObject(Application::class.java) } ?: emptyList()
                    val sorted = applications.sortedByDescending { it.timestamp }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing job applications: $jobId")
                listener.remove()
            }
        }
    }

    /**
     * Updates the status of an application (e.g., Pending → Accepted/Rejected).
     * @param applicationId The ID of the application to update.
     * @param status The new status string.
     * @return Result indicating success or failure.
     */
    suspend fun updateApplicationStatus(applicationId: String, status: String): Result<Unit> {
        return try {
            Log.d(TAG, "Updating application status: $applicationId to $status")
            firestore.collection(APPLICATIONS_COLLECTION).document(applicationId)
                .update("status", status).await()
            Log.d(TAG, "Application status updated successfully: $applicationId → $status")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update application status: $applicationId", e)
            Result.failure(Exception("Failed to update application status: ${e.localizedMessage}", e))
        }
    }

    /**
     * Deletes an application from Firestore.
     * @param applicationId The ID of the application to delete.
     * @return Result indicating success or failure.
     */
    suspend fun deleteApplication(applicationId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Deleting application: $applicationId")
            firestore.collection(APPLICATIONS_COLLECTION).document(applicationId).delete().await()
            Log.d(TAG, "Application deleted successfully: $applicationId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete application: $applicationId", e)
            Result.failure(Exception("Failed to delete application: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves the total count of all applications in Firestore (Admin only).
     * @return Result containing the total count of applications.
     */
    suspend fun getAllApplicationsCount(): Result<Int> {
        return try {
            Log.d(TAG, "Fetching total application count")
            val snapshot = firestore.collection(APPLICATIONS_COLLECTION)
                .get()
                .await()
            val count = snapshot.size()
            Log.d(TAG, "Total applications: $count")
            Result.success(count)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch application count", e)
            Result.failure(Exception("Failed to fetch application count: ${e.localizedMessage}", e))
        }
    }
}

