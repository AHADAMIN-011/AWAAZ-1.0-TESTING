package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        CommunityPostEntity::class,
        PostCommentEntity::class,
        LostFoundItemEntity::class,
        HelpRequestEntity::class,
        HelpOfferEntity::class,
        FundraisingCampaignEntity::class,
        CampaignContributionEntity::class,
        StudyResourceEntity::class,
        AnnouncementEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AwaazDatabase : RoomDatabase() {
    abstract fun awaazDao(): AwaazDao

    companion object {
        @Volatile
        private var INSTANCE: AwaazDatabase? = null

        fun getInstance(context: Context): AwaazDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AwaazDatabase::class.java,
                    "awaaz_offline_v1.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
