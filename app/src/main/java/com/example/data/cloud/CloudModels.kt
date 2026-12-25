package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserCloudProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val plan: String = "free",
    val licenseCodeId: String? = null,
    @ServerTimestamp val supporterSince: Timestamp? = null,
    @ServerTimestamp val lastBackupAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isSupporter: Boolean
        get() = plan == "supporter"
}

data class CloudUserSummary(
    val uid: String,
    val displayName: String,
    val email: String?,
    val photoUrl: String?
)

data class CloudAccountUiState(
    val user: CloudUserSummary? = null,
    val profile: UserCloudProfile? = null,
    val isAuthBusy: Boolean = false,
    val isCloudBusy: Boolean = false,
    val isWebDavBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val webDavUrl: String = "",
    val webDavUsername: String = "",
    val webDavPassword: String = "",
    val saveWebDavPassword: Boolean = false,
    val donateUrl: String = DEFAULT_DONATE_URL
) {
    companion object {
        const val DEFAULT_DONATE_URL = "https://github.com/raoofco/FACToR#support"
    }
}
