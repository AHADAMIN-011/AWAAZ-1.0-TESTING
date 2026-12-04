package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

const val CURRENT_USER_ID = "student_current"

@Entity(tableName = "student_profiles")
data class StudentProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val department: String,
    val semester: String,
    val bio: String,
    val avatarColorHex: Long,
    val avatarUri: String? = null,
    val email: String,
    val rollNumber: String
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorId: String,
    val authorName: String,
    val authorDepartment: String,
    val authorSemester: String,
    val category: String,
    val title: String,
    val content: String,
    val imageUri: String? = null,
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val isReported: Boolean = false,
    val reportReason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "post_comments")
data class PostCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val authorId: String,
    val authorName: String,
    val authorDepartment: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lost_found_items")
data class LostFoundItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "LOST" or "FOUND"
    val title: String,
    val description: String,
    val category: String,
    val dateString: String,
    val location: String,
    val imageUri: String? = null,
    val reporterId: String,
    val reporterName: String,
    val reporterContact: String,
    val isResolved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "help_requests")
data class HelpRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requesterId: String,
    val requesterName: String,
    val requesterDepartment: String,
    val requesterSemester: String,
    val category: String,
    val title: String,
    val situation: String,
    val urgency: String, // "Standard", "High", "Urgent"
    val status: String, // "Pending", "Under Review", "Approved", "Assistance Offered", "Resolved"
    val isDemoVerified: Boolean = true,
    val offersCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "help_offers")
data class HelpOfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val helperId: String,
    val helperName: String,
    val helperDepartment: String,
    val message: String,
    val contactInfo: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "fundraising_campaigns")
data class FundraisingCampaignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val creatorId: String,
    val creatorName: String,
    val creatorDepartment: String,
    val category: String,
    val title: String,
    val description: String,
    val beneficiaryStory: String,
    val goalAmount: Double,
    val raisedAmount: Double,
    val supportersCount: Int,
    val deadlineDate: String,
    val isSimulatedVerified: Boolean = true,
    val isFeatured: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaign_contributions")
data class CampaignContributionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val campaignId: Long,
    val contributorName: String,
    val amount: Double,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_resources")
data class StudyResourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uploaderId: String,
    val uploaderName: String,
    val title: String,
    val description: String,
    val category: String, // Lecture Notes, Books, Past Papers, Assignments, Study Guides, Other Resources
    val department: String,
    val semester: String,
    val subject: String,
    val fileName: String,
    val fileSizeLabel: String,
    val fileUri: String? = null,
    val sampleContentPreview: String,
    val isFavorite: Boolean = false,
    val downloadsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "university_announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val category: String,
    val dateLabel: String,
    val isRead: Boolean = false
)
