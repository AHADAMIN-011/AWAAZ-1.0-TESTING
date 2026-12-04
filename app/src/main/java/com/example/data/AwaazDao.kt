package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AwaazDao {

    // Student Profiles
    @Query("SELECT * FROM student_profiles")
    fun getAllProfiles(): Flow<List<StudentProfileEntity>>

    @Query("SELECT * FROM student_profiles WHERE id = :id LIMIT 1")
    fun getProfileById(id: String): Flow<StudentProfileEntity?>

    @Query("SELECT COUNT(*) FROM student_profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<StudentProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)

    // Community Posts & Comments
    @Query("SELECT * FROM community_posts ORDER BY createdAt DESC")
    fun getAllPosts(): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPostEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<CommunityPostEntity>)

    @Update
    suspend fun updatePost(post: CommunityPostEntity)

    @Query("DELETE FROM community_posts WHERE id = :postId")
    suspend fun deletePostById(postId: Long)

    @Query("SELECT * FROM post_comments ORDER BY createdAt ASC")
    fun getAllComments(): Flow<List<PostCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: PostCommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<PostCommentEntity>)

    @Query("DELETE FROM post_comments WHERE postId = :postId")
    suspend fun deleteCommentsForPost(postId: Long)

    // Lost & Found
    @Query("SELECT * FROM lost_found_items ORDER BY isResolved ASC, createdAt DESC")
    fun getAllLostFoundItems(): Flow<List<LostFoundItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLostFoundItem(item: LostFoundItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLostFoundItems(items: List<LostFoundItemEntity>)

    @Update
    suspend fun updateLostFoundItem(item: LostFoundItemEntity)

    @Query("DELETE FROM lost_found_items WHERE id = :itemId")
    suspend fun deleteLostFoundItem(itemId: Long)

    // Help & Assistance
    @Query("SELECT * FROM help_requests ORDER BY createdAt DESC")
    fun getAllHelpRequests(): Flow<List<HelpRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHelpRequest(request: HelpRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHelpRequests(requests: List<HelpRequestEntity>)

    @Update
    suspend fun updateHelpRequest(request: HelpRequestEntity)

    @Query("DELETE FROM help_requests WHERE id = :requestId")
    suspend fun deleteHelpRequest(requestId: Long)

    @Query("SELECT * FROM help_offers ORDER BY createdAt DESC")
    fun getAllHelpOffers(): Flow<List<HelpOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHelpOffer(offer: HelpOfferEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHelpOffers(offers: List<HelpOfferEntity>)

    // Fundraising & Community Support
    @Query("SELECT * FROM fundraising_campaigns ORDER BY isFeatured DESC, createdAt DESC")
    fun getAllCampaigns(): Flow<List<FundraisingCampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: FundraisingCampaignEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(campaigns: List<FundraisingCampaignEntity>)

    @Update
    suspend fun updateCampaign(campaign: FundraisingCampaignEntity)

    @Query("SELECT * FROM campaign_contributions ORDER BY createdAt DESC")
    fun getAllContributions(): Flow<List<CampaignContributionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: CampaignContributionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContributions(contributions: List<CampaignContributionEntity>)

    // Study Materials
    @Query("SELECT * FROM study_resources ORDER BY createdAt DESC")
    fun getAllStudyResources(): Flow<List<StudyResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyResource(resource: StudyResourceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyResources(resources: List<StudyResourceEntity>)

    @Update
    suspend fun updateStudyResource(resource: StudyResourceEntity)

    @Query("DELETE FROM study_resources WHERE id = :resourceId")
    suspend fun deleteStudyResource(resourceId: Long)

    // Announcements
    @Query("SELECT * FROM university_announcements ORDER BY id ASC")
    fun getAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(announcements: List<AnnouncementEntity>)

    @Update
    suspend fun updateAnnouncement(announcement: AnnouncementEntity)

    // Clear all tables for Reset Demo Data
    @Query("DELETE FROM student_profiles")
    suspend fun clearProfiles()

    @Query("DELETE FROM community_posts")
    suspend fun clearPosts()

    @Query("DELETE FROM post_comments")
    suspend fun clearComments()

    @Query("DELETE FROM lost_found_items")
    suspend fun clearLostFound()

    @Query("DELETE FROM help_requests")
    suspend fun clearHelpRequests()

    @Query("DELETE FROM help_offers")
    suspend fun clearHelpOffers()

    @Query("DELETE FROM fundraising_campaigns")
    suspend fun clearCampaigns()

    @Query("DELETE FROM campaign_contributions")
    suspend fun clearContributions()

    @Query("DELETE FROM study_resources")
    suspend fun clearStudyResources()

    @Query("DELETE FROM university_announcements")
    suspend fun clearAnnouncements()
}
