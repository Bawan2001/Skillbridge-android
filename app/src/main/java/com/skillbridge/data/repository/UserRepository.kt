package com.skillbridge.data.repository

import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

import android.util.Base64
import com.skillbridge.SkillBridgeApp

class UserRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore,
    private val storage: FirebaseStorage = FirebaseModule.storage
) {

    companion object {
        private const val TAG = "UserRepository"
        private const val USERS_COLLECTION = "users"
        private const val PROFILE_IMAGES_PATH = "profile_images"
    }

    /**
     * Retrieves a user by their ID from Firestore.
     * @param userId The unique user ID.
     * @return Result containing the User on success.
     */
    suspend fun getUser(userId: String): Result<User> {
        return try {
            Log.d(TAG, "Fetching user: $userId")
            val snapshot = firestore.collection(USERS_COLLECTION).document(userId).get().await()
            val user = snapshot.toObject(User::class.java)
                ?: return Result.failure(Exception("User not found with ID: $userId"))

            Log.d(TAG, "User fetched successfully: ${user.name}")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch user: $userId", e)
            Result.failure(Exception("Failed to fetch user: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes a user profile in real-time.
     * Emits updates whenever the user document changes in Firestore.
     */
    fun observeUser(userId: String): Flow<Result<User>> {
        return callbackFlow {
            Log.d(TAG, "Observing user: $userId")
            val listener = firestore.collection(USERS_COLLECTION).document(userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing user: $userId", error)
                        trySend(Result.failure(Exception("Error observing user: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val user = snapshot?.toObject(User::class.java)
                    if (user != null) {
                        trySend(Result.success(user))
                    } else {
                        trySend(Result.failure(Exception("User not found: $userId")))
                    }
                }
            awaitClose {
                Log.d(TAG, "Stopped observing user: $userId")
                listener.remove()
            }
        }
    }

    /**
     * Updates a user's profile in Firestore.
     * @param user The updated User object. The userId field is used as the document ID.
     * @return Result indicating success or failure.
     */
    suspend fun updateUser(user: User): Result<Unit> {
        return try {
            Log.d(TAG, "Updating user: ${user.userId}")
            firestore.collection(USERS_COLLECTION).document(user.userId).set(user).await()
            Log.d(TAG, "User updated successfully: ${user.userId}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update user: ${user.userId}", e)
            Result.failure(Exception("Failed to update user: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all users from Firestore.
     * @return Result containing the list of all users.
     */
    suspend fun getAllUsers(): Result<List<User>> {
        return try {
            Log.d(TAG, "Fetching all users")
            val snapshot = firestore.collection(USERS_COLLECTION).get().await()
            val users = snapshot.documents.mapNotNull { it.toObject(User::class.java) }
            Log.d(TAG, "Fetched ${users.size} users")
            Result.success(users)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch all users", e)
            Result.failure(Exception("Failed to fetch users: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes all users in real-time.
     */
    fun observeAllUsers(): Flow<Result<List<User>>> {
        return callbackFlow {
            Log.d(TAG, "Observing all users")
            val listener = firestore.collection(USERS_COLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing users", error)
                        trySend(Result.failure(Exception("Error observing users: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val users = snapshot?.documents?.mapNotNull { it.toObject(User::class.java) } ?: emptyList()
                    trySend(Result.success(users))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing all users")
                listener.remove()
            }
        }
    }

    /**
     * Deletes a user document from Firestore.
     * Note: This does not delete the Firebase Auth account.
     * @param userId The ID of the user to delete.
     * @return Result indicating success or failure.
     */
    suspend fun deleteUser(userId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Deleting user: $userId")
            firestore.collection(USERS_COLLECTION).document(userId).delete().await()
            Log.d(TAG, "User deleted successfully: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete user: $userId", e)
            Result.failure(Exception("Failed to delete user: ${e.localizedMessage}", e))
        }
    }

    /**
     * Converts profile image to Base64 data URL and updates the user's profileImageUrl in Firestore.
     * @param userId The user's ID.
     * @param imageUri The local URI of the image to convert.
     * @return Result containing the Base64 data URL of the image.
     */
    suspend fun uploadProfileImage(userId: String, imageUri: Uri): Result<String> {
        return try {
            Log.d(TAG, "Converting profile image to Base64 for user: $userId")
            val contentResolver = SkillBridgeApp.instance.contentResolver
            val mimeType = contentResolver.getType(imageUri) ?: "image/jpeg"
            val inputStream = contentResolver.openInputStream(imageUri)
                ?: return Result.failure(Exception("Could not open input stream for image URI"))
            val bytes = inputStream.readBytes()
            inputStream.close()

            val base64String = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val base64DataUrl = "data:$mimeType;base64,$base64String"

            // Update the user's profile image URL in Firestore
            firestore.collection(USERS_COLLECTION).document(userId)
                .update("profileImageUrl", base64DataUrl).await()

            Log.d(TAG, "Profile image Base64 updated successfully for user: $userId")
            Result.success(base64DataUrl)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to convert profile image for user: $userId", e)
            Result.failure(Exception("Failed to process profile image: ${e.localizedMessage}", e))
        }
    }
}

