package com.skillbridge.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseModule.auth,
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    companion object {
        private const val TAG = "AuthRepository"
        private const val USERS_COLLECTION = "users"
    }

    /**
     * Returns the currently authenticated Firebase user, or null if not signed in.
     */
    fun getCurrentFirebaseUser(): FirebaseUser? {
        return auth.currentUser
    }

    /**
     * Returns true if a user is currently authenticated.
     */
    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Signs in a user with email and password.
     * @return Result containing the User profile from Firestore on success.
     */
    suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            Log.d(TAG, "Attempting sign in for: $email")
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
                ?: return Result.failure(Exception("Authentication succeeded but user ID is null"))

            val snapshot = firestore.collection(USERS_COLLECTION).document(uid).get().await()
            val user = snapshot.toObject(User::class.java)
                ?: return Result.failure(Exception("User profile not found in database"))

            Log.d(TAG, "Sign in successful for user: ${user.userId}")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Sign in failed for $email", e)
            Result.failure(Exception("Sign in failed: ${e.localizedMessage}", e))
        }
    }

    /**
     * Creates a new user account with email/password and stores the user profile in Firestore.
     * @param name Display name for the user.
     * @param email Email address.
     * @param password Password (min 6 characters enforced by Firebase).
     * @param role User role: "job_seeker", "company", or "admin".
     * @return Result containing the created User on success.
     */
    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        role: String
    ): Result<User> {
        return try {
            Log.d(TAG, "Attempting sign up for: $email with role: $role")
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
                ?: return Result.failure(Exception("Account created but user ID is null"))

            val user = User(
                userId = uid,
                name = name,
                email = email,
                role = role,
                createdAt = System.currentTimeMillis()
            )

            firestore.collection(USERS_COLLECTION).document(uid).set(user).await()

            Log.d(TAG, "Sign up successful for user: $uid")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Sign up failed for $email", e)
            Result.failure(Exception("Sign up failed: ${e.localizedMessage}", e))
        }
    }

    /**
     * Signs out the currently authenticated user.
     */
    fun signOut() {
        Log.d(TAG, "Signing out user: ${auth.currentUser?.uid}")
        auth.signOut()
    }

    /**
     * Retrieves the current user's profile from Firestore.
     * @return Result containing the User profile on success.
     */
    suspend fun getCurrentUser(): Result<User> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("No authenticated user found"))

            Log.d(TAG, "Fetching current user profile: $uid")
            val snapshot = firestore.collection(USERS_COLLECTION).document(uid).get().await()
            val user = snapshot.toObject(User::class.java)
                ?: return Result.failure(Exception("User profile not found in database"))

            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get current user", e)
            Result.failure(Exception("Failed to get user profile: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes authentication state changes as a Flow.
     * Emits true when a user is authenticated, false otherwise.
     */
    fun observeAuthState(): Flow<Boolean> {
        return callbackFlow {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                trySend(firebaseAuth.currentUser != null)
            }
            auth.addAuthStateListener(listener)
            awaitClose {
                auth.removeAuthStateListener(listener)
            }
        }
    }

    /**
     * Sends a password reset email to the specified address.
     * @param email The email address to send the reset link to.
     * @return Result indicating success or failure.
     */
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            Log.d(TAG, "Sending password reset email to: $email")
            auth.sendPasswordResetEmail(email).await()
            Log.d(TAG, "Password reset email sent successfully to: $email")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Password reset failed for $email", e)
            Result.failure(Exception("Password reset failed: ${e.localizedMessage}", e))
        }
    }
}

