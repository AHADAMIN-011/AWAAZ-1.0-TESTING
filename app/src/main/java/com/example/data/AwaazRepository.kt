package com.example.data

import kotlinx.coroutines.flow.Flow

class AwaazRepository(private val dao: AwaazDao) {

    val allProfiles: Flow<List<StudentProfileEntity>> = dao.getAllProfiles()
    val currentUserProfile: Flow<StudentProfileEntity?> = dao.getProfileById(CURRENT_USER_ID)
    val allPosts: Flow<List<CommunityPostEntity>> = dao.getAllPosts()
    val allComments: Flow<List<PostCommentEntity>> = dao.getAllComments()
    val allLostFoundItems: Flow<List<LostFoundItemEntity>> = dao.getAllLostFoundItems()
    val allHelpRequests: Flow<List<HelpRequestEntity>> = dao.getAllHelpRequests()
    val allHelpOffers: Flow<List<HelpOfferEntity>> = dao.getAllHelpOffers()
    val allCampaigns: Flow<List<FundraisingCampaignEntity>> = dao.getAllCampaigns()
    val allContributions: Flow<List<CampaignContributionEntity>> = dao.getAllContributions()
    val allStudyResources: Flow<List<StudyResourceEntity>> = dao.getAllStudyResources()
    val allAnnouncements: Flow<List<AnnouncementEntity>> = dao.getAllAnnouncements()

    suspend fun ensureSeeded() {
        if (dao.getProfileCount() == 0) {
            seedDemoData()
        }
    }

    suspend fun resetDemoData() {
        dao.clearProfiles()
        dao.clearPosts()
        dao.clearComments()
        dao.clearLostFound()
        dao.clearHelpRequests()
        dao.clearHelpOffers()
        dao.clearCampaigns()
        dao.clearContributions()
        dao.clearStudyResources()
        dao.clearAnnouncements()
        seedDemoData()
    }

    suspend fun updateProfile(profile: StudentProfileEntity) {
        dao.upsertProfile(profile)
    }

    // Community Post Actions
    suspend fun createPost(
        author: StudentProfileEntity,
        category: String,
        title: String,
        content: String,
        imageUri: String?
    ) {
        dao.insertPost(
            CommunityPostEntity(
                authorId = author.id,
                authorName = author.name,
                authorDepartment = author.department,
                authorSemester = author.semester,
                category = category,
                title = title,
                content = content,
                imageUri = imageUri,
                likesCount = 0,
                isLikedByMe = false,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleLikePost(post: CommunityPostEntity) {
        val nowLiked = !post.isLikedByMe
        val updatedCount = if (nowLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
        dao.updatePost(post.copy(isLikedByMe = nowLiked, likesCount = updatedCount))
    }

    suspend fun reportPost(post: CommunityPostEntity, reason: String) {
        dao.updatePost(post.copy(isReported = true, reportReason = reason))
    }

    suspend fun deletePost(postId: Long) {
        dao.deleteCommentsForPost(postId)
        dao.deletePostById(postId)
    }

    suspend fun addComment(postId: Long, author: StudentProfileEntity, content: String) {
        dao.insertComment(
            PostCommentEntity(
                postId = postId,
                authorId = author.id,
                authorName = author.name,
                authorDepartment = author.department,
                content = content,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    // Lost & Found Actions
    suspend fun createLostFoundItem(
        type: String,
        title: String,
        description: String,
        category: String,
        dateString: String,
        location: String,
        imageUri: String?,
        reporter: StudentProfileEntity,
        contact: String
    ) {
        dao.insertLostFoundItem(
            LostFoundItemEntity(
                type = type,
                title = title,
                description = description,
                category = category,
                dateString = dateString,
                location = location,
                imageUri = imageUri,
                reporterId = reporter.id,
                reporterName = reporter.name,
                reporterContact = contact,
                isResolved = false,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markLostFoundResolved(item: LostFoundItemEntity, resolved: Boolean = true) {
        dao.updateLostFoundItem(item.copy(isResolved = resolved))
    }

    suspend fun deleteLostFoundItem(itemId: Long) {
        dao.deleteLostFoundItem(itemId)
    }

    // Help & Assistance Actions
    suspend fun createHelpRequest(
        requester: StudentProfileEntity,
        category: String,
        title: String,
        situation: String,
        urgency: String
    ) {
        dao.insertHelpRequest(
            HelpRequestEntity(
                requesterId = requester.id,
                requesterName = requester.name,
                requesterDepartment = requester.department,
                requesterSemester = requester.semester,
                category = category,
                title = title,
                situation = situation,
                urgency = urgency,
                status = "Pending",
                isDemoVerified = true,
                offersCount = 0,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun offerHelp(
        request: HelpRequestEntity,
        helper: StudentProfileEntity,
        message: String,
        contactInfo: String
    ) {
        dao.insertHelpOffer(
            HelpOfferEntity(
                requestId = request.id,
                helperId = helper.id,
                helperName = helper.name,
                helperDepartment = helper.department,
                message = message,
                contactInfo = contactInfo
            )
        )
        val nextStatus = if (request.status == "Resolved") "Resolved" else "Assistance Offered"
        dao.updateHelpRequest(
            request.copy(
                status = nextStatus,
                offersCount = request.offersCount + 1
            )
        )
    }

    suspend fun updateHelpRequestStatus(request: HelpRequestEntity, newStatus: String) {
        dao.updateHelpRequest(request.copy(status = newStatus))
    }

    suspend fun deleteHelpRequest(requestId: Long) {
        dao.deleteHelpRequest(requestId)
    }

    // Fundraising Actions
    suspend fun createCampaign(
        creator: StudentProfileEntity,
        category: String,
        title: String,
        description: String,
        beneficiaryStory: String,
        goalAmount: Double,
        deadlineDate: String
    ) {
        dao.insertCampaign(
            FundraisingCampaignEntity(
                creatorId = creator.id,
                creatorName = creator.name,
                creatorDepartment = creator.department,
                category = category,
                title = title,
                description = description,
                beneficiaryStory = beneficiaryStory,
                goalAmount = goalAmount,
                raisedAmount = 0.0,
                supportersCount = 0,
                deadlineDate = deadlineDate,
                isSimulatedVerified = true,
                isFeatured = false
            )
        )
    }

    suspend fun simulateContribution(
        campaign: FundraisingCampaignEntity,
        contributorName: String,
        amount: Double,
        note: String
    ) {
        dao.insertContribution(
            CampaignContributionEntity(
                campaignId = campaign.id,
                contributorName = contributorName,
                amount = amount,
                note = note.ifBlank { "Wishing strength and success from the student community!" }
            )
        )
        dao.updateCampaign(
            campaign.copy(
                raisedAmount = campaign.raisedAmount + amount,
                supportersCount = campaign.supportersCount + 1
            )
        )
    }

    // Study Material Actions
    suspend fun createStudyResource(
        uploader: StudentProfileEntity,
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
        dao.insertStudyResource(
            StudyResourceEntity(
                uploaderId = uploader.id,
                uploaderName = uploader.name,
                title = title,
                description = description,
                category = category,
                department = department,
                semester = semester,
                subject = subject,
                fileName = fileName,
                fileSizeLabel = fileSizeLabel,
                fileUri = fileUri,
                sampleContentPreview = sampleContentPreview,
                isFavorite = false,
                downloadsCount = 1
            )
        )
    }

    suspend fun toggleFavoriteResource(resource: StudyResourceEntity) {
        dao.updateStudyResource(resource.copy(isFavorite = !resource.isFavorite))
    }

    suspend fun incrementResourceDownload(resource: StudyResourceEntity) {
        dao.updateStudyResource(resource.copy(downloadsCount = resource.downloadsCount + 1))
    }

    suspend fun deleteStudyResource(resourceId: Long) {
        dao.deleteStudyResource(resourceId)
    }

    suspend fun markAnnouncementRead(announcement: AnnouncementEntity) {
        dao.updateAnnouncement(announcement.copy(isRead = true))
    }

    private suspend fun seedDemoData() {
        val defaultUser = StudentProfileEntity(
            id = CURRENT_USER_ID,
            name = "Student",
            department = "Computer Science",
            semester = "Semester 6",
            bio = "AWAAZ Student Member",
            avatarColorHex = 0xFFAC4B28,
            email = "student@university.edu",
            rollNumber = "ST-001"
        )
        dao.insertProfiles(listOf(defaultUser))
    }
}
