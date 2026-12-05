package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

// ============================================================================
// Repository Interfaces (Clean Architecture Abstraction Layer)
// ============================================================================

interface UserRepository {
    fun getCurrentUserStream(uid: String): Flow<UserProfile?>
    fun getPrivateInfoStream(uid: String): Flow<UserPrivateInfo?>
    fun getMoodHistoryStream(uid: String): Flow<List<MoodEntry>>
    fun getUserProfileStream(uid: String): Flow<UserProfile?>
    suspend fun ensureUserInitialized(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String
    ): Result<UserProfile>
    suspend fun completeOnboarding(
        uid: String,
        name: String,
        gender: String,
        department: String,
        semester: String
    ): Result<Unit>
    suspend fun updateUserProfile(uid: String, profile: UserProfile): Result<Unit>
    suspend fun updatePrivateInfo(uid: String, privateInfo: UserPrivateInfo): Result<Unit>
    suspend fun recordMoodCheckIn(uid: String, mood: String, note: String = ""): Result<Unit>
    suspend fun toggleBlockUser(uid: String, targetUid: String, currentBlocked: List<String>): Result<Unit>
    suspend fun deleteAccountData(uid: String): Result<Unit>
    fun hasPlayedWelcomeSound(): Boolean
    fun markWelcomeSoundPlayed()
}

interface PresenceRepository {
    fun getOnlineUsersStream(): Flow<List<OnlineCommunityUser>>
    suspend fun setOnlineStatus(uid: String, online: Boolean, showOnlinePref: Boolean): Result<Unit>
}

interface PostRepository {
    fun getPostsStream(): Flow<List<CommunityPostEntity>>
    fun getCommentsStream(postId: String): Flow<List<PostCommentEntity>>
    suspend fun createPost(
        author: UserProfile,
        category: String,
        title: String,
        content: String,
        imageUri: String?
    ): Result<String>
    suspend fun toggleLike(post: CommunityPostEntity, currentUid: String): Result<Unit>
    suspend fun addComment(postId: String, author: UserProfile, content: String): Result<String>
    suspend fun deletePost(postId: String): Result<Unit>
    suspend fun deleteComment(postId: String, commentId: String): Result<Unit>
}

interface LostFoundRepository {
    fun getItemsStream(): Flow<List<LostFoundItemEntity>>
    suspend fun createItem(
        type: String,
        title: String,
        description: String,
        category: String,
        dateString: String,
        location: String,
        imageUri: String?,
        reporter: UserProfile,
        contact: String
    ): Result<String>
    suspend fun setResolved(itemId: String, resolved: Boolean): Result<Unit>
    suspend fun deleteItem(itemId: String): Result<Unit>
}

interface HelpRepository {
    fun getRequestsStream(): Flow<List<HelpRequestEntity>>
    fun getOffersStream(requestId: String): Flow<List<HelpOfferEntity>>
    suspend fun createRequest(
        requester: UserProfile,
        category: String,
        title: String,
        situation: String,
        urgency: String
    ): Result<String>
    suspend fun offerHelp(
        request: HelpRequestEntity,
        helper: UserProfile,
        message: String,
        contactInfo: String
    ): Result<String>
    suspend fun updateStatus(requestId: String, newStatus: String): Result<Unit>
    suspend fun deleteRequest(requestId: String): Result<Unit>
}

interface StudyRepository {
    fun getResourcesStream(): Flow<List<StudyResourceEntity>>
    suspend fun createResource(
        uploader: UserProfile,
        title: String,
        description: String,
        category: String,
        department: String,
        semester: String,
        subject: String,
        fileName: String,
        fileSizeLabel: String,
        fileUri: String?,
        sampleContentPreview: String
    ): Result<String>
    suspend fun toggleFavorite(resource: StudyResourceEntity, uid: String): Result<Unit>
    suspend fun incrementDownloads(resource: StudyResourceEntity): Result<Unit>
    suspend fun deleteResource(resourceId: String): Result<Unit>
}

interface StoryRepository {
    fun getStoriesStream(): Flow<List<AwaazSuccessStory>>
    suspend fun postSuccessStory(
        author: UserProfile,
        authorRole: String,
        title: String,
        storyText: String,
        tag: String = "Success Story"
    ): Result<String>
    suspend fun deleteStory(storyId: String): Result<Unit>
}

interface FoodRepository {
    fun getFoodShopsStream(): Flow<List<CampusFoodShop>>
    fun getUserOrdersStream(uid: String): Flow<List<LocalFoodOrder>>
    suspend fun placeOrderRequest(
        uid: String,
        userName: String,
        shop: CampusFoodShop,
        selectedItems: List<String>,
        notes: String
    ): Result<String>
}

interface EmergencyRepository {
    fun getEmergencyContactsStream(): Flow<EmergencyContactsConfig>
}

interface CampaignRepository {
    fun getCampaignsStream(): Flow<List<FundraisingCampaignEntity>>
    suspend fun createCampaign(
        creator: UserProfile,
        category: String,
        title: String,
        description: String,
        beneficiaryStory: String,
        organizerContact: String,
        deadlineDate: String
    ): Result<String>
    suspend fun deleteCampaign(campaignId: String): Result<Unit>
}

interface ModerationRepository {
    fun getReportsStream(): Flow<List<ContentReport>>
    fun getAdminStatusStream(uid: String): Flow<Boolean>
    suspend fun submitReport(
        reporterId: String,
        targetType: String,
        targetId: String,
        parentPostId: String,
        targetAuthorId: String,
        targetSnippet: String,
        reason: String
    ): Result<String>
    suspend fun markReportReviewed(reportId: String): Result<Unit>
    suspend fun deleteReport(reportId: String): Result<Unit>
}

// ============================================================================
// Firestore Repository Implementations
// ============================================================================

private const val PREFS_NAME = "awaaz_app_prefs"
private const val KEY_WELCOME_SOUND_PLAYED = "welcome_calm_sound_played_once"
private const val BOOTSTRAPPED_ADMIN_EMAIL = "ahadking6969@gmail.com"

class FirestoreUserRepository(
    context: Context,
    databaseId: String
) : UserRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getCurrentUserStream(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid).snapshots().map { snapshot ->
            snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    override fun getUserProfileStream(uid: String): Flow<UserProfile?> = getCurrentUserStream(uid)

    override fun getPrivateInfoStream(uid: String): Flow<UserPrivateInfo?> =
        db.collection("users").document(uid)
            .collection("private").document("info")
            .snapshots().map { snapshot ->
                snapshot.toObject(UserPrivateInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    override fun getMoodHistoryStream(uid: String): Flow<List<MoodEntry>> =
        db.collection("users").document(uid)
            .collection("moods")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .snapshots().map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(MoodEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }

    override suspend fun ensureUserInitialized(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String
    ): Result<UserProfile> = try {
        val userRef = db.collection("users").document(uid)
        val existingSnap = userRef.get().await()
        val existing = existingSnap.toObject(
            UserProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        )
        if (existing != null && existing.name.isNotBlank()) {
            // Update photoUrl if user still has blank photoUrl and Google provided one
            if (existing.photoUrl.isBlank() && photoUrl.isNotBlank()) {
                userRef.set(
                    mapOf(
                        "photoUrl" to photoUrl,
                        "onlineStatus" to existing.showOnline,
                        "lastSeenAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
            } else {
                userRef.set(
                    mapOf(
                        "onlineStatus" to existing.showOnline,
                        "lastSeenAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
            }
            Result.success(existing.copy(photoUrl = existing.photoUrl.ifBlank { photoUrl }))
        } else {
            val cleanName = displayName.trim().ifBlank {
                email.substringBefore("@").replaceFirstChar { it.uppercase() }.ifBlank { "Student" }
            }
            val cleanUsername = email.substringBefore("@")
                .lowercase()
                .replace(Regex("[^a-z0-9_]"), "")
                .ifBlank { "student_${uid.take(5).lowercase()}" }

            val newProfile = mapOf(
                "uid" to uid,
                "name" to cleanName,
                "username" to cleanUsername,
                "bio" to "University student on AWAAZ.",
                "gender" to "unspecified",
                "department" to "Computer Science",
                "semester" to "Semester 1",
                "rollNumber" to "",
                "photoUrl" to photoUrl,
                "avatarColorHex" to 0xFFAC4B28L,
                "interests" to listOf("Peer Support", "Study Groups"),
                "preferredLanguage" to "English",
                "onlineStatus" to true,
                "showOnline" to true,
                "showDepartment" to true,
                "showProfile" to true,
                "onboardingDone" to false,
                "voiceEnabled" to true,
                "notifyAnnouncements" to true,
                "notifyReplies" to true,
                "lastMood" to "",
                "blockedUids" to emptyList<String>(),
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(newProfile, SetOptions.merge()).await()

            val privateRef = userRef.collection("private").document("info")
            privateRef.set(
                mapOf(
                    "uid" to uid,
                    "email" to email,
                    "phone" to "",
                    "emergencyContactName" to "",
                    "emergencyContactPhone" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()

            val created = userRef.get().await().toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: UserProfile(uid = uid, name = cleanName, username = cleanUsername, photoUrl = photoUrl)
            Result.success(created)
        }
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.WRITE, "users/$uid"))
    }

    override suspend fun completeOnboarding(
        uid: String,
        name: String,
        gender: String,
        department: String,
        semester: String
    ): Result<Unit> = try {
        db.collection("users").document(uid).set(
            mapOf(
                "uid" to uid,
                "name" to name.trim(),
                "gender" to gender.trim().lowercase(),
                "department" to department.trim(),
                "semester" to semester.trim(),
                "onboardingDone" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/$uid"))
    }

    override suspend fun updateUserProfile(uid: String, profile: UserProfile): Result<Unit> = try {
        val data = mapOf(
            "uid" to uid,
            "name" to profile.name.trim(),
            "username" to profile.username.trim(),
            "bio" to profile.bio.trim(),
            "gender" to profile.gender.trim().lowercase(),
            "department" to profile.department.trim(),
            "semester" to profile.semester.trim(),
            "rollNumber" to profile.rollNumber.trim(),
            "photoUrl" to profile.photoUrl,
            "avatarColorHex" to profile.avatarColorHex,
            "interests" to profile.interests,
            "preferredLanguage" to profile.preferredLanguage,
            "onlineStatus" to (profile.onlineStatus && profile.showOnline),
            "showOnline" to profile.showOnline,
            "showDepartment" to profile.showDepartment,
            "showProfile" to profile.showProfile,
            "onboardingDone" to true,
            "voiceEnabled" to profile.voiceEnabled,
            "notifyAnnouncements" to profile.notifyAnnouncements,
            "notifyReplies" to profile.notifyReplies,
            "lastMood" to profile.lastMood,
            "blockedUids" to profile.blockedUids,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("users").document(uid).set(data, SetOptions.merge()).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/$uid"))
    }

    override suspend fun updatePrivateInfo(uid: String, privateInfo: UserPrivateInfo): Result<Unit> = try {
        db.collection("users").document(uid)
            .collection("private").document("info")
            .set(
                mapOf(
                    "uid" to uid,
                    "email" to privateInfo.email.trim(),
                    "phone" to privateInfo.phone.trim(),
                    "emergencyContactName" to privateInfo.emergencyContactName.trim(),
                    "emergencyContactPhone" to privateInfo.emergencyContactPhone.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/$uid/private/info"))
    }

    override suspend fun recordMoodCheckIn(uid: String, mood: String, note: String): Result<Unit> = try {
        val userRef = db.collection("users").document(uid)
        userRef.set(
            mapOf(
                "uid" to uid,
                "lastMood" to mood,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()

        val moodDoc = userRef.collection("moods").document()
        moodDoc.set(
            mapOf(
                "uid" to uid,
                "mood" to mood,
                "note" to note,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "users/$uid/moods"))
    }

    override suspend fun toggleBlockUser(
        uid: String,
        targetUid: String,
        currentBlocked: List<String>
    ): Result<Unit> = try {
        val nextBlocked = if (currentBlocked.contains(targetUid)) {
            currentBlocked - targetUid
        } else {
            currentBlocked + targetUid
        }
        db.collection("users").document(uid).set(
            mapOf(
                "uid" to uid,
                "blockedUids" to nextBlocked,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/$uid"))
    }

    override suspend fun deleteAccountData(uid: String): Result<Unit> = try {
        val userRef = db.collection("users").document(uid)
        try {
            userRef.collection("private").document("info").delete().await()
        } catch (_: Exception) {
        }
        userRef.delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "users/$uid"))
    }

    override fun hasPlayedWelcomeSound(): Boolean =
        prefs.getBoolean(KEY_WELCOME_SOUND_PLAYED, false)

    override fun markWelcomeSoundPlayed() {
        prefs.edit().putBoolean(KEY_WELCOME_SOUND_PLAYED, true).apply()
    }
}

class FirestorePresenceRepository(
    databaseId: String
) : PresenceRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getOnlineUsersStream(): Flow<List<OnlineCommunityUser>> =
        db.collection("users")
            .whereEqualTo("onlineStatus", true)
            .limit(30)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val user = doc.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (user != null && user.showOnline && user.name.isNotBlank()) {
                        OnlineCommunityUser(
                            id = user.uid.ifBlank { doc.id },
                            name = user.name,
                            department = if (user.showDepartment) user.department else "Campus Student",
                            photoUrl = user.photoUrl,
                            avatarColorHex = user.avatarColorHex,
                            onlineStatus = true
                        )
                    } else {
                        null
                    }
                }
            }

    override suspend fun setOnlineStatus(
        uid: String,
        online: Boolean,
        showOnlinePref: Boolean
    ): Result<Unit> = try {
        db.collection("users").document(uid).set(
            mapOf(
                "uid" to uid,
                "onlineStatus" to (online && showOnlinePref),
                "lastSeenAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/$uid"))
    }
}

class FirestorePostRepository(
    databaseId: String
) : PostRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getPostsStream(): Flow<List<CommunityPostEntity>> =
        db.collection("posts")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CommunityPostEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAtMillis }
            }

    override fun getCommentsStream(postId: String): Flow<List<PostCommentEntity>> =
        db.collection("posts").document(postId)
            .collection("comments")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        PostCommentEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedBy { it.createdAtMillis }
            }

    override suspend fun createPost(
        author: UserProfile,
        category: String,
        title: String,
        content: String,
        imageUri: String?
    ): Result<String> = try {
        val docRef = db.collection("posts").document()
        val payload = mapOf(
            "authorId" to author.uid,
            "authorName" to author.name.ifBlank { "Student" },
            "authorDepartment" to if (author.showDepartment) author.department else "University Member",
            "authorAvatarUrl" to author.photoUrl,
            "authorAvatarColorHex" to author.avatarColorHex,
            "category" to category,
            "title" to title.trim(),
            "content" to content.trim(),
            "imageUri" to imageUri,
            "likesCount" to 0,
            "likedByUids" to emptyList<String>(),
            "commentsCount" to 0,
            "visibility" to "CAMPUS",
            "createdAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        Result.success(docRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "posts"))
    }

    override suspend fun toggleLike(post: CommunityPostEntity, currentUid: String): Result<Unit> = try {
        val isLiked = post.likedByUids.contains(currentUid)
        val updatedLikedBy = if (isLiked) {
            post.likedByUids - currentUid
        } else {
            post.likedByUids + currentUid
        }
        db.collection("posts").document(post.id).update(
            mapOf(
                "likedByUids" to updatedLikedBy,
                "likesCount" to updatedLikedBy.size
            )
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "posts/${post.id}"))
    }

    override suspend fun addComment(
        postId: String,
        author: UserProfile,
        content: String
    ): Result<String> = try {
        val postRef = db.collection("posts").document(postId)
        val commentRef = postRef.collection("comments").document()
        commentRef.set(
            mapOf(
                "postId" to postId,
                "authorId" to author.uid,
                "authorName" to author.name.ifBlank { "Student" },
                "authorAvatarUrl" to author.photoUrl,
                "authorAvatarColorHex" to author.avatarColorHex,
                "content" to content.trim(),
                "visibility" to "CAMPUS",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        try {
            postRef.update("commentsCount", FieldValue.increment(1)).await()
        } catch (_: Exception) {
        }
        Result.success(commentRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "posts/$postId/comments"))
    }

    override suspend fun deletePost(postId: String): Result<Unit> = try {
        db.collection("posts").document(postId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "posts/$postId"))
    }

    override suspend fun deleteComment(postId: String, commentId: String): Result<Unit> = try {
        db.collection("posts").document(postId)
            .collection("comments").document(commentId)
            .delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "posts/$postId/comments/$commentId"))
    }
}

class FirestoreLostFoundRepository(
    databaseId: String
) : LostFoundRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getItemsStream(): Flow<List<LostFoundItemEntity>> =
        db.collection("lostFound")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        LostFoundItemEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAtMillis }
            }

    override suspend fun createItem(
        type: String,
        title: String,
        description: String,
        category: String,
        dateString: String,
        location: String,
        imageUri: String?,
        reporter: UserProfile,
        contact: String
    ): Result<String> = try {
        val docRef = db.collection("lostFound").document()
        docRef.set(
            mapOf(
                "type" to type,
                "title" to title.trim(),
                "description" to description.trim(),
                "category" to category,
                "dateString" to dateString.trim(),
                "location" to location.trim(),
                "imageUri" to imageUri,
                "reporterId" to reporter.uid,
                "reporterName" to reporter.name.ifBlank { "Student" },
                "reporterContact" to contact.trim(),
                "resolved" to false,
                "visibility" to "CAMPUS",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "lostFound"))
    }

    override suspend fun setResolved(itemId: String, resolved: Boolean): Result<Unit> = try {
        db.collection("lostFound").document(itemId)
            .update("resolved", resolved).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "lostFound/$itemId"))
    }

    override suspend fun deleteItem(itemId: String): Result<Unit> = try {
        db.collection("lostFound").document(itemId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "lostFound/$itemId"))
    }
}

class FirestoreHelpRepository(
    databaseId: String
) : HelpRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getRequestsStream(): Flow<List<HelpRequestEntity>> =
        db.collection("helpRequests")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        HelpRequestEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAtMillis }
            }

    override fun getOffersStream(requestId: String): Flow<List<HelpOfferEntity>> =
        db.collection("helpRequests").document(requestId)
            .collection("offers")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        HelpOfferEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }

    override suspend fun createRequest(
        requester: UserProfile,
        category: String,
        title: String,
        situation: String,
        urgency: String
    ): Result<String> = try {
        val docRef = db.collection("helpRequests").document()
        docRef.set(
            mapOf(
                "requesterId" to requester.uid,
                "requesterName" to requester.name.ifBlank { "Student" },
                "requesterDepartment" to if (requester.showDepartment) requester.department else "Campus Student",
                "category" to category,
                "title" to title.trim(),
                "situation" to situation.trim(),
                "urgency" to urgency,
                "status" to "Pending",
                "offersCount" to 0,
                "visibility" to "CAMPUS",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "helpRequests"))
    }

    override suspend fun offerHelp(
        request: HelpRequestEntity,
        helper: UserProfile,
        message: String,
        contactInfo: String
    ): Result<String> = try {
        val reqRef = db.collection("helpRequests").document(request.id)
        val offerRef = reqRef.collection("offers").document()
        offerRef.set(
            mapOf(
                "requestId" to request.id,
                "helperId" to helper.uid,
                "helperName" to helper.name.ifBlank { "Student" },
                "message" to message.trim(),
                "contactInfo" to contactInfo.trim(),
                "visibility" to "CAMPUS",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        try {
            reqRef.update(
                mapOf(
                    "offersCount" to (request.offersCount + 1),
                    "status" to "Assistance Offered"
                )
            ).await()
        } catch (_: Exception) {
        }
        Result.success(offerRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "helpRequests/${request.id}/offers"))
    }

    override suspend fun updateStatus(requestId: String, newStatus: String): Result<Unit> = try {
        db.collection("helpRequests").document(requestId)
            .update("status", newStatus).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "helpRequests/$requestId"))
    }

    override suspend fun deleteRequest(requestId: String): Result<Unit> = try {
        db.collection("helpRequests").document(requestId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "helpRequests/$requestId"))
    }
}

class FirestoreStudyRepository(
    databaseId: String
) : StudyRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getResourcesStream(): Flow<List<StudyResourceEntity>> =
        db.collection("studyResources")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        StudyResourceEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }

    override suspend fun createResource(
        uploader: UserProfile,
        title: String,
        description: String,
        category: String,
        department: String,
        semester: String,
        subject: String,
        fileName: String,
        fileSizeLabel: String,
        fileUri: String?,
        sampleContentPreview: String
    ): Result<String> = try {
        val docRef = db.collection("studyResources").document()
        docRef.set(
            mapOf(
                "title" to title.trim(),
                "description" to description.trim(),
                "category" to category,
                "department" to department,
                "semester" to semester,
                "subject" to subject.trim(),
                "fileName" to fileName.trim(),
                "fileSizeLabel" to fileSizeLabel,
                "fileUri" to fileUri,
                "sampleContentPreview" to sampleContentPreview.trim(),
                "uploaderId" to uploader.uid,
                "uploaderName" to uploader.name.ifBlank { "Student" },
                "downloadsCount" to 0,
                "favoritedByUids" to emptyList<String>(),
                "visibility" to "CAMPUS",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "studyResources"))
    }

    override suspend fun toggleFavorite(resource: StudyResourceEntity, uid: String): Result<Unit> = try {
        val nextFavs = if (resource.favoritedByUids.contains(uid)) {
            resource.favoritedByUids - uid
        } else {
            resource.favoritedByUids + uid
        }
        db.collection("studyResources").document(resource.id)
            .update("favoritedByUids", nextFavs).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "studyResources/${resource.id}"))
    }

    override suspend fun incrementDownloads(resource: StudyResourceEntity): Result<Unit> = try {
        db.collection("studyResources").document(resource.id)
            .update("downloadsCount", resource.downloadsCount + 1).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "studyResources/${resource.id}"))
    }

    override suspend fun deleteResource(resourceId: String): Result<Unit> = try {
        db.collection("studyResources").document(resourceId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "studyResources/$resourceId"))
    }
}

class FirestoreStoryRepository(
    databaseId: String
) : StoryRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getStoriesStream(): Flow<List<AwaazSuccessStory>> =
        db.collection("stories")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        AwaazSuccessStory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.timestamp }
            }

    override suspend fun postSuccessStory(
        author: UserProfile,
        authorRole: String,
        title: String,
        storyText: String,
        tag: String
    ): Result<String> = try {
        val docRef = db.collection("stories").document()
        docRef.set(
            mapOf(
                "authorId" to author.uid,
                "authorName" to author.name.ifBlank { "Student" },
                "authorRole" to authorRole.trim().ifBlank { "${author.department} • ${author.semester}" },
                "title" to title.trim(),
                "storyText" to storyText.trim(),
                "tag" to tag,
                "visibility" to "CAMPUS",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "stories"))
    }

    override suspend fun deleteStory(storyId: String): Result<Unit> = try {
        db.collection("stories").document(storyId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "stories/$storyId"))
    }
}

class FirestoreFoodRepository(
    databaseId: String
) : FoodRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    private val defaultCampusShops = listOf(
        CampusFoodShop(
            id = "chai_bethak_campus",
            name = "Chai Bethak & Paratha Corner",
            phoneNumber = "0301-4829104",
            locationLabel = "Opposite Gate 1, University Road",
            mapQuery = "Chai Bethak University Gate",
            menuItems = listOf(
                "Doodh Patti Chai (PKR 80)",
                "Aloo Cheese Paratha (PKR 180)",
                "Chicken Roll Paratha (PKR 260)",
                "Bun Plaster & Omelette (PKR 150)"
            )
        ),
        CampusFoodShop(
            id = "spice_courtyard_grill",
            name = "Spice Courtyard Student Grill",
            phoneNumber = "0322-7193450",
            locationLabel = "Student Center Food Walk",
            mapQuery = "Spice Courtyard Student Center",
            menuItems = listOf(
                "Zinger Burger + Fries (PKR 390)",
                "Grilled Chicken Shawarma (PKR 220)",
                "Loaded Masala Fries (PKR 250)",
                "Mint Margarita (PKR 140)"
            )
        ),
        CampusFoodShop(
            id = "campus_bake_wraps",
            name = "Campus Bake & Wraps",
            phoneNumber = "0333-9045612",
            locationLabel = "Near Central Library Lawn",
            mapQuery = "Campus Bake and Wraps Library",
            menuItems = listOf(
                "Club Sandwich (PKR 280)",
                "Chicken Fajita Panini (PKR 340)",
                "Iced Caramel Latte (PKR 260)",
                "Fudge Brownie Slice (PKR 170)"
            )
        )
    )

    override fun getFoodShopsStream(): Flow<List<CampusFoodShop>> =
        db.collection("foodShops")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(20)
            .snapshots()
            .map { snapshot ->
                val remote = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CampusFoodShop::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                remote.ifEmpty { defaultCampusShops }
            }

    override fun getUserOrdersStream(uid: String): Flow<List<LocalFoodOrder>> =
        db.collection("orders")
            .whereEqualTo("userId", uid)
            .limit(30)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        LocalFoodOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }

    override suspend fun placeOrderRequest(
        uid: String,
        userName: String,
        shop: CampusFoodShop,
        selectedItems: List<String>,
        notes: String
    ): Result<String> = try {
        val docRef = db.collection("orders").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "userName" to userName.ifBlank { "Student" },
                "shopId" to shop.id,
                "shopName" to shop.name,
                "items" to selectedItems,
                "notes" to notes.trim(),
                "status" to "Order Request Sent",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "orders"))
    }
}

class FirestoreEmergencyRepository(
    databaseId: String
) : EmergencyRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getEmergencyContactsStream(): Flow<EmergencyContactsConfig> =
        db.collection("appConfig").document("emergencyContacts")
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    EmergencyContactsConfig::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: EmergencyContactsConfig()
            }
}

class FirestoreCampaignRepository(
    databaseId: String
) : CampaignRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getCampaignsStream(): Flow<List<FundraisingCampaignEntity>> =
        db.collection("campaigns")
            .whereEqualTo("visibility", "CAMPUS")
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        FundraisingCampaignEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAtMillis }
            }

    override suspend fun createCampaign(
        creator: UserProfile,
        category: String,
        title: String,
        description: String,
        beneficiaryStory: String,
        organizerContact: String,
        deadlineDate: String
    ): Result<String> = try {
        val docRef = db.collection("campaigns").document()
        docRef.set(
            mapOf(
                "creatorId" to creator.uid,
                "creatorName" to creator.name.ifBlank { "Student" },
                "creatorDepartment" to if (creator.showDepartment) creator.department else "Campus Student",
                "category" to category,
                "title" to title.trim(),
                "description" to description.trim(),
                "beneficiaryStory" to beneficiaryStory.trim(),
                "organizerContact" to organizerContact.trim(),
                "deadlineDate" to deadlineDate.trim().ifBlank { "Ongoing" },
                "supportersCount" to 0,
                "visibility" to "CAMPUS",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "campaigns"))
    }

    override suspend fun deleteCampaign(campaignId: String): Result<Unit> = try {
        db.collection("campaigns").document(campaignId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "campaigns/$campaignId"))
    }
}

class FirestoreModerationRepository(
    databaseId: String
) : ModerationRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    override fun getAdminStatusStream(uid: String): Flow<Boolean> =
        db.collection("admins").document(uid).snapshots().map { snapshot ->
            val currentUser = Firebase.auth.currentUser
            val isBootstrapped = currentUser?.email?.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) == true &&
                currentUser.isEmailVerified
            isBootstrapped || snapshot.exists()
        }

    override fun getReportsStream(): Flow<List<ContentReport>> =
        db.collection("reports")
            .whereIn("status", listOf("Pending", "Reviewed"))
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        ContentReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }

    override suspend fun submitReport(
        reporterId: String,
        targetType: String,
        targetId: String,
        parentPostId: String,
        targetAuthorId: String,
        targetSnippet: String,
        reason: String
    ): Result<String> = try {
        val docRef = db.collection("reports").document()
        docRef.set(
            mapOf(
                "reporterId" to reporterId,
                "targetType" to targetType,
                "targetId" to targetId,
                "parentPostId" to parentPostId,
                "targetAuthorId" to targetAuthorId,
                "targetSnippet" to targetSnippet.take(160),
                "reason" to reason,
                "status" to "Pending",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.CREATE, "reports"))
    }

    override suspend fun markReportReviewed(reportId: String): Result<Unit> = try {
        db.collection("reports").document(reportId)
            .update("status", "Reviewed").await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId"))
    }

    override suspend fun deleteReport(reportId: String): Result<Unit> = try {
        db.collection("reports").document(reportId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(handleFirestoreError(e, OperationType.DELETE, "reports/$reportId"))
    }
}
