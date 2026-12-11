package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AwaazDao {
  // --- User Accounts ---
  @Query("SELECT * FROM user_accounts ORDER BY createdAtMillis DESC")
  fun observeAllAccounts(): Flow<List<UserAccountEntity>>

  @Query("SELECT * FROM user_accounts WHERE uid = :uid LIMIT 1")
  fun observeAccount(uid: String): Flow<UserAccountEntity?>

  @Query("SELECT * FROM user_accounts WHERE uid = :uid LIMIT 1")
  suspend fun getAccountById(uid: String): UserAccountEntity?

  @Query("SELECT * FROM user_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
  suspend fun getAccountByEmail(email: String): UserAccountEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAccount(account: UserAccountEntity)

  @Query("UPDATE user_accounts SET isOnline = :isOnline WHERE uid = :uid")
  suspend fun setAccountOnline(uid: String, isOnline: Boolean)

  @Query("UPDATE user_accounts SET isAvailableToHelp = :available WHERE uid = :uid")
  suspend fun setAvailableToHelp(uid: String, available: Boolean)

  @Query("UPDATE user_accounts SET isBlockedByAdmin = :blocked WHERE uid = :uid")
  suspend fun setAccountBlockedByAdmin(uid: String, blocked: Boolean)

  // --- Posts ---
  @Query("SELECT * FROM awaaz_posts ORDER BY createdAtMillis DESC")
  fun observeAllPosts(): Flow<List<AwaazPostEntity>>

  @Query("SELECT * FROM awaaz_posts WHERE id = :postId LIMIT 1")
  suspend fun getPostById(postId: String): AwaazPostEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPost(post: AwaazPostEntity)

  @Update
  suspend fun updatePost(post: AwaazPostEntity)

  @Query("DELETE FROM awaaz_posts WHERE id = :postId")
  suspend fun deletePostById(postId: String)

  @Query("DELETE FROM awaaz_posts WHERE id = :postId AND authorUid = :authorUid")
  suspend fun deletePostOwnedBy(postId: String, authorUid: String)

  @Query("UPDATE awaaz_posts SET likesCount = :likesCount WHERE id = :postId")
  suspend fun updatePostLikesCount(postId: String, likesCount: Int)

  // --- Likes ---
  @Query("SELECT postId FROM post_likes WHERE userUid = :userUid")
  fun observeLikedPostIds(userUid: String): Flow<List<String>>

  @Query("SELECT COUNT(*) FROM post_likes WHERE postId = :postId")
  suspend fun countLikesForPost(postId: String): Int

  @Query("SELECT EXISTS(SELECT 1 FROM post_likes WHERE postId = :postId AND userUid = :userUid)")
  suspend fun isPostLikedByUser(postId: String, userUid: String): Boolean

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertLike(like: PostLikeEntity)

  @Query("DELETE FROM post_likes WHERE postId = :postId AND userUid = :userUid")
  suspend fun deleteLike(postId: String, userUid: String)

  @Transaction
  suspend fun toggleLike(postId: String, userUid: String): Boolean {
    val alreadyLiked = isPostLikedByUser(postId, userUid)
    if (alreadyLiked) {
      deleteLike(postId, userUid)
    } else {
      insertLike(PostLikeEntity(postId = postId, userUid = userUid))
    }
    val updatedCount = countLikesForPost(postId)
    updatePostLikesCount(postId, updatedCount)
    return !alreadyLiked
  }

  // --- Bookmarks ---
  @Query("SELECT postId FROM post_bookmarks WHERE userUid = :userUid")
  fun observeBookmarkedPostIds(userUid: String): Flow<List<String>>

  @Query("SELECT EXISTS(SELECT 1 FROM post_bookmarks WHERE postId = :postId AND userUid = :userUid)")
  suspend fun isBookmarked(postId: String, userUid: String): Boolean

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertBookmark(bookmark: PostBookmarkEntity)

  @Query("DELETE FROM post_bookmarks WHERE postId = :postId AND userUid = :userUid")
  suspend fun deleteBookmark(postId: String, userUid: String)

  @Transaction
  suspend fun toggleBookmark(postId: String, userUid: String): Boolean {
    val exists = isBookmarked(postId, userUid)
    if (exists) deleteBookmark(postId, userUid)
    else insertBookmark(PostBookmarkEntity(postId = postId, userUid = userUid))
    return !exists
  }

  // --- Comments ---
  @Query("SELECT * FROM post_comments ORDER BY createdAtMillis ASC")
  fun observeAllComments(): Flow<List<PostCommentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComment(comment: PostCommentEntity)

  // --- Blocked Users ---
  @Query("SELECT * FROM blocked_users WHERE blockerUid = :blockerUid ORDER BY createdAtMillis DESC")
  fun observeBlockedUsers(blockerUid: String): Flow<List<BlockedUserEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun blockUser(entry: BlockedUserEntity)

  @Query("DELETE FROM blocked_users WHERE blockerUid = :blockerUid AND blockedUid = :blockedUid")
  suspend fun unblockUser(blockerUid: String, blockedUid: String)

  // --- Urgent Admin Messages ---
  @Query("SELECT * FROM urgent_messages ORDER BY createdAtMillis DESC")
  fun observeAllUrgentMessages(): Flow<List<UrgentMessageEntity>>

  @Query("SELECT * FROM urgent_messages WHERE senderUid = :senderUid ORDER BY createdAtMillis DESC")
  fun observeUrgentMessagesForSender(senderUid: String): Flow<List<UrgentMessageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUrgentMessage(message: UrgentMessageEntity)

  @Query(
    "UPDATE urgent_messages SET status = 'ACKNOWLEDGED', adminReply = :adminReply, acknowledgedBy = :adminName, acknowledgedAtMillis = :ackMillis WHERE id = :id",
  )
  suspend fun acknowledgeUrgentMessage(
    id: String,
    adminName: String,
    adminReply: String,
    ackMillis: Long,
  )

  // --- Daily Reminders ---
  @Query("SELECT * FROM daily_reminders WHERE userUid = :userUid ORDER BY hour ASC, minute ASC")
  fun observeReminders(userUid: String): Flow<List<DailyReminderEntity>>

  @Query("SELECT * FROM daily_reminders WHERE userUid = :userUid")
  suspend fun getRemindersSync(userUid: String): List<DailyReminderEntity>

  @Query("SELECT * FROM daily_reminders WHERE id = :id LIMIT 1")
  suspend fun getReminderById(id: String): DailyReminderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertReminder(reminder: DailyReminderEntity)

  @Query("DELETE FROM daily_reminders WHERE id = :id AND userUid = :userUid")
  suspend fun deleteReminder(id: String, userUid: String)

  // --- Custom Shops & Items ---
  @Query("SELECT * FROM custom_shops ORDER BY createdAtMillis DESC")
  fun observeAllCustomShops(): Flow<List<CustomShopEntity>>

  @Query("SELECT * FROM custom_shop_items ORDER BY createdAtMillis DESC")
  fun observeAllCustomShopItems(): Flow<List<CustomShopItemEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCustomShop(shop: CustomShopEntity)

  @Query("DELETE FROM custom_shops WHERE id = :shopId")
  suspend fun deleteCustomShop(shopId: String)

  @Query("DELETE FROM custom_shop_items WHERE shopId = :shopId")
  suspend fun deleteItemsForShop(shopId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCustomShopItem(item: CustomShopItemEntity)

  @Query("DELETE FROM custom_shop_items WHERE id = :itemId")
  suspend fun deleteCustomShopItem(itemId: String)

  // --- Shop Orders ---
  @Query("SELECT * FROM shop_orders WHERE userUid = :userUid ORDER BY createdAtMillis DESC")
  fun observeOrders(userUid: String): Flow<List<ShopOrderEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: ShopOrderEntity)
}
