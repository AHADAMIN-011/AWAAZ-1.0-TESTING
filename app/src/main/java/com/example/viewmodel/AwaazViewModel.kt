package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnnouncementEntity
import com.example.data.AwaazSuccessStory
import com.example.data.CampaignRepository
import com.example.data.CampusFoodShop
import com.example.data.CommunityPostEntity
import com.example.data.ContentReport
import com.example.data.EmergencyContactsConfig
import com.example.data.EmergencyRepository
import com.example.data.FirestoreCampaignRepository
import com.example.data.FirestoreEmergencyRepository
import com.example.data.FirestoreFoodRepository
import com.example.data.FirestoreHelpRepository
import com.example.data.FirestoreLostFoundRepository
import com.example.data.FirestoreModerationRepository
import com.example.data.FirestorePostRepository
import com.example.data.FirestorePresenceRepository
import com.example.data.FirestoreStoryRepository
import com.example.data.FirestoreStudyRepository
import com.example.data.FirestoreUserRepository
import com.example.data.FoodRepository
import com.example.data.FundraisingCampaignEntity
import com.example.data.HelpOfferEntity
import com.example.data.HelpRepository
import com.example.data.HelpRequestEntity
import com.example.data.LocalFoodOrder
import com.example.data.LostFoundItemEntity
import com.example.data.LostFoundRepository
import com.example.data.ModerationRepository
import com.example.data.MoodEntry
import com.example.data.OnlineCommunityUser
import com.example.data.PostCommentEntity
import com.example.data.PostRepository
import com.example.data.PresenceRepository
import com.example.data.ProfanityFilter
import com.example.data.StoryRepository
import com.example.data.StudyRepository
import com.example.data.StudyResourceEntity
import com.example.data.UserPrivateInfo
import com.example.data.UserProfile
import com.example.data.UserRepository
import com.example.data.copyUriToInternalStorage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class AwaazDestination {
    HOME,
    LOST_FOUND,
    SOS,
    COMMUNITY,
    PROFILE,
    HELP,
    FUNDRAISING,
    STUDY_MATERIALS
}

class AwaazViewModel(
    private val appContext: Context,
    val currentUserId: String,
    databaseId: String,
    initialDisplayName: String,
    initialEmail: String,
    initialPhotoUrl: String
) : ViewModel() {

    private val userRepository: UserRepository = FirestoreUserRepository(appContext, databaseId)
    private val presenceRepository: PresenceRepository = FirestorePresenceRepository(databaseId)
    private val postRepository: PostRepository = FirestorePostRepository(databaseId)
    private val lostFoundRepository: LostFoundRepository = FirestoreLostFoundRepository(databaseId)
    private val helpRepository: HelpRepository = FirestoreHelpRepository(databaseId)
    private val studyRepository: StudyRepository = FirestoreStudyRepository(databaseId)
    private val storyRepository: StoryRepository = FirestoreStoryRepository(databaseId)
    private val foodRepository: FoodRepository = FirestoreFoodRepository(databaseId)
    private val emergencyRepository: EmergencyRepository = FirestoreEmergencyRepository(databaseId)
    private val campaignRepository: CampaignRepository = FirestoreCampaignRepository(databaseId)
    private val moderationRepository: ModerationRepository = FirestoreModerationRepository(databaseId)

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _privateInfo = MutableStateFlow<UserPrivateInfo?>(null)
    val privateInfo: StateFlow<UserPrivateInfo?> = _privateInfo.asStateFlow()

    private val _moodHistory = MutableStateFlow<List<MoodEntry>>(emptyList())
    val moodHistory: StateFlow<List<MoodEntry>> = _moodHistory.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _onlineUsers = MutableStateFlow<List<OnlineCommunityUser>>(emptyList())
    val onlineUsers: StateFlow<List<OnlineCommunityUser>> = _onlineUsers.asStateFlow()

    private val _posts = MutableStateFlow<List<CommunityPostEntity>>(emptyList())
    val posts: StateFlow<List<CommunityPostEntity>> = _posts.asStateFlow()

    private val _commentsByPost = MutableStateFlow<Map<String, List<PostCommentEntity>>>(emptyMap())
    val commentsByPost: StateFlow<Map<String, List<PostCommentEntity>>> = _commentsByPost.asStateFlow()

    private val _lostFoundItems = MutableStateFlow<List<LostFoundItemEntity>>(emptyList())
    val lostFoundItems: StateFlow<List<LostFoundItemEntity>> = _lostFoundItems.asStateFlow()

    private val _helpRequests = MutableStateFlow<List<HelpRequestEntity>>(emptyList())
    val helpRequests: StateFlow<List<HelpRequestEntity>> = _helpRequests.asStateFlow()

    private val _offersByRequest = MutableStateFlow<Map<String, List<HelpOfferEntity>>>(emptyMap())
    val offersByRequest: StateFlow<Map<String, List<HelpOfferEntity>>> = _offersByRequest.asStateFlow()

    private val _campaigns = MutableStateFlow<List<FundraisingCampaignEntity>>(emptyList())
    val campaigns: StateFlow<List<FundraisingCampaignEntity>> = _campaigns.asStateFlow()

    private val _studyResources = MutableStateFlow<List<StudyResourceEntity>>(emptyList())
    val studyResources: StateFlow<List<StudyResourceEntity>> = _studyResources.asStateFlow()

    private val _stories = MutableStateFlow<List<AwaazSuccessStory>>(emptyList())
    val stories: StateFlow<List<AwaazSuccessStory>> = _stories.asStateFlow()

    private val _foodShops = MutableStateFlow<List<CampusFoodShop>>(emptyList())
    val foodShops: StateFlow<List<CampusFoodShop>> = _foodShops.asStateFlow()

    private val _userOrders = MutableStateFlow<List<LocalFoodOrder>>(emptyList())
    val userOrders: StateFlow<List<LocalFoodOrder>> = _userOrders.asStateFlow()

    private val _emergencyContacts = MutableStateFlow(EmergencyContactsConfig())
    val emergencyContacts: StateFlow<EmergencyContactsConfig> = _emergencyContacts.asStateFlow()

    private val _reports = MutableStateFlow<List<ContentReport>>(emptyList())
    val reports: StateFlow<List<ContentReport>> = _reports.asStateFlow()

    private val _hiddenTargetIds = MutableStateFlow<Set<String>>(emptySet())
    val hiddenTargetIds: StateFlow<Set<String>> = _hiddenTargetIds.asStateFlow()

    private val _inspectedProfile = MutableStateFlow<UserProfile?>(null)
    val inspectedProfile: StateFlow<UserProfile?> = _inspectedProfile.asStateFlow()

    private val _announcements = MutableStateFlow<List<AnnouncementEntity>>(emptyList())
    val announcements: StateFlow<List<AnnouncementEntity>> = _announcements.asStateFlow()

    private val _currentDestination = MutableStateFlow(AwaazDestination.HOME)
    val currentDestination: StateFlow<AwaazDestination> = _currentDestination.asStateFlow()

    private val _navigationBackStack = MutableStateFlow<List<AwaazDestination>>(emptyList())

    private val _inspectedProfileId = MutableStateFlow(currentUserId)
    val inspectedProfileId: StateFlow<String> = _inspectedProfileId.asStateFlow()

    private val _openCreateHelpDialogOnArrival = MutableStateFlow(false)
    val openCreateHelpDialogOnArrival: StateFlow<Boolean> = _openCreateHelpDialogOnArrival.asStateFlow()

    private val _openCreateLostFoundDialogOnArrival = MutableStateFlow(false)
    val openCreateLostFoundDialogOnArrival: StateFlow<Boolean> = _openCreateLostFoundDialogOnArrival.asStateFlow()

    private val _selectedPostIdFromHome = MutableStateFlow<String?>(null)
    val selectedPostIdFromHome: StateFlow<String?> = _selectedPostIdFromHome.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isInitialProfileLoaded = MutableStateFlow(false)
    val isInitialProfileLoaded: StateFlow<Boolean> = _isInitialProfileLoaded.asStateFlow()

    init {
        initializeAndObserveStreams(
            initialDisplayName = initialDisplayName,
            initialEmail = initialEmail,
            initialPhotoUrl = initialPhotoUrl
        )
    }

    private fun initializeAndObserveStreams(
        initialDisplayName: String,
        initialEmail: String,
        initialPhotoUrl: String
    ) {
        // 1. Initialize user profile & private info in Firestore on first login
        viewModelScope.launch {
            userRepository.ensureUserInitialized(
                uid = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail,
                photoUrl = initialPhotoUrl
            ).onSuccess { profile ->
                if (_currentUser.value == null) {
                    _currentUser.value = profile
                }
                _isInitialProfileLoaded.value = true
            }.onFailure {
                _isInitialProfileLoaded.value = true
            }
        }

        // 2. Observe current user profile stream
        viewModelScope.launch {
            try {
                userRepository.getCurrentUserStream(currentUserId).collect { profile ->
                    if (profile != null) {
                        _currentUser.value = profile
                    }
                    _isInitialProfileLoaded.value = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "User profile stream error", e)
                _isInitialProfileLoaded.value = true
            }
        }

        // 3. Observe private info stream
        viewModelScope.launch {
            try {
                userRepository.getPrivateInfoStream(currentUserId).collect { info ->
                    _privateInfo.value = info
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Private info stream error", e)
            }
        }

        // 4. Observe mood history stream
        viewModelScope.launch {
            try {
                userRepository.getMoodHistoryStream(currentUserId).collect { history ->
                    _moodHistory.value = history
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Mood history stream error", e)
            }
        }

        // 5. Observe admin status & moderation reports
        viewModelScope.launch {
            try {
                moderationRepository.getAdminStatusStream(currentUserId).collect { adminFlag ->
                    _isAdmin.value = adminFlag
                    if (adminFlag) {
                        observeAdminReports()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Admin status stream error", e)
            }
        }

        // 6. Observe live online community users
        viewModelScope.launch {
            try {
                presenceRepository.getOnlineUsersStream().collect { onlineList ->
                    _onlineUsers.value = onlineList
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Online users stream error", e)
            }
        }

        // 7. Observe community posts
        viewModelScope.launch {
            try {
                postRepository.getPostsStream().collect { postList ->
                    _posts.value = postList
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Posts stream error", e)
            }
        }

        // 8. Observe Lost & Found items
        viewModelScope.launch {
            try {
                lostFoundRepository.getItemsStream().collect { items ->
                    _lostFoundItems.value = items
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Lost & Found stream error", e)
            }
        }

        // 9. Observe Help requests
        viewModelScope.launch {
            try {
                helpRepository.getRequestsStream().collect { reqs ->
                    _helpRequests.value = reqs
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Help requests stream error", e)
            }
        }

        // 10. Observe Mutual Aid Campaigns
        viewModelScope.launch {
            try {
                campaignRepository.getCampaignsStream().collect { list ->
                    _campaigns.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Campaigns stream error", e)
            }
        }

        // 11. Observe Study Resources
        viewModelScope.launch {
            try {
                studyRepository.getResourcesStream().collect { list ->
                    _studyResources.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Study resources stream error", e)
            }
        }

        // 12. Observe Success Stories
        viewModelScope.launch {
            try {
                storyRepository.getStoriesStream().collect { list ->
                    _stories.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Stories stream error", e)
            }
        }

        // 13. Observe Campus Food Shops & User Orders
        viewModelScope.launch {
            try {
                foodRepository.getFoodShopsStream().collect { shops ->
                    _foodShops.value = shops
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Food shops stream error", e)
            }
        }

        viewModelScope.launch {
            try {
                foodRepository.getUserOrdersStream(currentUserId).collect { orders ->
                    _userOrders.value = orders
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Food orders stream error", e)
            }
        }

        // 14. Observe SOS Emergency Contacts config
        viewModelScope.launch {
            try {
                emergencyRepository.getEmergencyContactsStream().collect { config ->
                    _emergencyContacts.value = config
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Emergency contacts stream error", e)
            }
        }
    }

    private fun observeAdminReports() {
        viewModelScope.launch {
            try {
                moderationRepository.getReportsStream().collect { list ->
                    _reports.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Moderation reports stream error", e)
            }
        }
    }

    fun observeCommentsForPost(postId: String) {
        if (postId.isBlank() || _commentsByPost.value.containsKey(postId)) return
        viewModelScope.launch {
            try {
                postRepository.getCommentsStream(postId).collect { commentList ->
                    _commentsByPost.value = _commentsByPost.value + (postId to commentList)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Comments stream error for $postId", e)
            }
        }
    }

    fun observeOffersForHelpRequest(requestId: String) {
        if (requestId.isBlank() || _offersByRequest.value.containsKey(requestId)) return
        viewModelScope.launch {
            try {
                helpRepository.getOffersStream(requestId).collect { offerList ->
                    _offersByRequest.value = _offersByRequest.value + (requestId to offerList)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e.cause is CancellationException) throw e.cause as CancellationException
                Log.e("AwaazVM", "Offers stream error for $requestId", e)
            }
        }
    }

    // Navigation
    fun navigateTo(destination: AwaazDestination) {
        if (destination == AwaazDestination.PROFILE) {
            _inspectedProfileId.value = currentUserId
            _inspectedProfile.value = _currentUser.value
        }
        if (_currentDestination.value != destination) {
            _navigationBackStack.value = _navigationBackStack.value + _currentDestination.value
            _currentDestination.value = destination
        }
    }

    fun navigateBack(): Boolean {
        val stack = _navigationBackStack.value
        return if (stack.isNotEmpty()) {
            val previous = stack.last()
            _navigationBackStack.value = stack.dropLast(1)
            _currentDestination.value = previous
            true
        } else if (_currentDestination.value != AwaazDestination.HOME) {
            _currentDestination.value = AwaazDestination.HOME
            true
        } else {
            false
        }
    }

    fun openStudentProfile(studentId: String) {
        _inspectedProfileId.value = studentId
        if (studentId == currentUserId) {
            _inspectedProfile.value = _currentUser.value
        } else {
            viewModelScope.launch {
                try {
                    userRepository.getUserProfileStream(studentId).collect { prof ->
                        if (_inspectedProfileId.value == studentId) {
                            _inspectedProfile.value = prof
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
        }
        if (_currentDestination.value != AwaazDestination.PROFILE) {
            _navigationBackStack.value = _navigationBackStack.value + _currentDestination.value
            _currentDestination.value = AwaazDestination.PROFILE
        }
    }

    fun triggerGetHelpNow() {
        navigateTo(AwaazDestination.SOS)
    }

    fun consumeCreateHelpTrigger() {
        _openCreateHelpDialogOnArrival.value = false
    }

    fun triggerReportLostOrProblem() {
        _openCreateLostFoundDialogOnArrival.value = true
        navigateTo(AwaazDestination.LOST_FOUND)
    }

    fun consumeCreateLostFoundTrigger() {
        _openCreateLostFoundDialogOnArrival.value = false
    }

    fun openCommunityPostDetail(postId: String) {
        _selectedPostIdFromHome.value = postId
        navigateTo(AwaazDestination.COMMUNITY)
    }

    fun consumeSelectedPostFromHome() {
        _selectedPostIdFromHome.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun hasPlayedWelcomeSound(): Boolean = userRepository.hasPlayedWelcomeSound()

    fun markWelcomeSoundPlayed() = userRepository.markWelcomeSoundPlayed()

    fun updateOnlinePresence(online: Boolean) {
        val showOnlinePref = _currentUser.value?.showOnline ?: true
        viewModelScope.launch {
            presenceRepository.setOnlineStatus(currentUserId, online, showOnlinePref)
        }
    }

    private fun getActiveUser(): UserProfile {
        return _currentUser.value ?: UserProfile(
            uid = currentUserId,
            name = Firebase.auth.currentUser?.displayName ?: "Student",
            photoUrl = Firebase.auth.currentUser?.photoUrl?.toString().orEmpty(),
            onboardingDone = true
        )
    }

    fun completeOnboarding(
        name: String,
        gender: String,
        department: String,
        semester: String
    ) {
        viewModelScope.launch {
            userRepository.completeOnboarding(
                uid = currentUserId,
                name = name,
                gender = gender,
                department = department,
                semester = semester
            ).onSuccess {
                _currentUser.value = getActiveUser().copy(
                    name = name,
                    gender = gender,
                    department = department,
                    semester = semester,
                    onboardingDone = true
                )
                showFeedback("Welcome to AWAAZ, ${name.split(" ").firstOrNull() ?: name}!")
            }.onFailure {
                showFeedback("Could not save onboarding profile. Check your connection.")
            }
        }
    }

    fun recordMoodCheckIn(mood: String) {
        viewModelScope.launch {
            userRepository.recordMoodCheckIn(currentUserId, mood).onSuccess {
                showFeedback("Daily mood check-in saved ($mood).")
            }.onFailure {
                showFeedback("Could not sync mood check-in right now.")
            }
        }
    }

    fun saveFullUserProfile(
        updatedProfile: UserProfile,
        updatedPrivateInfo: UserPrivateInfo,
        rawPickedAvatarUri: String?
    ) {
        viewModelScope.launch {
            val persistentAvatar = if (!rawPickedAvatarUri.isNullOrBlank()) {
                copyUriToInternalStorage(appContext, rawPickedAvatarUri, "avatar_$currentUserId")
                    ?: updatedProfile.photoUrl
            } else {
                updatedProfile.photoUrl
            }
            val finalProfile = updatedProfile.copy(
                uid = currentUserId,
                photoUrl = persistentAvatar,
                onboardingDone = true
            )
            userRepository.updateUserProfile(currentUserId, finalProfile).onSuccess {
                _currentUser.value = finalProfile
                userRepository.updatePrivateInfo(
                    currentUserId,
                    updatedPrivateInfo.copy(uid = currentUserId)
                )
                showFeedback("Profile updated and synced.")
            }.onFailure {
                showFeedback("Failed to save profile changes.")
            }
        }
    }

    // Community Actions (with Profanity Filter & UGC Moderation)
    fun createCommunityPost(
        category: String,
        title: String,
        content: String,
        rawImageUri: String?
    ) {
        if (ProfanityFilter.containsProfanity(title, content)) {
            showFeedback("Please keep AWAAZ respectful. Offensive language is not allowed.")
            return
        }
        viewModelScope.launch {
            val persistedImage = copyUriToInternalStorage(appContext, rawImageUri, "post_$currentUserId")
            postRepository.createPost(
                author = getActiveUser(),
                category = category,
                title = title,
                content = content,
                imageUri = persistedImage
            ).onSuccess {
                showFeedback("Post published to Community.")
            }.onFailure {
                showFeedback("Could not publish post. Please try again.")
            }
        }
    }

    fun toggleLikePost(post: CommunityPostEntity) {
        viewModelScope.launch {
            postRepository.toggleLike(post, currentUserId)
        }
    }

    fun addCommentToPost(postId: String, content: String) {
        if (ProfanityFilter.containsProfanity(content)) {
            showFeedback("Comment blocked by Community Guidelines filter.")
            return
        }
        viewModelScope.launch {
            postRepository.addComment(postId, getActiveUser(), content).onSuccess {
                showFeedback("Comment posted.")
            }.onFailure {
                showFeedback("Could not post comment.")
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            postRepository.deletePost(postId).onSuccess {
                showFeedback("Post deleted.")
            }.onFailure {
                showFeedback("Could not delete post.")
            }
        }
    }

    fun deleteComment(postId: String, commentId: String) {
        viewModelScope.launch {
            postRepository.deleteComment(postId, commentId).onSuccess {
                showFeedback("Comment removed.")
            }
        }
    }

    fun reportContent(
        targetType: String,
        targetId: String,
        parentPostId: String = "",
        targetAuthorId: String,
        targetSnippet: String,
        reason: String
    ) {
        _hiddenTargetIds.value = _hiddenTargetIds.value + targetId
        viewModelScope.launch {
            moderationRepository.submitReport(
                reporterId = currentUserId,
                targetType = targetType,
                targetId = targetId,
                parentPostId = parentPostId,
                targetAuthorId = targetAuthorId,
                targetSnippet = targetSnippet,
                reason = reason
            ).onSuccess {
                showFeedback("Reported for moderation and hidden from your feed.")
            }.onFailure {
                showFeedback("Content hidden from your feed.")
            }
        }
    }

    fun toggleBlockUser(targetUid: String, targetName: String) {
        if (targetUid.isBlank() || targetUid == currentUserId) return
        val currentBlocked = _currentUser.value?.blockedUids ?: emptyList()
        val isUnblocking = currentBlocked.contains(targetUid)
        viewModelScope.launch {
            userRepository.toggleBlockUser(currentUserId, targetUid, currentBlocked).onSuccess {
                showFeedback(
                    if (isUnblocking) "Unblocked $targetName."
                    else "Blocked $targetName. Their content is now hidden."
                )
            }
        }
    }

    // Admin Moderation Actions
    fun adminDeleteReportedContent(report: ContentReport) {
        viewModelScope.launch {
            when (report.targetType) {
                "POST" -> postRepository.deletePost(report.targetId)
                "COMMENT" -> if (report.parentPostId.isNotBlank()) {
                    postRepository.deleteComment(report.parentPostId, report.targetId)
                }
                "STORY" -> storyRepository.deleteStory(report.targetId)
            }
            moderationRepository.markReportReviewed(report.id)
            showFeedback("Reported ${report.targetType.lowercase()} removed and report resolved.")
        }
    }

    fun adminDismissReport(reportId: String) {
        viewModelScope.launch {
            moderationRepository.markReportReviewed(reportId).onSuccess {
                showFeedback("Report marked as reviewed.")
            }
        }
    }

    // Lost & Found Actions
    fun createLostFoundListing(
        type: String,
        title: String,
        description: String,
        category: String,
        dateString: String,
        location: String,
        rawImageUri: String?,
        contact: String
    ) {
        if (ProfanityFilter.containsProfanity(title, description)) {
            showFeedback("Please remove inappropriate language before posting.")
            return
        }
        viewModelScope.launch {
            val user = getActiveUser()
            val fallbackContact = _privateInfo.value?.email?.ifBlank { user.username }.orEmpty()
            val persistedImg = copyUriToInternalStorage(appContext, rawImageUri, "lf_$currentUserId")
            lostFoundRepository.createItem(
                type = type,
                title = title,
                description = description,
                category = category,
                dateString = dateString,
                location = location,
                imageUri = persistedImg,
                reporter = user,
                contact = contact.ifBlank { fallbackContact }
            ).onSuccess {
                showFeedback("${if (type == "LOST") "Lost" else "Found"} item listing published.")
            }.onFailure {
                showFeedback("Could not publish listing.")
            }
        }
    }

    fun toggleLostFoundResolved(item: LostFoundItemEntity) {
        viewModelScope.launch {
            val next = !item.resolved
            lostFoundRepository.setResolved(item.id, next).onSuccess {
                showFeedback(if (next) "Listing marked as Resolved." else "Listing reopened.")
            }
        }
    }

    fun deleteLostFoundListing(itemId: String) {
        viewModelScope.launch {
            lostFoundRepository.deleteItem(itemId).onSuccess {
                showFeedback("Listing deleted.")
            }
        }
    }

    // Help & Assistance Actions
    fun submitHelpRequest(
        category: String,
        title: String,
        situation: String,
        urgency: String
    ) {
        if (ProfanityFilter.containsProfanity(title, situation)) {
            showFeedback("Please keep help requests respectful.")
            return
        }
        viewModelScope.launch {
            helpRepository.createRequest(
                requester = getActiveUser(),
                category = category,
                title = title,
                situation = situation,
                urgency = urgency
            ).onSuccess {
                showFeedback("Peer help request published.")
            }.onFailure {
                showFeedback("Could not submit help request.")
            }
        }
    }

    fun offerHelpToRequest(
        request: HelpRequestEntity,
        message: String,
        contactInfo: String
    ) {
        viewModelScope.launch {
            val user = getActiveUser()
            val fallbackContact = _privateInfo.value?.email?.ifBlank { user.username }.orEmpty()
            helpRepository.offerHelp(
                request = request,
                helper = user,
                message = message,
                contactInfo = contactInfo.ifBlank { fallbackContact }
            ).onSuccess {
                showFeedback("Your offer of assistance has been sent.")
            }.onFailure {
                showFeedback("Could not send offer.")
            }
        }
    }

    fun changeHelpRequestStatus(request: HelpRequestEntity, newStatus: String) {
        viewModelScope.launch {
            helpRepository.updateStatus(request.id, newStatus).onSuccess {
                showFeedback("Request status updated to '$newStatus'.")
            }
        }
    }

    fun deleteHelpRequest(requestId: String) {
        viewModelScope.launch {
            helpRepository.deleteRequest(requestId).onSuccess {
                showFeedback("Help request removed.")
            }
        }
    }

    // Mutual Aid Campaigns (Play-compliant Peer Coordination Board)
    fun createMutualAidCampaign(
        category: String,
        title: String,
        description: String,
        beneficiaryStory: String,
        organizerContact: String,
        deadlineDate: String
    ) {
        if (ProfanityFilter.containsProfanity(title, description, beneficiaryStory)) {
            showFeedback("Please remove inappropriate language before creating a campaign.")
            return
        }
        viewModelScope.launch {
            val user = getActiveUser()
            val fallbackContact = _privateInfo.value?.email?.ifBlank { user.username }.orEmpty()
            campaignRepository.createCampaign(
                creator = user,
                category = category,
                title = title,
                description = description,
                beneficiaryStory = beneficiaryStory,
                organizerContact = organizerContact.ifBlank { fallbackContact },
                deadlineDate = deadlineDate
            ).onSuccess {
                showFeedback("Mutual aid campaign published.")
            }.onFailure {
                showFeedback("Could not publish campaign.")
            }
        }
    }

    fun deleteCampaign(campaignId: String) {
        viewModelScope.launch {
            campaignRepository.deleteCampaign(campaignId).onSuccess {
                showFeedback("Campaign removed.")
            }
        }
    }

    // Study Material Actions
    fun uploadStudyResource(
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
    ) {
        viewModelScope.launch {
            studyRepository.createResource(
                uploader = getActiveUser(),
                title = title,
                description = description,
                category = category,
                department = department,
                semester = semester,
                subject = subject,
                fileName = fileName.ifBlank { "Study_Notes.pdf" },
                fileSizeLabel = fileSizeLabel,
                fileUri = fileUri,
                sampleContentPreview = sampleContentPreview.ifBlank {
                    "Shared via AWAAZ Campus Study Exchange."
                }
            ).onSuccess {
                showFeedback("Study material shared with the campus library.")
            }.onFailure {
                showFeedback("Could not upload study material.")
            }
        }
    }

    fun toggleFavoriteResource(resource: StudyResourceEntity) {
        viewModelScope.launch {
            val isCurrentlyFav = resource.favoritedByUids.contains(currentUserId)
            studyRepository.toggleFavorite(resource, currentUserId).onSuccess {
                showFeedback(if (!isCurrentlyFav) "Saved to Favorites." else "Removed from Favorites.")
            }
        }
    }

    fun recordResourceOpenOrDownload(resource: StudyResourceEntity) {
        viewModelScope.launch {
            studyRepository.incrementDownloads(resource)
        }
    }

    fun deleteStudyResource(resourceId: String) {
        viewModelScope.launch {
            studyRepository.deleteResource(resourceId).onSuccess {
                showFeedback("Study resource deleted.")
            }
        }
    }

    // Stories & Food Hub Actions
    fun shareSuccessStory(title: String, storyText: String, role: String) {
        if (ProfanityFilter.containsProfanity(title, storyText)) {
            showFeedback("Story blocked by Community Guidelines filter.")
            return
        }
        viewModelScope.launch {
            storyRepository.postSuccessStory(
                author = getActiveUser(),
                authorRole = role,
                title = title,
                storyText = storyText
            ).onSuccess {
                showFeedback("Your AWAAZ success story is now live!")
            }.onFailure {
                showFeedback("Could not post story right now.")
            }
        }
    }

    fun placeFoodOrderRequest(
        shop: CampusFoodShop,
        selectedItems: List<String>,
        notes: String
    ) {
        viewModelScope.launch {
            val user = getActiveUser()
            foodRepository.placeOrderRequest(
                uid = currentUserId,
                userName = user.name,
                shop = shop,
                selectedItems = selectedItems,
                notes = notes
            ).onSuccess {
                showFeedback("Order request saved for ${shop.name}.")
            }.onFailure {
                showFeedback("Could not save food order request.")
            }
        }
    }

    // User Data Export (JSON) & Account Deletion
    fun buildUserDataExportJson(): String {
        val user = getActiveUser()
        val priv = _privateInfo.value
        val root = JSONObject().apply {
            put("uid", user.uid)
            put("name", user.name)
            put("username", user.username)
            put("department", user.department)
            put("semester", user.semester)
            put("rollNumber", user.rollNumber)
            put("bio", user.bio)
            put("email", priv?.email ?: Firebase.auth.currentUser?.email.orEmpty())
            put("phone", priv?.phone.orEmpty())
            put("lastMood", user.lastMood)
            put(
                "postsCount",
                _posts.value.count { it.authorId == currentUserId }
            )
            put(
                "moodHistory",
                JSONArray(_moodHistory.value.map { "${it.mood} (${it.note})" })
            )
        }
        return root.toString(2)
    }

    fun deleteMyAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            userRepository.deleteAccountData(currentUserId)
            try {
                Firebase.auth.currentUser?.delete()?.await()
            } catch (e: Exception) {
                Log.w("AwaazVM", "Firebase Auth user delete fallback to signOut", e)
                Firebase.auth.signOut()
            }
            onDeleted()
        }
    }
}
