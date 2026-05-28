package com.skillbridge.data.repository

import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

import android.util.Base64
import com.skillbridge.SkillBridgeApp

class ResourceRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore,
    private val storage: FirebaseStorage = FirebaseModule.storage
) {

    companion object {
        private const val TAG = "ResourceRepository"
        private const val RESOURCES_COLLECTION = "resources"
        private const val CVS_STORAGE_PATH = "cvs"
    }

    /**
     * Retrieves a user's resource document from Firestore.
     * The resource document ID matches the userId (one resource per user).
     * @param userId The user's ID.
     * @return Result containing the Resource on success.
     */
    suspend fun getResource(userId: String): Result<Resource> {
        return try {
            Log.d(TAG, "Fetching resource for user: $userId")
            val snapshot = firestore.collection(RESOURCES_COLLECTION).document(userId).get().await()
            val resource = snapshot.toObject(Resource::class.java)
                ?: return Result.failure(Exception("Resource not found for user: $userId"))

            Log.d(TAG, "Resource fetched successfully for user: $userId")
            Result.success(resource)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch resource for user: $userId", e)
            Result.failure(Exception("Failed to fetch resource: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes a user's resource document in real-time.
     */
    fun observeResource(userId: String): Flow<Result<Resource>> {
        return callbackFlow {
            Log.d(TAG, "Observing resource for user: $userId")
            val listener = firestore.collection(RESOURCES_COLLECTION).document(userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing resource for user: $userId", error)
                        trySend(Result.failure(Exception("Error observing resource: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val resource = snapshot?.toObject(Resource::class.java)
                    if (resource != null) {
                        trySend(Result.success(resource))
                    } else {
                        trySend(Result.failure(Exception("Resource not found for user: $userId")))
                    }
                }
            awaitClose {
                Log.d(TAG, "Stopped observing resource for user: $userId")
                listener.remove()
            }
        }
    }

    /**
     * Updates or creates a user's resource document in Firestore.
     * Uses the userId as the document ID so each user has exactly one resource.
     * @param resource The Resource object to save.
     * @return Result indicating success or failure.
     */
    suspend fun updateResource(resource: Resource): Result<Unit> {
        return try {
            Log.d(TAG, "Updating resource for user: ${resource.userId}")
            val updatedResource = resource.copy(
                resourceId = resource.userId,
                lastUpdated = System.currentTimeMillis()
            )
            firestore.collection(RESOURCES_COLLECTION).document(resource.userId)
                .set(updatedResource).await()
            Log.d(TAG, "Resource updated successfully for user: ${resource.userId}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update resource for user: ${resource.userId}", e)
            Result.failure(Exception("Failed to update resource: ${e.localizedMessage}", e))
        }
    }

    /**
     * Converts a CV file to Base64 data URL and updates the resource document with the URL.
     * @param userId The user's ID.
     * @param fileUri The local URI of the CV file.
     * @param fileName The original file name of the CV.
     * @return Result containing the Base64 data URL of the CV.
     */
    suspend fun uploadCV(userId: String, fileUri: Uri, fileName: String): Result<String> {
        return try {
            Log.d(TAG, "Converting CV to Base64 for user: $userId, file: $fileName")
            val contentResolver = SkillBridgeApp.instance.contentResolver
            val mimeType = contentResolver.getType(fileUri) ?: "application/pdf"
            val inputStream = contentResolver.openInputStream(fileUri)
                ?: return Result.failure(Exception("Could not open input stream for CV file URI"))
            val bytes = inputStream.readBytes()
            inputStream.close()

            val base64String = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val base64DataUrl = "data:$mimeType;base64,$base64String"

            // Update the resource document with the CV URL and file name
            val resourceDoc = firestore.collection(RESOURCES_COLLECTION).document(userId)
            val snapshot = resourceDoc.get().await()

            if (snapshot.exists()) {
                resourceDoc.update(
                    mapOf(
                        "cvUrl" to base64DataUrl,
                        "cvFileName" to fileName,
                        "lastUpdated" to System.currentTimeMillis()
                    )
                ).await()
            } else {
                // Create a new resource document if one doesn't exist
                val newResource = Resource(
                    resourceId = userId,
                    userId = userId,
                    cvUrl = base64DataUrl,
                    cvFileName = fileName,
                    lastUpdated = System.currentTimeMillis()
                )
                resourceDoc.set(newResource).await()
            }

            Log.d(TAG, "CV Base64 saved successfully for user: $userId")
            Result.success(base64DataUrl)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to convert CV for user: $userId", e)
            Result.failure(Exception("Failed to process CV: ${e.localizedMessage}", e))
        }
    }

    /**
     * Clears the CV fields in the resource document in Firestore.
     * @param userId The user's ID.
     * @param fileName The file name of the CV.
     * @return Result indicating success or failure.
     */
    suspend fun deleteCv(userId: String, fileName: String): Result<Unit> {
        return try {
            Log.d(TAG, "Deleting CV for user: $userId")

            // Clear CV fields in the resource document in Firestore
            firestore.collection(RESOURCES_COLLECTION).document(userId)
                .update(
                    mapOf(
                        "cvUrl" to "",
                        "cvFileName" to "",
                        "lastUpdated" to System.currentTimeMillis()
                    )
                ).await()

            Log.d(TAG, "CV cleared successfully in Firestore for user: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear CV for user: $userId", e)
            Result.failure(Exception("Failed to clear CV: ${e.localizedMessage}", e))
        }
    }
}

