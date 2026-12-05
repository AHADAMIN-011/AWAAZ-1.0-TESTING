package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import java.io.File
import java.io.FileOutputStream

// ============================================================================
// UI State Sealed Hierarchy & Firestore Diagnostics
// ============================================================================

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val isOffline: Boolean = false) : UiState<Nothing>
}

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

@Keep
data class FirestoreErrorInfo(
    val error: String = "",
    val operationType: String = "",
    val path: String? = null,
    val userId: String? = null,
    val emailVerified: Boolean? = null
)

fun handleFirestoreError(
    exception: Exception,
    operationType: OperationType,
    path: String?
): Exception {
    val currentUser = Firebase.auth.currentUser
    val errorInfo = FirestoreErrorInfo(
        error = exception.message ?: "Unknown error",
        operationType = operationType.value,
        path = path,
        userId = currentUser?.uid,
        emailVerified = currentUser?.isEmailVerified
    )
    Log.e("FirestoreError", "Firestore Operation Failed: $errorInfo", exception)
    return IllegalStateException(errorInfo.toString(), exception)
}

// ============================================================================
// Persistent Local Image Helper (prevents Photo Picker URI expiration on restart)
// ============================================================================

fun copyUriToInternalStorage(context: Context, uriString: String?, prefix: String = "img"): String? {
    if (uriString.isNullOrBlank()) return null
    if (uriString.startsWith("http://") || uriString.startsWith("https://") || uriString.startsWith("file://")) {
        return uriString
    }
    return try {
        val sourceUri = Uri.parse(uriString)
        val dir = File(context.filesDir, "awaaz_media").apply { mkdirs() }
        val targetFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output)
            }
        }
        Uri.fromFile(targetFile).toString()
    } catch (e: Exception) {
        Log.w("AwaazMedia", "Falling back to raw URI string", e)
        uriString
    }
}

// ============================================================================
// Basic Profanity & Abuse Filter for Student UGC Safety
// ============================================================================

object ProfanityFilter {
    private val blockedWords = setOf(
        "fuck", "shit", "bitch", "asshole", "bastard", "dick", "cunt",
        "slur", "kill yourself", "kys", "harass", "scamlink"
    )

    fun containsProfanity(vararg texts: String): Boolean {
        val combined = texts.joinToString(" ").lowercase()
        return blockedWords.any { word ->
            Regex("\\b${Regex.escape(word)}\\b").containsMatchIn(combined)
        }
    }
}

// ============================================================================
// Firestore Models (@Keep + @IgnoreExtraProperties + No `is`-prefixed Booleans)
// ============================================================================

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val uid: String = "",
    val name: String = "",
    val username: String = "",
    val bio: String = "",
    val gender: String = "unspecified",
    val department: String = "Computer Science",
    val semester: String = "Semester 1",
    val rollNumber: String = "",
    val photoUrl: String = "",
    val avatarColorHex: Long = 0xFFAC4B28,
    val interests: List<String> = emptyList(),
    val preferredLanguage: String = "English",
    val onlineStatus: Boolean = true,
    val showOnline: Boolean = true,
    val showDepartment: Boolean = true,
    val showProfile: Boolean = true,
    val onboardingDone: Boolean = false,
    val voiceEnabled: Boolean = true,
    val notifyAnnouncements: Boolean = true,
    val notifyReplies: Boolean = true,
    val lastMood: String = "",
    val blockedUids: List<String> = emptyList(),
    val lastSeenAt: Timestamp? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val id: String get() = uid
    val avatarUri: String? get() = photoUrl.ifBlank { null }
}

@Keep
@IgnoreExtraProperties
data class UserPrivateInfo(
    @DocumentId val id: String = "info",
    val uid: String = "",
    val email: String = "",
    val phone: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MoodEntry(
    @DocumentId val id: String = "",
    val uid: String = "",
    val mood: String = "",
    val note: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineCommunityUser(
    val id: String = "",
    val name: String = "",
    val department: String = "",
    val photoUrl: String = "",
    val avatarColorHex: Long = 0xFF5A3124,
    val onlineStatus: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class CommunityPostEntity(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorDepartment: String = "",
    val authorAvatarUrl: String = "",
    val authorAvatarColorHex: Long = 0xFFAC4B28,
    val category: String = "General Discussion",
    val title: String = "",
    val content: String = "",
    val imageUri: String? = null,
    val likesCount: Int = 0,
    val likedByUids: List<String> = emptyList(),
    val commentsCount: Int = 0,
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
) {
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class PostCommentEntity(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatarUrl: String = "",
    val authorAvatarColorHex: Long = 0xFF745646,
    val content: String = "",
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
) {
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class LostFoundItemEntity(
    @DocumentId val id: String = "",
    val type: String = "LOST", // "LOST" or "FOUND"
    val title: String = "",
    val description: String = "",
    val category: String = "Other Items",
    val dateString: String = "Today",
    val location: String = "",
    val imageUri: String? = null,
    val reporterId: String = "",
    val reporterName: String = "",
    val reporterContact: String = "",
    val resolved: Boolean = false,
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
) {
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class HelpRequestEntity(
    @DocumentId val id: String = "",
    val requesterId: String = "",
    val requesterName: String = "",
    val requesterDepartment: String = "",
    val category: String = "General Support",
    val title: String = "",
    val situation: String = "",
    val urgency: String = "Standard",
    val status: String = "Pending",
    val offersCount: Int = 0,
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
) {
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class HelpOfferEntity(
    @DocumentId val id: String = "",
    val requestId: String = "",
    val helperId: String = "",
    val helperName: String = "",
    val message: String = "",
    val contactInfo: String = "",
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FundraisingCampaignEntity(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val creatorDepartment: String = "",
    val category: String = "Emergency student support",
    val title: String = "",
    val description: String = "",
    val beneficiaryStory: String = "",
    val organizerContact: String = "",
    val deadlineDate: String = "Ongoing",
    val supportersCount: Int = 0,
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
) {
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class StudyResourceEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Lecture Notes",
    val department: String = "Computer Science",
    val semester: String = "Semester 1",
    val subject: String = "",
    val fileName: String = "",
    val fileSizeLabel: String = "PDF Document",
    val fileUri: String? = null,
    val sampleContentPreview: String = "",
    val uploaderId: String = "",
    val uploaderName: String = "",
    val downloadsCount: Int = 0,
    val favoritedByUids: List<String> = emptyList(),
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AwaazSuccessStory(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRole: String = "Student • AWAAZ Community",
    val title: String = "",
    val storyText: String = "",
    val tag: String = "Success Story",
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
) {
    val timestamp: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class CampusFoodShop(
    @DocumentId val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val locationLabel: String = "Near Main University Gate",
    val mapQuery: String = "",
    val menuItems: List<String> = emptyList(),
    val visibility: String = "CAMPUS"
)

@Keep
@IgnoreExtraProperties
data class LocalFoodOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val shopId: String = "",
    val shopName: String = "",
    val items: List<String> = emptyList(),
    val notes: String = "",
    val status: String = "Submitted",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "POST", // "POST", "COMMENT", "STORY"
    val targetId: String = "",
    val parentPostId: String = "",
    val targetAuthorId: String = "",
    val targetSnippet: String = "",
    val reason: String = "",
    val status: String = "Pending",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnnouncementEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val category: String = "Campus",
    val visibility: String = "CAMPUS",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EmergencyContactsConfig(
    @DocumentId val id: String = "emergencyContacts",
    val facultyTitle: String = "University Student Counseling & Faculty Desk",
    val facultySubtitle: String = "Confidential academic & mental well-being guidance",
    val facultyPhone: String = "PLACEHOLDER_FACULTY_PHONE",
    val ownerTitle: String = "AWAAZ Campus Support Coordinator",
    val ownerSubtitle: String = "Direct student platform assistance & escalation",
    val ownerPhone: String = "PLACEHOLDER_OWNER_PHONE",
    val nationalRescueTitle: String = "Rescue 1122 (Ambulance & Medical Emergency)",
    val nationalRescueSubtitle: String = "National emergency medical response (Pakistan default — verify for your region)",
    val nationalRescuePhone: String = "1122",
    val nationalPoliceTitle: String = "Police Emergency Helpline 15",
    val nationalPoliceSubtitle: String = "Immediate safety & law-enforcement response (Pakistan default — verify for your region)",
    val nationalPolicePhone: String = "15"
)
