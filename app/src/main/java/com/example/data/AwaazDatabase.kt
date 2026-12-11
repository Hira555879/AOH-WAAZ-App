package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    UserAccountEntity::class,
    AwaazPostEntity::class,
    PostLikeEntity::class,
    PostBookmarkEntity::class,
    PostCommentEntity::class,
    BlockedUserEntity::class,
    UrgentMessageEntity::class,
    DailyReminderEntity::class,
    CustomShopEntity::class,
    CustomShopItemEntity::class,
    ShopOrderEntity::class,
  ],
  version = 6,
  exportSchema = false,
)
abstract class AwaazDatabase : RoomDatabase() {
  abstract fun awaazDao(): AwaazDao

  companion object {
    @Volatile
    private var INSTANCE: AwaazDatabase? = null

    fun getInstance(context: Context): AwaazDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AwaazDatabase::class.java,
          "awaaz_campus_db",
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
