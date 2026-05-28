package com.skillbridge.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.AdminResource
import kotlinx.coroutines.tasks.await

class AdminResourceRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    companion object {
        private const val TAG = "AdminResourceRepository"
        private const val COLLECTION = "admin_resources"
    }

    /**
     * Fetches all admin-managed resources.
     */
    suspend fun getAllResources(): Result<List<AdminResource>> {
        return try {
            Log.d(TAG, "Fetching all admin resources")
            val snapshot = firestore.collection(COLLECTION)
                .orderBy("lastUpdated", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get().await()
            val resources = snapshot.documents.mapNotNull { it.toObject(AdminResource::class.java) }
            Log.d(TAG, "Fetched ${resources.size} admin resources")
            Result.success(resources)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch admin resources", e)
            Result.failure(Exception("Failed to load resources: ${e.localizedMessage}", e))
        }
    }

    /**
     * Creates a new admin resource.
     */
    suspend fun createResource(resource: AdminResource): Result<AdminResource> {
        return try {
            Log.d(TAG, "Creating admin resource: ${resource.title}")
            val docRef = firestore.collection(COLLECTION).document()
            val newResource = resource.copy(
                resourceId = docRef.id,
                lastUpdated = System.currentTimeMillis()
            )
            docRef.set(newResource).await()
            Log.d(TAG, "Admin resource created: ${newResource.resourceId}")
            Result.success(newResource)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create admin resource", e)
            Result.failure(Exception("Failed to create resource: ${e.localizedMessage}", e))
        }
    }

    /**
     * Updates an existing admin resource.
     */
    suspend fun updateResource(resource: AdminResource): Result<Unit> {
        return try {
            Log.d(TAG, "Updating admin resource: ${resource.resourceId}")
            val updated = resource.copy(lastUpdated = System.currentTimeMillis())
            firestore.collection(COLLECTION).document(resource.resourceId)
                .set(updated).await()
            Log.d(TAG, "Admin resource updated: ${resource.resourceId}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update admin resource: ${resource.resourceId}", e)
            Result.failure(Exception("Failed to update resource: ${e.localizedMessage}", e))
        }
    }

    /**
     * Deletes an admin resource by ID.
     */
    suspend fun deleteResource(resourceId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Deleting admin resource: $resourceId")
            firestore.collection(COLLECTION).document(resourceId).delete().await()
            Log.d(TAG, "Admin resource deleted: $resourceId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete admin resource: $resourceId", e)
            Result.failure(Exception("Failed to delete resource: ${e.localizedMessage}", e))
        }
    }
}

