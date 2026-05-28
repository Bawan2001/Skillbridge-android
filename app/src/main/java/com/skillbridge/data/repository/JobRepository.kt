package com.skillbridge.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Job
import com.skillbridge.data.model.Company
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class JobRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    companion object {
        private const val TAG = "JobRepository"
        private const val JOBS_COLLECTION = "jobs"
    }

    /**
     * Creates a new job listing in Firestore with an auto-generated ID.
     * @param job The Job object to create.
     * @return Result containing the created Job with its assigned ID.
     */
    suspend fun createJob(job: Job): Result<Job> {
        return try {
            Log.d(TAG, "Creating job: ${job.title}")
            val docRef = firestore.collection(JOBS_COLLECTION).document()
            val newJob = job.copy(jobId = docRef.id)
            docRef.set(newJob).await()
            Log.d(TAG, "Job created successfully: ${docRef.id}")
            Result.success(newJob)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create job: ${job.title}", e)
            Result.failure(Exception("Failed to create job: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves a single job by its ID.
     * @param jobId The unique job ID.
     * @return Result containing the Job on success.
     */
    suspend fun getJob(jobId: String): Result<Job> {
        return try {
            Log.d(TAG, "Fetching job: $jobId")
            val snapshot = firestore.collection(JOBS_COLLECTION).document(jobId).get().await()
            val job = snapshot.toObject(Job::class.java)
                ?: return Result.failure(Exception("Job not found with ID: $jobId"))

            Log.d(TAG, "Job fetched successfully: ${job.title}")
            Result.success(job)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch job: $jobId", e)
            Result.failure(Exception("Failed to fetch job: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all active jobs, ordered by timestamp descending.
     * @return Result containing the list of all active jobs.
     */
    suspend fun getAllJobs(): Result<List<Job>> {
        return try {
            Log.d(TAG, "Fetching all active jobs")
            val snapshot = firestore.collection(JOBS_COLLECTION)
                .get()
                .await()
            val jobs = snapshot.documents.mapNotNull { it.toObject(Job::class.java) }
                .filter { it.isActive }
                .sortedByDescending { it.timestamp }
            Log.d(TAG, "Fetched ${jobs.size} active jobs")
            Result.success(jobs)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch all jobs", e)
            Result.failure(Exception("Failed to fetch jobs: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes all active jobs in real-time.
     */
    fun observeAllJobs(): Flow<Result<List<Job>>> {
        return callbackFlow {
            Log.d(TAG, "Observing all jobs")
            val listener = firestore.collection(JOBS_COLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing jobs", error)
                        trySend(Result.failure(Exception("Error observing jobs: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val jobs = snapshot?.documents?.mapNotNull { it.toObject(Job::class.java) } ?: emptyList()
                    val filtered = jobs.filter { it.isActive }
                    val sorted = filtered.sortedByDescending { it.timestamp }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing jobs")
                listener.remove()
            }
        }
    }

    /**
     * Retrieves all jobs posted by a specific company.
     * @param companyId The company's ID.
     * @return Result containing the list of jobs for the company.
     */
    suspend fun getJobsByCompany(companyId: String): Result<List<Job>> {
        return try {
            Log.d(TAG, "Fetching jobs for company: $companyId")
            val snapshot = firestore.collection(JOBS_COLLECTION)
                .whereEqualTo("companyId", companyId)
                .get()
                .await()
            val jobs = snapshot.documents.mapNotNull { it.toObject(Job::class.java) }
                .sortedByDescending { it.timestamp }
            Log.d(TAG, "Fetched ${jobs.size} jobs for company: $companyId")
            Result.success(jobs)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch jobs for company: $companyId", e)
            Result.failure(Exception("Failed to fetch company jobs: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes jobs for a specific company in real-time.
     */
    fun observeJobsByCompany(companyId: String): Flow<Result<List<Job>>> {
        return callbackFlow {
            Log.d(TAG, "Observing jobs for company: $companyId")
            val listener = firestore.collection(JOBS_COLLECTION)
                .whereEqualTo("companyId", companyId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing company jobs", error)
                        trySend(Result.failure(Exception("Error observing company jobs: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val jobs = snapshot?.documents?.mapNotNull { it.toObject(Job::class.java) } ?: emptyList()
                    val sorted = jobs.sortedByDescending { it.timestamp }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing company jobs: $companyId")
                listener.remove()
            }
        }
    }

    /**
     * Updates an existing job document in Firestore.
     * @param job The updated Job object.
     * @return Result indicating success or failure.
     */
    suspend fun updateJob(job: Job): Result<Unit> {
        return try {
            Log.d(TAG, "Updating job: ${job.jobId}")
            firestore.collection(JOBS_COLLECTION).document(job.jobId).set(job).await()
            Log.d(TAG, "Job updated successfully: ${job.jobId}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update job: ${job.jobId}", e)
            Result.failure(Exception("Failed to update job: ${e.localizedMessage}", e))
        }
    }

    /**
     * Deletes a job document from Firestore.
     * @param jobId The ID of the job to delete.
     * @return Result indicating success or failure.
     */
    suspend fun deleteJob(jobId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Deleting job: $jobId")
            firestore.collection(JOBS_COLLECTION).document(jobId).delete().await()
            Log.d(TAG, "Job deleted successfully: $jobId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete job: $jobId", e)
            Result.failure(Exception("Failed to delete job: ${e.localizedMessage}", e))
        }
    }

    /**
     * Searches for jobs by title or company name (case-insensitive prefix match).
     * @param query The search query string.
     * @return Result containing the list of matching jobs.
     */
    suspend fun searchJobs(query: String): Result<List<Job>> {
        return try {
            Log.d(TAG, "Searching jobs with query: $query")
            val allJobsResult = getAllJobs()
            if (allJobsResult.isFailure) {
                return allJobsResult
            }

            val allJobs = allJobsResult.getOrThrow()
            if (query.isBlank()) {
                return Result.success(allJobs)
            }

            val queryLower = query.lowercase().trim()
            val filtered = allJobs.filter { job ->
                job.title.lowercase().contains(queryLower) ||
                        job.companyName.lowercase().contains(queryLower) ||
                        job.description.lowercase().contains(queryLower) ||
                        job.requirements.lowercase().contains(queryLower)
            }

            Log.d(TAG, "Search returned ${filtered.size} results for query: $query")
            Result.success(filtered)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to search jobs with query: $query", e)
            Result.failure(Exception("Failed to search jobs: ${e.localizedMessage}", e))
        }
    }
}

