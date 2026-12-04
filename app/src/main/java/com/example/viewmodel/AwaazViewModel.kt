package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnnouncementEntity
import com.example.data.AwaazDatabase
import com.example.data.AwaazRepository
import com.example.data.CURRENT_USER_ID
import com.example.data.CampaignContributionEntity
import com.example.data.CommunityPostEntity
import com.example.data.FundraisingCampaignEntity
import com.example.data.HelpOfferEntity
import com.example.data.HelpRequestEntity
import com.example.data.LostFoundItemEntity
import com.example.data.PostCommentEntity
import com.example.data.StudentProfileEntity
import com.example.data.StudyResourceEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AwaazDestination {
    HOME,
    COMMUNITY,
    LOST_FOUND,
    HELP,
    MORE,
    FUNDRAISING,
    STUDY_MATERIALS,
    PROFILE
}

class AwaazViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AwaazRepository =
        AwaazRepository(AwaazDatabase.getInstance(application).awaazDao())

    val profiles: StateFlow<List<StudentProfileEntity>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: StateFlow<StudentProfileEntity?> = repository.currentUserProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val posts: StateFlow<List<CommunityPostEntity>> = repository.allPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val comments: StateFlow<List<PostCommentEntity>> = repository.allComments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lostFoundItems: StateFlow<List<LostFoundItemEntity>> = repository.allLostFoundItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val helpRequests: StateFlow<List<HelpRequestEntity>> = repository.allHelpRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val helpOffers: StateFlow<List<HelpOfferEntity>> = repository.allHelpOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val campaigns: StateFlow<List<FundraisingCampaignEntity>> = repository.allCampaigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contributions: StateFlow<List<CampaignContributionEntity>> = repository.allContributions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studyResources: StateFlow<List<StudyResourceEntity>> = repository.allStudyResources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repository.allAnnouncements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentDestination = MutableStateFlow(AwaazDestination.HOME)
    val currentDestination: StateFlow<AwaazDestination> = _currentDestination.asStateFlow()

    private val _navigationBackStack = MutableStateFlow<List<AwaazDestination>>(emptyList())

    // Inspected Student Profile ID (defaults to CURRENT_USER_ID when opening own profile)
    private val _inspectedProfileId = MutableStateFlow(CURRENT_USER_ID)
    val inspectedProfileId: StateFlow<String> = _inspectedProfileId.asStateFlow()

    // Quick-open triggers when navigating from Home cards
    private val _openCreateHelpDialogOnArrival = MutableStateFlow(false)
    val openCreateHelpDialogOnArrival: StateFlow<Boolean> = _openCreateHelpDialogOnArrival.asStateFlow()

    private val _openCreateLostFoundDialogOnArrival = MutableStateFlow(false)
    val openCreateLostFoundDialogOnArrival: StateFlow<Boolean> = _openCreateLostFoundDialogOnArrival.asStateFlow()

    private val _selectedPostIdFromHome = MutableStateFlow<Long?>(null)
    val selectedPostIdFromHome: StateFlow<Long?> = _selectedPostIdFromHome.asStateFlow()

    // Toast / Snackbar banner feedback
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun navigateTo(destination: AwaazDestination) {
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
        navigateTo(AwaazDestination.PROFILE)
    }

    fun triggerGetHelpNow() {
        _openCreateHelpDialogOnArrival.value = true
        navigateTo(AwaazDestination.HELP)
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

    fun openCommunityPostDetail(postId: Long) {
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

    private fun getActiveUser(): StudentProfileEntity {
        return currentUser.value ?: StudentProfileEntity(
            id = CURRENT_USER_ID,
            name = "Zainab Tariq",
            department = "Computer Science",
            semester = "Semester 6",
            bio = "Peer mentor, open-source study note curator, and organizer at the Campus Mutual Aid Collective.",
            avatarColorHex = 0xFFAC4B28,
            email = "zainab.tariq@university.edu",
            rollNumber = "CS-2023-084"
        )
    }

    // Profile Update
    fun updateCurrentUserProfile(
        name: String,
        department: String,
        semester: String,
        bio: String,
        email: String,
        rollNumber: String,
        avatarUri: String?
    ) {
        viewModelScope.launch {
            val existing = getActiveUser()
            repository.updateProfile(
                existing.copy(
                    name = name.trim(),
                    department = department.trim(),
                    semester = semester.trim(),
                    bio = bio.trim(),
                    email = email.trim(),
                    rollNumber = rollNumber.trim(),
                    avatarUri = avatarUri
                )
            )
            showFeedback("Profile updated and saved locally.")
        }
    }

    // Community Actions
    fun createCommunityPost(category: String, title: String, content: String, imageUri: String?) {
        viewModelScope.launch {
            repository.createPost(
                author = getActiveUser(),
                category = category,
                title = title.trim(),
                content = content.trim(),
                imageUri = imageUri
            )
            showFeedback("Post published to Student Community.")
        }
    }

    fun toggleLikePost(post: CommunityPostEntity) {
        viewModelScope.launch {
            repository.toggleLikePost(post)
        }
    }

    fun addCommentToPost(postId: Long, content: String) {
        viewModelScope.launch {
            repository.addComment(postId, getActiveUser(), content.trim())
            showFeedback("Comment added.")
        }
    }

    fun deletePost(postId: Long) {
        viewModelScope.launch {
            repository.deletePost(postId)
            showFeedback("Post deleted from local storage.")
        }
    }

    fun reportPost(post: CommunityPostEntity, reason: String) {
        viewModelScope.launch {
            repository.reportPost(post, reason)
            showFeedback("Post flagged for moderation review ($reason).")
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
        imageUri: String?,
        contact: String
    ) {
        viewModelScope.launch {
            val user = getActiveUser()
            repository.createLostFoundItem(
                type = type,
                title = title.trim(),
                description = description.trim(),
                category = category,
                dateString = dateString.trim(),
                location = location.trim(),
                imageUri = imageUri,
                reporter = user,
                contact = contact.trim().ifBlank { user.email }
            )
            showFeedback("${if (type == "LOST") "Lost" else "Found"} item listing published.")
        }
    }

    fun toggleLostFoundResolved(item: LostFoundItemEntity) {
        viewModelScope.launch {
            val next = !item.isResolved
            repository.markLostFoundResolved(item, next)
            showFeedback(if (next) "Listing marked as Resolved." else "Listing reopened.")
        }
    }

    fun deleteLostFoundListing(itemId: Long) {
        viewModelScope.launch {
            repository.deleteLostFoundItem(itemId)
            showFeedback("Listing deleted.")
        }
    }

    // Help & Assistance Actions
    fun submitHelpRequest(
        category: String,
        title: String,
        situation: String,
        urgency: String
    ) {
        viewModelScope.launch {
            repository.createHelpRequest(
                requester = getActiveUser(),
                category = category,
                title = title.trim(),
                situation = situation.trim(),
                urgency = urgency
            )
            showFeedback("Help request submitted (Simulated Offline Verification active).")
        }
    }

    fun offerHelpToRequest(
        request: HelpRequestEntity,
        message: String,
        contactInfo: String
    ) {
        viewModelScope.launch {
            val user = getActiveUser()
            repository.offerHelp(
                request = request,
                helper = user,
                message = message.trim(),
                contactInfo = contactInfo.trim().ifBlank { user.email }
            )
            showFeedback("Your offer of assistance was recorded locally.")
        }
    }

    fun changeHelpRequestStatus(request: HelpRequestEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateHelpRequestStatus(request, newStatus)
            showFeedback("Request status updated to '$newStatus' (Simulated Demo).")
        }
    }

    fun deleteHelpRequest(requestId: Long) {
        viewModelScope.launch {
            repository.deleteHelpRequest(requestId)
            showFeedback("Help request removed.")
        }
    }

    // Fundraising Actions
    fun createFundraisingCampaign(
        category: String,
        title: String,
        description: String,
        beneficiaryStory: String,
        goalAmount: Double,
        deadlineDate: String
    ) {
        viewModelScope.launch {
            repository.createCampaign(
                creator = getActiveUser(),
                category = category,
                title = title.trim(),
                description = description.trim(),
                beneficiaryStory = beneficiaryStory.trim(),
                goalAmount = goalAmount,
                deadlineDate = deadlineDate.trim().ifBlank { "30 Days Left" }
            )
            showFeedback("Demo campaign created with simulated verification badge.")
        }
    }

    fun simulateCampaignContribution(
        campaign: FundraisingCampaignEntity,
        amount: Double,
        note: String
    ) {
        viewModelScope.launch {
            val user = getActiveUser()
            repository.simulateContribution(
                campaign = campaign,
                contributorName = "${user.name} (Demo Pledge)",
                amount = amount,
                note = note.trim()
            )
            showFeedback("Simulated contribution of PKR ${amount.toInt()} added to campaign!")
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
            repository.createStudyResource(
                uploader = getActiveUser(),
                title = title.trim(),
                description = description.trim(),
                category = category,
                department = department,
                semester = semester,
                subject = subject.trim(),
                fileName = fileName.trim().ifBlank { "Study_Notes.pdf" },
                fileSizeLabel = fileSizeLabel,
                fileUri = fileUri,
                sampleContentPreview = sampleContentPreview.trim()
                    .ifBlank { "Offline local document shared via AWAAZ Study Material Exchange." }
            )
            showFeedback("Study material added to local library.")
        }
    }

    fun toggleFavoriteResource(resource: StudyResourceEntity) {
        viewModelScope.launch {
            repository.toggleFavoriteResource(resource)
            val msg = if (!resource.isFavorite) "Saved to Favorites." else "Removed from Favorites."
            showFeedback(msg)
        }
    }

    fun recordResourceOpenOrDownload(resource: StudyResourceEntity) {
        viewModelScope.launch {
            repository.incrementResourceDownload(resource)
        }
    }

    fun deleteStudyResource(resourceId: Long) {
        viewModelScope.launch {
            repository.deleteStudyResource(resourceId)
            showFeedback("Study resource deleted.")
        }
    }

    fun markAnnouncementRead(announcement: AnnouncementEntity) {
        viewModelScope.launch {
            repository.markAnnouncementRead(announcement)
        }
    }

    fun resetAllDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            showFeedback("All local data reset to initial AWAAZ demo state.")
        }
    }
}
