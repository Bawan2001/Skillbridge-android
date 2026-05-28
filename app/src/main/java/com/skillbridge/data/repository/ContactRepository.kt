package com.skillbridge.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Contact
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ContactRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    companion object {
        private const val TAG = "ContactRepository"
        private const val CONTACTS_COLLECTION = "contacts"
    }

    /**
     * Submits a new contact message to Firestore with an auto-generated ID.
     * @param contact The Contact object to submit.
     * @return Result containing the submitted Contact with its assigned ID.
     */
    suspend fun submitContact(contact: Contact): Result<Contact> {
        return try {
            Log.d(TAG, "Submitting contact from: ${contact.name} (${contact.email})")
            val docRef = firestore.collection(CONTACTS_COLLECTION).document()
            val newContact = contact.copy(contactId = docRef.id)
            docRef.set(newContact).await()
            Log.d(TAG, "Contact submitted successfully: ${docRef.id}")
            Result.success(newContact)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to submit contact from: ${contact.name}", e)
            Result.failure(Exception("Failed to submit contact: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all contact messages from Firestore, ordered by timestamp descending.
     * @return Result containing the list of all contacts.
     */
    suspend fun getAllContacts(): Result<List<Contact>> {
        return try {
            Log.d(TAG, "Fetching all contacts")
            val snapshot = firestore.collection(CONTACTS_COLLECTION)
                .get()
                .await()
            val contacts = snapshot.documents.mapNotNull { it.toObject(Contact::class.java) }
                .sortedByDescending { it.timestamp }
            Log.d(TAG, "Fetched ${contacts.size} contacts")
            Result.success(contacts)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch all contacts", e)
            Result.failure(Exception("Failed to fetch contacts: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes all contact messages in real-time.
     */
    fun observeAllContacts(): Flow<Result<List<Contact>>> {
        return callbackFlow {
            Log.d(TAG, "Observing all contacts")
            val listener = firestore.collection(CONTACTS_COLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing contacts", error)
                        trySend(Result.failure(Exception("Error observing contacts: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val contacts = snapshot?.documents?.mapNotNull { it.toObject(Contact::class.java) } ?: emptyList()
                    val sorted = contacts.sortedByDescending { it.timestamp }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing contacts")
                listener.remove()
            }
        }
    }

    /**
     * Marks a contact message as read by setting the isRead flag to true.
     * @param contactId The ID of the contact message to mark as read.
     * @return Result indicating success or failure.
     */
    suspend fun markAsRead(contactId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Marking contact as read: $contactId")
            firestore.collection(CONTACTS_COLLECTION).document(contactId)
                .update("isRead", true).await()
            Log.d(TAG, "Contact marked as read successfully: $contactId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to mark contact as read: $contactId", e)
            Result.failure(Exception("Failed to mark contact as read: ${e.localizedMessage}", e))
        }
    }

    /**
     * Deletes a contact message from Firestore.
     * @param contactId The ID of the contact message to delete.
     * @return Result indicating success or failure.
     */
    suspend fun deleteContact(contactId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Deleting contact: $contactId")
            firestore.collection(CONTACTS_COLLECTION).document(contactId).delete().await()
            Log.d(TAG, "Contact deleted successfully: $contactId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete contact: $contactId", e)
            Result.failure(Exception("Failed to delete contact: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves the count of unread contact messages.
     * @return Result containing the count of unread contacts.
     */
    suspend fun getUnreadCount(): Result<Int> {
        return try {
            Log.d(TAG, "Fetching unread contact count")
            val snapshot = firestore.collection(CONTACTS_COLLECTION)
                .whereEqualTo("isRead", false)
                .get()
                .await()
            val count = snapshot.size()
            Log.d(TAG, "Unread contacts: $count")
            Result.success(count)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch unread count", e)
            Result.failure(Exception("Failed to fetch unread count: ${e.localizedMessage}", e))
        }
    }
}

