package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.remote.DeviceIdentityManager
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.domain.model.DeviceBinding
import com.example.domain.model.DeviceBindingCheckResult
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface DeviceLockManager {
    fun getLocalVirtualMac(): String
    suspend fun verifyOrClaimBinding(hostUrl: String, username: String): DeviceBindingCheckResult
    suspend fun verifyExistingSessionBinding(hostUrl: String, username: String): DeviceBindingCheckResult
}

class FirestoreDeviceBindingRepository(
    private val db: FirebaseFirestore,
    private val deviceIdentity: DeviceIdentityManager,
    private val auth: FirebaseAuth = Firebase.auth
) : DeviceLockManager {

    constructor(context: Context, deviceIdentity: DeviceIdentityManager) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        deviceIdentity = deviceIdentity
    )

    companion object {
        const val ADMIN_EMAIL = "condoreabdellatif@gmail.com"
        private const val COLLECTION_DEVICE_BINDINGS = "device_bindings"
    }

    override fun getLocalVirtualMac(): String = deviceIdentity.getVirtualMac()

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    override suspend fun verifyOrClaimBinding(hostUrl: String, username: String): DeviceBindingCheckResult {
        return checkOrClaimInternal(hostUrl = hostUrl, username = username, claimIfMissing = true)
    }

    override suspend fun verifyExistingSessionBinding(hostUrl: String, username: String): DeviceBindingCheckResult {
        return checkOrClaimInternal(hostUrl = hostUrl, username = username, claimIfMissing = true)
    }

    private suspend fun checkOrClaimInternal(
        hostUrl: String,
        username: String,
        claimIfMissing: Boolean
    ): DeviceBindingCheckResult {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return DeviceBindingCheckResult.GoogleSignInRequired

        val bindingId = deviceIdentity.computeBindingId(hostUrl, username)
        val localMac = deviceIdentity.getVirtualMac()
        if (!DeviceIdentityManager.isValidBindingId(bindingId) ||
            !DeviceIdentityManager.isValidVirtualMac(localMac)
        ) {
            return DeviceBindingCheckResult.TransientFailure("Invalid device binding parameters")
        }

        val docRef = db.collection(COLLECTION_DEVICE_BINDINGS).document(bindingId)
        val docPath = docRef.path

        val snapshot = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.GET, docPath)
            return if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                // Existing doc belongs to another Google account/device
                DeviceBindingCheckResult.RejectedAnotherDevice()
            } else {
                DeviceBindingCheckResult.TransientFailure(e.localizedMessage ?: "Firestore read error")
            }
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            return DeviceBindingCheckResult.TransientFailure(e.localizedMessage ?: "Firestore read error")
        }

        if (snapshot.exists()) {
            val binding = snapshot.toObject(
                DeviceBinding::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return DeviceBindingCheckResult.RejectedAnotherDevice()

            val sameOwnerOrAdmin = binding.ownerUid == uid || isCurrentUserAdmin()
            val matchesMac = binding.boundVirtualMac.equals(localMac, ignoreCase = true)
            if (binding.status == "BOUND" && matchesMac && sameOwnerOrAdmin) {
                refreshHeartbeat(docRef = docRef, docPath = docPath, label = deviceIdentity.deviceLabel())
                return DeviceBindingCheckResult.Verified
            }
            return DeviceBindingCheckResult.RejectedAnotherDevice(binding.boundVirtualMac)
        }

        if (!claimIfMissing) {
            return DeviceBindingCheckResult.Verified
        }

        val label = deviceIdentity.deviceLabel().take(80).ifBlank { "Android TV" }
        val usernameHint = deviceIdentity.maskUsername(username).take(64).ifBlank { "user" }
        val createPayload = mapOf(
            "ownerUid" to uid,
            "boundVirtualMac" to localMac,
            "deviceLabel" to label,
            "usernameHint" to usernameHint,
            "status" to "BOUND",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        return try {
            docRef.set(createPayload).await()
            DeviceBindingCheckResult.Verified
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS
            ) {
                DeviceBindingCheckResult.RejectedAnotherDevice()
            } else {
                DeviceBindingCheckResult.TransientFailure(e.localizedMessage ?: "Firestore write error")
            }
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            DeviceBindingCheckResult.TransientFailure(e.localizedMessage ?: "Firestore write error")
        }
    }

    private suspend fun refreshHeartbeat(
        docRef: com.google.firebase.firestore.DocumentReference,
        docPath: String,
        label: String
    ) {
        try {
            docRef.update(
                mapOf(
                    "deviceLabel" to label.take(80).ifBlank { "Android TV" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
        }
    }

    fun observeOwnedBindings(userId: String): Flow<List<DeviceBinding>> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() && it == userId }
            ?: throw IllegalStateException("Authenticated Google user required.")
        val path = COLLECTION_DEVICE_BINDINGS
        emitAll(
            db.collection(COLLECTION_DEVICE_BINDINGS)
                .whereEqualTo("ownerUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DeviceBinding::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllBindingsForAdmin(): Flow<List<DeviceBinding>> = flow {
        val uid = requireUserId()
        check(isCurrentUserAdmin()) { "Admin privileges required." }
        val path = COLLECTION_DEVICE_BINDINGS
        emitAll(
            db.collection(COLLECTION_DEVICE_BINDINGS)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DeviceBinding::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun releaseBindingByHostAndUsernameAsAdmin(hostUrl: String, username: String): Result<Unit> {
        val cleanUser = username.trim()
        if (cleanUser.isBlank()) {
            return Result.failure(IllegalArgumentException("Username cannot be blank"))
        }
        val bindingId = deviceIdentity.computeBindingId(hostUrl, cleanUser)
        return releaseBindingAsAdmin(bindingId)
    }

    suspend fun releaseBindingAsAdmin(bindingId: String): Result<Unit> {
        var docPath = "$COLLECTION_DEVICE_BINDINGS/$bindingId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Admin privileges required to release device binding." }
            require(DeviceIdentityManager.isValidBindingId(bindingId)) { "Invalid binding ID" }
            val docRef = db.collection(COLLECTION_DEVICE_BINDINGS).document(bindingId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
