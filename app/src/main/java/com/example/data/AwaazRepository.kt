package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Real-data repository for AWAAZ.
 * Contains zero hardcoded dummy posts, fake users, or pre-populated shops.
 * Enforces audience privacy permissions, hidden-ID help anonymity, user/admin blocking, and urgent messaging.
 */
class AwaazRepository(
  private val dao: AwaazDao,
) {

  fun observeAllAccounts(): Flow<List<UserAccountEntity>> = dao.observeAllAccounts()

  fun observeAccount(uid: String): Flow<UserAccountEntity?> = dao.observeAccount(uid)

  fun observeLikedPostIds(userUid: String): Flow<List<String>> = dao.observeLikedPostIds(userUid)

  fun observeBookmarkedPostIds(userUid: String): Flow<List<String>> = dao.observeBookmarkedPostIds(userUid)

  fun observeBlockedUsers(blockerUid: String): Flow<List<BlockedUserEntity>> = dao.observeBlockedUsers(blockerUid)

  fun observeReminders(userUid: String): Flow<List<DailyReminderEntity>> = dao.observeReminders(userUid)

  fun observeAllCustomShops(): Flow<List<CustomShopEntity>> = dao.observeAllCustomShops()

  fun observeAllCustomShopItems(): Flow<List<CustomShopItemEntity>> = dao.observeAllCustomShopItems()

  fun observeOrders(userUid: String): Flow<List<ShopOrderEntity>> = dao.observeOrders(userUid)

  fun observeAllPosts(): Flow<List<AwaazPostEntity>> = dao.observeAllPosts()

  fun observeAllComments(): Flow<List<PostCommentEntity>> = dao.observeAllComments()

  fun observeAllUrgentMessages(): Flow<List<UrgentMessageEntity>> = dao.observeAllUrgentMessages()

  fun observeUrgentMessagesForSender(senderUid: String): Flow<List<UrgentMessageEntity>> =
    dao.observeUrgentMessagesForSender(senderUid)

  /**
   * Filters posts strictly by:
   * 1. Admin global blocks & personal blocks
   * 2. Audience permissions (PUBLIC, PRIVATE, VERIFIED_CAMPUS)
   */
  fun filterVisiblePosts(
    posts: List<AwaazPostEntity>,
    viewer: UserAccountEntity?,
    blockedUids: Set<String>,
    adminBlockedUids: Set<String> = emptySet(),
  ): List<AwaazPostEntity> {
    return posts.filter { post -> isPostVisibleTo(post, viewer, blockedUids, adminBlockedUids) }
  }

  fun isPostVisibleTo(
    post: AwaazPostEntity,
    viewer: UserAccountEntity?,
    blockedUids: Set<String>,
    adminBlockedUids: Set<String> = emptySet(),
  ): Boolean {
    if (post.authorUid in adminBlockedUids && viewer?.isAdmin != true) {
      return false
    }
    if (viewer != null && post.authorUid == viewer.uid) {
      return true
    }
    if (post.authorUid in blockedUids) {
      return false
    }
    if (viewer?.isAdmin == true && post.audience != PostAudience.PRIVATE.name) {
      return true
    }
    val audience = runCatching { PostAudience.valueOf(post.audience) }
      .getOrDefault(PostAudience.PUBLIC)

    return when (audience) {
      PostAudience.PUBLIC -> true
      PostAudience.PRIVATE -> false
      PostAudience.VERIFIED_CAMPUS -> viewer != null
    }
  }

  fun filterVisibleComments(
    comments: List<PostCommentEntity>,
    blockedUids: Set<String>,
    adminBlockedUids: Set<String> = emptySet(),
  ): List<PostCommentEntity> {
    return comments.filterNot { it.authorUid in blockedUids || it.authorUid in adminBlockedUids }
  }

  /**
   * Returns only currently online, non-blocked users whose profiles are not private
   * (or the active user themselves).
   */
  fun filterOnlineCommunityUsers(
    accounts: List<UserAccountEntity>,
    viewerUid: String?,
    blockedUids: Set<String>,
  ): List<UserAccountEntity> {
    return accounts.filter { account ->
      account.isOnline &&
        !account.isBlockedByAdmin &&
        account.uid !in blockedUids &&
        (!account.isProfilePrivate || account.uid == viewerUid)
    }
  }

  suspend fun registerOrLoginAccount(
    displayName: String,
    email: String,
    authProvider: String,
    age: Int? = null,
    department: String = "Campus Student",
    isAdmin: Boolean = false,
  ): UserAccountEntity {
    val cleanName = displayName.trim()
    val cleanEmail = email.trim().lowercase()
    val existing = dao.getAccountByEmail(cleanEmail)
    val shouldBeAdmin = isAdmin || cleanEmail.startsWith("admin@")
    val account = if (existing != null) {
      existing.copy(
        displayName = cleanName,
        authProvider = authProvider,
        age = age ?: existing.age,
        department = department.ifBlank { existing.department },
        isOnline = true,
        isAdmin = existing.isAdmin || shouldBeAdmin,
      )
    } else {
      UserAccountEntity(
        uid = "user_${UUID.randomUUID().toString().take(12)}",
        displayName = cleanName,
        email = cleanEmail,
        authProvider = authProvider,
        age = age,
        showAge = age != null,
        department = department.ifBlank { if (shouldBeAdmin) "Campus Admin" else "Campus Student" },
        isOnline = true,
        isAdmin = shouldBeAdmin,
      )
    }
    dao.upsertAccount(account)
    return account
  }

  suspend fun setAccountOnline(uid: String, isOnline: Boolean) {
    dao.setAccountOnline(uid, isOnline)
    if (!isOnline) {
      dao.setAvailableToHelp(uid, false)
    }
  }

  suspend fun setAvailableToHelp(uid: String, available: Boolean) {
    dao.setAvailableToHelp(uid, available)
  }

  suspend fun getAccountById(uid: String): UserAccountEntity? = dao.getAccountById(uid)

  suspend fun updateAccount(account: UserAccountEntity) {
    dao.upsertAccount(account)
  }

  suspend fun createPost(
    author: UserAccountEntity,
    featureType: FeatureType,
    issueCategory: IssueCategory,
    title: String,
    body: String,
    audience: PostAudience,
    hideIdentity: Boolean = false,
    isAdminImpactStory: Boolean = false,
    imageUri: String? = null,
    allowComments: Boolean = true,
    locationLabel: String = "",
    contactInfo: String = "",
    targetAmount: String = "",
  ): AwaazPostEntity {
    val isHidden = hideIdentity || (author.hideIdentityOnHelp && featureType == FeatureType.HELP)
    val effectiveAuthorName = if (isHidden) {
      "Campus Member (ID Hidden)"
    } else if (author.isProfilePrivate && featureType == FeatureType.HELP) {
      "Campus Member (Private)"
    } else {
      author.displayName
    }

    val post = AwaazPostEntity(
      id = "post_${UUID.randomUUID().toString().take(12)}",
      authorUid = author.uid,
      authorName = effectiveAuthorName,
      authorAge = if (author.showAge && !isHidden && !author.isProfilePrivate) author.age else null,
      isIdentityHidden = isHidden,
      isAdminImpactStory = isAdminImpactStory,
      featureType = featureType.name,
      issueCategory = issueCategory.name,
      title = title.trim(),
      body = body.trim(),
      imageUri = imageUri,
      audience = audience.name,
      allowComments = allowComments,
      likesCount = 0,
      locationLabel = locationLabel.trim(),
      contactInfo = contactInfo.trim(),
      targetAmount = targetAmount.trim(),
      createdAtMillis = System.currentTimeMillis(),
    )
    dao.insertPost(post)
    return post
  }

  suspend fun updatePostAudience(postId: String, authorUid: String, newAudience: PostAudience) {
    val existing = dao.getPostById(postId) ?: return
    if (existing.authorUid == authorUid) {
      dao.updatePost(existing.copy(audience = newAudience.name))
    }
  }

  suspend fun deletePost(postId: String, requester: UserAccountEntity) {
    if (requester.isAdmin) {
      dao.deletePostById(postId)
    } else {
      dao.deletePostOwnedBy(postId, requester.uid)
    }
  }

  suspend fun toggleLike(postId: String, userUid: String): Boolean = dao.toggleLike(postId, userUid)

  suspend fun toggleBookmark(postId: String, userUid: String): Boolean = dao.toggleBookmark(postId, userUid)

  suspend fun addComment(postId: String, author: UserAccountEntity, text: String) {
    val cleanText = text.trim()
    if (cleanText.isEmpty()) return
    val visibleName = if (author.hideIdentityOnHelp || author.isProfilePrivate) {
      "Campus Member (ID Hidden)"
    } else {
      author.displayName
    }
    dao.insertComment(
      PostCommentEntity(
        id = "cmt_${UUID.randomUUID().toString().take(12)}",
        postId = postId,
        authorUid = author.uid,
        authorName = visibleName,
        text = cleanText,
        createdAtMillis = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun blockUser(
    blocker: UserAccountEntity,
    blockedUid: String,
    blockedName: String,
    reason: String = "Blocked for community safety",
  ) {
    if (blocker.uid == blockedUid) return
    dao.blockUser(
      BlockedUserEntity(
        blockerUid = blocker.uid,
        blockedUid = blockedUid,
        blockedName = blockedName,
        reason = reason,
        createdAtMillis = System.currentTimeMillis(),
      ),
    )
    if (blocker.isAdmin) {
      dao.setAccountBlockedByAdmin(blockedUid, true)
    }
  }

  suspend fun unblockUser(blocker: UserAccountEntity, blockedUid: String) {
    dao.unblockUser(blocker.uid, blockedUid)
    if (blocker.isAdmin) {
      dao.setAccountBlockedByAdmin(blockedUid, false)
    }
  }

  // --- Urgent Messaging System (User -> Admin, Admin Acknowledge) ---

  suspend fun sendUrgentMessage(
    sender: UserAccountEntity,
    urgencyType: String,
    messageText: String,
    hideIdentity: Boolean,
  ): UrgentMessageEntity {
    val isHidden = hideIdentity || sender.hideIdentityOnHelp
    val msg = UrgentMessageEntity(
      id = "urg_${UUID.randomUUID().toString().take(10)}",
      senderUid = sender.uid,
      senderName = if (isHidden) "Campus Student (ID Hidden)" else sender.displayName,
      isIdentityHidden = isHidden,
      urgencyType = urgencyType,
      messageText = messageText.trim(),
      status = "PENDING",
      createdAtMillis = System.currentTimeMillis(),
    )
    dao.insertUrgentMessage(msg)
    return msg
  }

  suspend fun acknowledgeUrgentMessage(
    messageId: String,
    admin: UserAccountEntity,
    adminReply: String,
  ) {
    if (!admin.isAdmin) return
    val reply = adminReply.trim().ifEmpty {
      "Your urgent request is acknowledged and is being handled right now."
    }
    dao.acknowledgeUrgentMessage(
      id = messageId,
      adminName = admin.displayName,
      adminReply = reply,
      ackMillis = System.currentTimeMillis(),
    )
  }

  // --- Reminders ---

  suspend fun upsertReminder(reminder: DailyReminderEntity) = dao.upsertReminder(reminder)

  suspend fun getReminderById(id: String): DailyReminderEntity? = dao.getReminderById(id)

  suspend fun getRemindersSync(userUid: String): List<DailyReminderEntity> = dao.getRemindersSync(userUid)

  suspend fun deleteReminder(id: String, userUid: String) = dao.deleteReminder(id, userUid)

  // --- Custom Shops & Items ---

  suspend fun saveCustomShop(
    existingId: String? = null,
    createdByUid: String,
    name: String,
    category: ShopCategory,
    locationNote: String = "",
  ): CustomShopEntity {
    val shop = CustomShopEntity(
      id = existingId ?: "cshop_${UUID.randomUUID().toString().take(10)}",
      createdByUid = createdByUid,
      name = name.trim(),
      category = category.name,
      locationNote = locationNote.trim(),
      createdAtMillis = System.currentTimeMillis(),
    )
    dao.upsertCustomShop(shop)
    return shop
  }

  suspend fun deleteCustomShop(shopId: String) {
    dao.deleteItemsForShop(shopId)
    dao.deleteCustomShop(shopId)
  }

  suspend fun saveCustomShopItem(
    existingId: String? = null,
    shopId: String,
    name: String,
    description: String = "",
    priceAmount: Double,
    currency: String,
  ): CustomShopItemEntity {
    val cleanCurrency = currency.trim().ifEmpty { "OMR" }
    val item = CustomShopItemEntity(
      id = existingId ?: "citem_${UUID.randomUUID().toString().take(10)}",
      shopId = shopId,
      name = name.trim(),
      description = description.trim(),
      priceAmount = priceAmount,
      currency = cleanCurrency,
      priceLabel = formatShopPrice(priceAmount, cleanCurrency),
      createdAtMillis = System.currentTimeMillis(),
    )
    dao.upsertCustomShopItem(item)
    return item
  }

  suspend fun deleteCustomShopItem(itemId: String) {
    dao.deleteCustomShopItem(itemId)
  }

  // --- Shop Orders ---

  suspend fun placeShopOrder(
    userUid: String,
    shop: CustomShopEntity,
    itemsSummary: String,
    totalLabel: String,
    fulfillmentType: OrderFulfillmentType,
    deliveryLocation: String,
  ): ShopOrderEntity {
    val eta = if (fulfillmentType == OrderFulfillmentType.PICKUP) shop.pickupMinutes else shop.deliveryMinutes
    val pickupSpot = shop.locationNote.ifBlank { shop.name }
    val statusText = if (fulfillmentType == OrderFulfillmentType.PICKUP) {
      "Pickup Confirmed · Ready in $eta min at $pickupSpot"
    } else {
      "Campus Delivery Confirmed · Arriving in $eta min"
    }
    val order = ShopOrderEntity(
      id = "ord_${UUID.randomUUID().toString().take(10)}",
      userUid = userUid,
      shopId = shop.id,
      shopName = shop.name,
      itemsSummary = itemsSummary,
      totalLabel = totalLabel,
      fulfillmentType = fulfillmentType.name,
      deliveryLocation = if (fulfillmentType == OrderFulfillmentType.PICKUP) pickupSpot else deliveryLocation,
      estimatedMinutes = eta,
      status = statusText,
      createdAtMillis = System.currentTimeMillis(),
    )
    dao.insertOrder(order)
    return order
  }
}
