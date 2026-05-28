package com.skillbridge.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillbridge.data.FirebaseModule
import com.skillbridge.data.model.Company
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CompanyRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    companion object {
        private const val TAG = "CompanyRepository"
        private const val COMPANIES_COLLECTION = "companies"
    }

    /**
     * Creates a new company in Firestore with an auto-generated ID.
     * @param company The Company object to create. The companyId will be set to the generated document ID.
     * @return Result containing the created Company with its assigned ID.
     */
    suspend fun createCompany(company: Company): Result<Company> {
        return try {
            Log.d(TAG, "Creating company: ${company.name}")
            val docRef = firestore.collection(COMPANIES_COLLECTION).document()
            val newCompany = company.copy(companyId = docRef.id)
            docRef.set(newCompany).await()
            Log.d(TAG, "Company created successfully: ${docRef.id}")
            Result.success(newCompany)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create company: ${company.name}", e)
            Result.failure(Exception("Failed to create company: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves a company by its ID.
     * @param companyId The unique company ID.
     * @return Result containing the Company on success.
     */
    suspend fun getCompany(companyId: String): Result<Company> {
        return try {
            Log.d(TAG, "Fetching company: $companyId")
            val snapshot = firestore.collection(COMPANIES_COLLECTION).document(companyId).get().await()
            val company = snapshot.toObject(Company::class.java)
                ?: return Result.failure(Exception("Company not found with ID: $companyId"))

            Log.d(TAG, "Company fetched successfully: ${company.name}")
            Result.success(company)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch company: $companyId", e)
            Result.failure(Exception("Failed to fetch company: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all companies owned by a specific user.
     * @param ownerId The owner's user ID.
     * @return Result containing the list of companies.
     */
    suspend fun getCompaniesByOwner(ownerId: String): Result<List<Company>> {
        return try {
            Log.d(TAG, "Fetching companies for owner: $ownerId")
            val snapshot = firestore.collection(COMPANIES_COLLECTION)
                .whereEqualTo("ownerId", ownerId)
                .get()
                .await()
            val companies = snapshot.documents.mapNotNull { it.toObject(Company::class.java) }
            Log.d(TAG, "Fetched ${companies.size} companies for owner: $ownerId")
            Result.success(companies)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch companies for owner: $ownerId", e)
            Result.failure(Exception("Failed to fetch companies: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all companies from Firestore, ordered by creation date descending.
     * @return Result containing the list of all companies.
     */
    suspend fun getAllCompanies(): Result<List<Company>> {
        return try {
            Log.d(TAG, "Fetching all companies")
            val snapshot = firestore.collection(COMPANIES_COLLECTION)
                .orderBy("createdAt", Query.Direction.DESCENDING) // Note: query might use standard direction
                .get()
                .await()
            val companies = snapshot.documents.mapNotNull { it.toObject(Company::class.java) }
            Log.d(TAG, "Fetched ${companies.size} companies")
            Result.success(companies)
        } catch (e: Exception) {
            // Retry without ordering in case index is not built
            try {
                val snapshot = firestore.collection(COMPANIES_COLLECTION).get().await()
                val companies = snapshot.documents.mapNotNull { it.toObject(Company::class.java) }
                    .sortedByDescending { it.createdAt }
                Result.success(companies)
            } catch (e2: Exception) {
                Log.e(TAG, "Failed to fetch all companies", e)
                Result.failure(Exception("Failed to fetch companies: ${e.localizedMessage}", e))
            }
        }
    }

    /**
     * Observes all companies in real-time.
     */
    fun observeAllCompanies(): Flow<Result<List<Company>>> {
        return callbackFlow {
            Log.d(TAG, "Observing all companies")
            val listener = firestore.collection(COMPANIES_COLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing companies", error)
                        trySend(Result.failure(Exception("Error observing companies: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val companies = snapshot?.documents?.mapNotNull { it.toObject(Company::class.java) } ?: emptyList()
                    val sorted = companies.sortedByDescending { it.createdAt }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing companies")
                listener.remove()
            }
        }
    }

    /**
     * Updates an existing company document in Firestore.
     * @param company The updated Company object.
     * @return Result indicating success or failure.
     */
    suspend fun updateCompany(company: Company): Result<Unit> {
        return try {
            Log.d(TAG, "Updating company: ${company.companyId}")
            firestore.collection(COMPANIES_COLLECTION).document(company.companyId).set(company).await()
            Log.d(TAG, "Company updated successfully: ${company.companyId}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update company: ${company.companyId}", e)
            Result.failure(Exception("Failed to update company: ${e.localizedMessage}", e))
        }
    }

    /**
     * Approves a company by setting its isApproved flag to true.
     * @param companyId The ID of the company to approve.
     * @return Result indicating success or failure.
     */
    suspend fun approveCompany(companyId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Approving company: $companyId")
            firestore.collection(COMPANIES_COLLECTION).document(companyId)
                .update("isApproved", true).await()
            Log.d(TAG, "Company approved successfully: $companyId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to approve company: $companyId", e)
            Result.failure(Exception("Failed to approve company: ${e.localizedMessage}", e))
        }
    }

    /**
     * Retrieves all companies that have not yet been approved (pending admin review).
     * @return Result containing the list of pending companies.
     */
    suspend fun getPendingCompanies(): Result<List<Company>> {
        return try {
            Log.d(TAG, "Fetching pending companies")
            val snapshot = firestore.collection(COMPANIES_COLLECTION)
                .whereEqualTo("isApproved", false)
                .get()
                .await()
            val companies = snapshot.documents.mapNotNull { it.toObject(Company::class.java) }
                .sortedByDescending { it.createdAt }
            Log.d(TAG, "Fetched ${companies.size} pending companies")
            Result.success(companies)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch pending companies", e)
            Result.failure(Exception("Failed to fetch pending companies: ${e.localizedMessage}", e))
        }
    }

    /**
     * Observes pending (unapproved) companies in real-time.
     */
    fun observePendingCompanies(): Flow<Result<List<Company>>> {
        return callbackFlow {
            Log.d(TAG, "Observing pending companies")
            val listener = firestore.collection(COMPANIES_COLLECTION)
                .whereEqualTo("isApproved", false)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error observing pending companies", error)
                        trySend(Result.failure(Exception("Error observing pending companies: ${error.localizedMessage}", error)))
                        return@addSnapshotListener
                    }
                    val companies = snapshot?.documents?.mapNotNull { it.toObject(Company::class.java) } ?: emptyList()
                    val sorted = companies.sortedByDescending { it.createdAt }
                    trySend(Result.success(sorted))
                }
            awaitClose {
                Log.d(TAG, "Stopped observing pending companies")
                listener.remove()
            }
        }
    }
}

