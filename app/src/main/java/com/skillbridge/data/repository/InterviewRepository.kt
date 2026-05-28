package com.skillbridge.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Interview
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class InterviewRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    companion object {
        private const val TAG = "InterviewRepository"
        private const val INTERVIEWS_COLLECTION = "interviews"
    }

    /**
     * Creates a new interview in Firestore with an auto-generated ID.
     * @param interview The Interview object to create.
     * @return Result containing the created Interview with its assigned ID.
     */
    suspend fun createInterview(interview: Interview): Result<Interview> {
        return try {
            Log.d(TAG, "Creating interview for job: ${interview.jobTitle} with user: ${interview.userName}")
            val docRef = firestore.collection(INTERVIEWS_COLLECTION).document()
            val newInterview = interview.copy(interviewId = docRef.id)
            docRef.set(newInterview).await()
            Log.d(TAG, "Interview created successfully: ${docRef.id}")
            Result.success(newInterview)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create interview", e)
            Result.failure(Exception("Failed to create interview: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all interviews for a specific user, ordered by timestamp descending.
     * @param userId The user's ID.
     * @return Result containing the list of interviews.
     */
    suspend fun getInterviewsByUser(userId: String): Result<List<Interview>> {
        return try {
            Log.d(TAG, "Fetching interviews for user: $userId")
            val snapshot = firestore.collection(INTERVIEWS_COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .await()
            val interviews = snapshot.documents.mapNotNull { it.toObject(Interview::class.java) }
                .sortedByDescending { it.timestamp }
            Log.d(TAG, "Fetched ${interviews.size} interviews for user: $userId")
            Result.success(interviews)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch interviews for user: $userId", e)
            Result.failure(Exception("Failed to fetch interviews: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes interviews for a specific user in real-time.
     */
    fun observeInterviewsByUser(userId: String): Flow<Result<List<Interview>>> {
        return callbackFlow {
            Log.d(TAG, "Observing interviews for user: $userId")
            val listener = firestore.collection(INTERVIEWS_COLLECTION)
                .whereEqualTo("userId", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing user interviews", error)
                        trySend(Result.failure(Exception("Error observing interviews: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val interviews = snapshot?.documents?.mapNotNull { it.toObject(Interview::class.java) } ?: emptyList()
                    val sorted = interviews.sortedByDescending { it.timestamp }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing user interviews: $userId")
                listener.remove()
            }
        }
    }

    /**
     * Retrieves all interviews for a specific company, ordered by timestamp descending.
     * @param companyId The company's ID.
     * @return Result containing the list of interviews.
     */
    suspend fun getInterviewsByCompany(companyId: String): Result<List<Interview>> {
        return try {
            Log.d(TAG, "Fetching interviews for company: $companyId")
            val snapshot = firestore.collection(INTERVIEWS_COLLECTION)
                .whereEqualTo("companyId", companyId)
                .get()
                .await()
            val interviews = snapshot.documents.mapNotNull { it.toObject(Interview::class.java) }
                .sortedByDescending { it.timestamp }
            Log.d(TAG, "Fetched ${interviews.size} interviews for company: $companyId")
            Result.success(interviews)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch interviews for company: $companyId", e)
            Result.failure(Exception("Failed to fetch company interviews: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes interviews for a specific company in real-time.
     */
    fun observeInterviewsByCompany(companyId: String): Flow<Result<List<Interview>>> {
        return callbackFlow {
            Log.d(TAG, "Observing interviews for company: $companyId")
            val listener = firestore.collection(INTERVIEWS_COLLECTION)
                .whereEqualTo("companyId", companyId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing company interviews", error)
                        trySend(Result.failure(Exception("Error observing company interviews: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val interviews = snapshot?.documents?.mapNotNull { it.toObject(Interview::class.java) } ?: emptyList()
                    val sorted = interviews.sortedByDescending { it.timestamp }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing company interviews: $companyId")
                listener.remove()
            }
        }
    }

    /**
     * Updates the status of an interview (e.g., Scheduled → Accepted/Rejected/Completed).
     * @param interviewId The ID of the interview to update.
     * @param status The new status string.
     * @return Result indicating success or failure.
     */
    suspend fun updateInterviewStatus(interviewId: String, status: String): Result<Unit> {
        return try {
            Log.d(TAG, "Updating interview status: $interviewId to $status")
            firestore.collection(INTERVIEWS_COLLECTION).document(interviewId)
                .update("status", status).await()
            Log.d(TAG, "Interview status updated successfully: $interviewId → $status")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update interview status: $interviewId", e)
            Result.failure(Exception("Failed to update interview status: ${e.localizedMessage}", e))
        }
    }

    /**
     * Deletes an interview from Firestore.
     * @param interviewId The ID of the interview to delete.
     * @return Result indicating success or failure.
     */
    suspend fun deleteInterview(interviewId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Deleting interview: $interviewId")
            firestore.collection(INTERVIEWS_COLLECTION).document(interviewId).delete().await()
            Log.d(TAG, "Interview deleted successfully: $interviewId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete interview: $interviewId", e)
            Result.failure(Exception("Failed to delete interview: ${e.localizedMessage}", e))
        }
    }

    /**
     * Updates an existing interview in Firestore.
     * @param interview The Interview object to update.
     * @return Result indicating success or failure.
     */
    suspend fun updateInterview(interview: Interview): Result<Unit> {
        return try {
            Log.d(TAG, "Updating interview: ${interview.interviewId}")
            firestore.collection(INTERVIEWS_COLLECTION).document(interview.interviewId).set(interview).await()
            Log.d(TAG, "Interview updated successfully: ${interview.interviewId}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update interview: ${interview.interviewId}", e)
            Result.failure(Exception("Failed to update interview: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all interviews in the system, ordered by timestamp descending.
     * @return Result containing the list of interviews.
     */
    suspend fun getAllInterviews(): Result<List<Interview>> {
        return try {
            Log.d(TAG, "Fetching all interviews for admin")
            val snapshot = firestore.collection(INTERVIEWS_COLLECTION)
                .get()
                .await()
            val interviews = snapshot.documents.mapNotNull { it.toObject(Interview::class.java) }
                .sortedByDescending { it.timestamp }
            Log.d(TAG, "Fetched ${interviews.size} interviews in total")
            Result.success(interviews)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch all interviews", e)
            Result.failure(Exception("Failed to fetch all interviews: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes all interviews in the system in real-time.
     */
    fun observeAllInterviews(): Flow<Result<List<Interview>>> {
        return callbackFlow {
            Log.d(TAG, "Observing all interviews for admin")
            val listener = firestore.collection(INTERVIEWS_COLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing all interviews", error)
                        trySend(Result.failure(Exception("Error observing all interviews: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val interviews = snapshot?.documents?.mapNotNull { it.toObject(Interview::class.java) } ?: emptyList()
                    val sorted = interviews.sortedByDescending { it.timestamp }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing all interviews")
                listener.remove()
            }
        }
    }
}

