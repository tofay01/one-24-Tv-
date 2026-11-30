package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class DeviceBinding(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val boundVirtualMac: String = "",
    val deviceLabel: String = "",
    val usernameHint: String = "",
    val status: String = "BOUND",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface DeviceBindingCheckResult {
    data object Verified : DeviceBindingCheckResult
    data class RejectedAnotherDevice(val boundMacHint: String? = null) : DeviceBindingCheckResult
    data object GoogleSignInRequired : DeviceBindingCheckResult
    data class TransientFailure(val message: String) : DeviceBindingCheckResult
}
