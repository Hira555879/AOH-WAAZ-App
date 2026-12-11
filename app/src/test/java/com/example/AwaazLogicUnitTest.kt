package com.example

import com.example.auth.AuthValidator
import com.example.data.AwaazDao
import com.example.data.AwaazPostEntity
import com.example.data.AwaazRepository
import com.example.data.BlockedUserEntity
import com.example.data.CustomShopEntity
import com.example.data.CustomShopItemEntity
import com.example.data.DailyReminderEntity
import com.example.data.FeatureType
import com.example.data.HomeGuidanceCatalog
import com.example.data.HomeSupportFocus
import com.example.data.IssueCategory
import com.example.data.IssueHelpCatalog
import com.example.data.OrderFulfillmentType
import com.example.data.PostAudience
import com.example.data.PostBookmarkEntity
import com.example.data.PostCommentEntity
import com.example.data.PostLikeEntity
import com.example.data.ShopCategory
import com.example.data.ShopOrderEntity
import com.example.data.UrgentMessageEntity
import com.example.data.UserAccountEntity
import com.example.data.formatShopPrice
import com.example.reminders.DailyReminderScheduler
import com.example.ui.AwaazVoiceGreeter
import com.example.ui.theme.AwaazThemePreset
import com.example.ui.theme.paletteFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

private class InMemoryAwaazDao : AwaazDao {
  private val accounts = MutableStateFlow<List<UserAccountEntity>>(emptyList())
  private val posts = MutableStateFlow<List<AwaazPostEntity>>(emptyList())
  private val likes = MutableStateFlow<List<PostLikeEntity>>(emptyList())
  private val bookmarks = MutableStateFlow<List<PostBookmarkEntity>>(emptyList())
  private val comments = MutableStateFlow<List<PostCommentEntity>>(emptyList())
  private val blocked = MutableStateFlow<List<BlockedUserEntity>>(emptyList())
  private val urgentMessages = MutableStateFlow<List<UrgentMessageEntity>>(emptyList())
  private val reminders = MutableStateFlow<List<DailyReminderEntity>>(emptyList())
  private val customShops = MutableStateFlow<List<CustomShopEntity>>(emptyList())
  private val customShopItems = MutableStateFlow<List<CustomShopItemEntity>>(emptyList())
  private val orders = MutableStateFlow<List<ShopOrderEntity>>(emptyList())

  override fun observeAllAccounts(): Flow<List<UserAccountEntity>> = accounts
  override fun observeAccount(uid: String): Flow<UserAccountEntity?> =
    accounts.map { list -> list.firstOrNull { it.uid == uid } }

  override suspend fun getAccountById(uid: String): UserAccountEntity? =
    accounts.value.firstOrNull { it.uid == uid }

  override suspend fun getAccountByEmail(email: String): UserAccountEntity? =
    accounts.value.firstOrNull { it.email.equals(email, ignoreCase = true) }

  override suspend fun upsertAccount(account: UserAccountEntity) {
    accounts.value = accounts.value.filterNot { it.uid == account.uid } + account
  }

  override suspend fun setAccountOnline(uid: String, isOnline: Boolean) {
    accounts.value = accounts.value.map {
      if (it.uid == uid) {
        it.copy(isOnline = isOnline, isAvailableToHelp = if (isOnline) it.isAvailableToHelp else false)
      } else {
        it
      }
    }
  }

  override suspend fun setAvailableToHelp(uid: String, available: Boolean) {
    accounts.value = accounts.value.map { if (it.uid == uid) it.copy(isAvailableToHelp = available) else it }
  }

  override suspend fun setAccountBlockedByAdmin(uid: String, blocked: Boolean) {
    accounts.value = accounts.value.map { if (it.uid == uid) it.copy(isBlockedByAdmin = blocked) else it }
  }

  override fun observeAllPosts(): Flow<List<AwaazPostEntity>> = posts
  override suspend fun getPostById(postId: String): AwaazPostEntity? =
    posts.value.firstOrNull { it.id == postId }

  override suspend fun insertPost(post: AwaazPostEntity) {
    posts.value = listOf(post) + posts.value.filterNot { it.id == post.id }
  }

  override suspend fun updatePost(post: AwaazPostEntity) {
    posts.value = posts.value.map { if (it.id == post.id) post else it }
  }

  override suspend fun deletePostById(postId: String) {
    posts.value = posts.value.filterNot { it.id == postId }
  }

  override suspend fun deletePostOwnedBy(postId: String, authorUid: String) {
    posts.value = posts.value.filterNot { it.id == postId && it.authorUid == authorUid }
  }

  override suspend fun updatePostLikesCount(postId: String, likesCount: Int) {
    posts.value = posts.value.map { if (it.id == postId) it.copy(likesCount = likesCount) else it }
  }

  override fun observeLikedPostIds(userUid: String): Flow<List<String>> =
    likes.map { list -> list.filter { it.userUid == userUid }.map { it.postId } }

  override suspend fun countLikesForPost(postId: String): Int =
    likes.value.count { it.postId == postId }

  override suspend fun isPostLikedByUser(postId: String, userUid: String): Boolean =
    likes.value.any { it.postId == postId && it.userUid == userUid }

  override suspend fun insertLike(like: PostLikeEntity) {
    if (!isPostLikedByUser(like.postId, like.userUid)) {
      likes.value = likes.value + like
    }
  }

  override suspend fun deleteLike(postId: String, userUid: String) {
    likes.value = likes.value.filterNot { it.postId == postId && it.userUid == userUid }
  }

  override fun observeBookmarkedPostIds(userUid: String): Flow<List<String>> =
    bookmarks.map { list -> list.filter { it.userUid == userUid }.map { it.postId } }

  override suspend fun isBookmarked(postId: String, userUid: String): Boolean =
    bookmarks.value.any { it.postId == postId && it.userUid == userUid }

  override suspend fun insertBookmark(bookmark: PostBookmarkEntity) {
    if (!isBookmarked(bookmark.postId, bookmark.userUid)) {
      bookmarks.value = bookmarks.value + bookmark
    }
  }

  override suspend fun deleteBookmark(postId: String, userUid: String) {
    bookmarks.value = bookmarks.value.filterNot { it.postId == postId && it.userUid == userUid }
  }

  override fun observeAllComments(): Flow<List<PostCommentEntity>> = comments

  override suspend fun insertComment(comment: PostCommentEntity) {
    comments.value = comments.value + comment
  }

  override fun observeBlockedUsers(blockerUid: String): Flow<List<BlockedUserEntity>> =
    blocked.map { list -> list.filter { it.blockerUid == blockerUid } }

  override suspend fun blockUser(entry: BlockedUserEntity) {
    blocked.value = blocked.value.filterNot {
      it.blockerUid == entry.blockerUid && it.blockedUid == entry.blockedUid
    } + entry
  }

  override suspend fun unblockUser(blockerUid: String, blockedUid: String) {
    blocked.value = blocked.value.filterNot {
      it.blockerUid == blockerUid && it.blockedUid == blockedUid
    }
  }

  override fun observeAllUrgentMessages(): Flow<List<UrgentMessageEntity>> = urgentMessages

  override fun observeUrgentMessagesForSender(senderUid: String): Flow<List<UrgentMessageEntity>> =
    urgentMessages.map { list -> list.filter { it.senderUid == senderUid } }

  override suspend fun insertUrgentMessage(message: UrgentMessageEntity) {
    urgentMessages.value = listOf(message) + urgentMessages.value
  }

  override suspend fun acknowledgeUrgentMessage(
    id: String,
    adminName: String,
    adminReply: String,
    ackMillis: Long,
  ) {
    urgentMessages.value = urgentMessages.value.map {
      if (it.id == id) {
        it.copy(
          status = "ACKNOWLEDGED",
          adminReply = adminReply,
          acknowledgedBy = adminName,
          acknowledgedAtMillis = ackMillis,
        )
      } else {
        it
      }
    }
  }

  override fun observeReminders(userUid: String): Flow<List<DailyReminderEntity>> =
    reminders.map { list -> list.filter { it.userUid == userUid } }

  override suspend fun getRemindersSync(userUid: String): List<DailyReminderEntity> =
    reminders.value.filter { it.userUid == userUid }

  override suspend fun getReminderById(id: String): DailyReminderEntity? =
    reminders.value.firstOrNull { it.id == id }

  override suspend fun upsertReminder(reminder: DailyReminderEntity) {
    reminders.value = reminders.value.filterNot { it.id == reminder.id } + reminder
  }

  override suspend fun deleteReminder(id: String, userUid: String) {
    reminders.value = reminders.value.filterNot { it.id == id && it.userUid == userUid }
  }

  override fun observeAllCustomShops(): Flow<List<CustomShopEntity>> = customShops

  override fun observeAllCustomShopItems(): Flow<List<CustomShopItemEntity>> = customShopItems

  override suspend fun upsertCustomShop(shop: CustomShopEntity) {
    customShops.value = listOf(shop) + customShops.value.filterNot { it.id == shop.id }
  }

  override suspend fun deleteCustomShop(shopId: String) {
    customShops.value = customShops.value.filterNot { it.id == shopId }
  }

  override suspend fun deleteItemsForShop(shopId: String) {
    customShopItems.value = customShopItems.value.filterNot { it.shopId == shopId }
  }

  override suspend fun upsertCustomShopItem(item: CustomShopItemEntity) {
    customShopItems.value = listOf(item) + customShopItems.value.filterNot { it.id == item.id }
  }

  override suspend fun deleteCustomShopItem(itemId: String) {
    customShopItems.value = customShopItems.value.filterNot { it.id == itemId }
  }

  override fun observeOrders(userUid: String): Flow<List<ShopOrderEntity>> =
    orders.map { list -> list.filter { it.userUid == userUid } }

  override suspend fun insertOrder(order: ShopOrderEntity) {
    orders.value = listOf(order) + orders.value
  }
}

class AwaazLogicUnitTest {

  private lateinit var repo: AwaazRepository

  @Before
  fun setUp() {
    repo = AwaazRepository(InMemoryAwaazDao())
  }

  @Test
  fun `fresh repository contains zero fake users or fake posts`() = runTest {
    assertTrue(repo.observeAllAccounts().first().isEmpty())
    assertTrue(repo.observeAllPosts().first().isEmpty())
    assertTrue(repo.observeAllComments().first().isEmpty())
    assertTrue(repo.observeAllUrgentMessages().first().isEmpty())
  }

  @Test
  fun `strings and metadata contain AWAAZ and zero beta text`() {
    val stringsFile = File("src/main/res/values/strings.xml")
    if (stringsFile.exists()) {
      val content = stringsFile.readText()
      assertTrue(content.contains(">AWAAZ<"))
      assertFalse(content.contains("beta", ignoreCase = true))
    }
    val metadataFile = File("../metadata.json")
    if (metadataFile.exists()) {
      val meta = metadataFile.readText()
      assertTrue(meta.contains("\"AWAAZ\""))
      assertFalse(meta.contains("beta", ignoreCase = true))
    }
  }

  @Test
  fun `email display name and age validators work correctly`() {
    assertTrue(AuthValidator.isValidDisplayName("Ayesha Khan"))
    assertFalse(AuthValidator.isValidDisplayName("A"))
    assertFalse(AuthValidator.isValidDisplayName("1234"))

    assertTrue(AuthValidator.isValidEmail("student@university.edu"))
    assertFalse(AuthValidator.isValidEmail("not-an-email"))
    assertFalse(AuthValidator.isValidEmail(""))

    assertEquals(21, AuthValidator.parseAgeOrNull("21"))
    assertNull(AuthValidator.parseAgeOrNull("10"))
  }

  @Test
  fun `welcome voice script dynamically greets any logged in user without hardcoding`() {
    assertEquals("Welcome, Ayesha.", AwaazVoiceGreeter.buildWelcomeScript("Ayesha"))
    assertEquals("Welcome, Ali Raza.", AwaazVoiceGreeter.buildWelcomeScript("Ali   Raza"))
    assertEquals("Welcome, Fatima.", AwaazVoiceGreeter.buildWelcomeScript("Fatima"))
    assertEquals("Welcome to AWAAZ.", AwaazVoiceGreeter.buildWelcomeScript(""))
    assertEquals("Welcome to AWAAZ.", AwaazVoiceGreeter.buildWelcomeScript(null))
  }

  @Test
  fun `private profile and online community filtering hide offline and private accounts`() = runTest {
    val ayesha = repo.registerOrLoginAccount("Ayesha", "ayesha@edu.om", "EMAIL")
    val fatima = repo.registerOrLoginAccount("Fatima", "fatima@edu.om", "EMAIL")
      .copy(isProfilePrivate = true)
      .also { repo.updateAccount(it) }
    val ali = repo.registerOrLoginAccount("Ali", "ali@edu.om", "EMAIL")
    repo.setAccountOnline(ali.uid, false)

    val allAccounts = repo.observeAllAccounts().first()
    val visibleToAyesha = repo.filterOnlineCommunityUsers(allAccounts, ayesha.uid, emptySet())
      .map { it.uid }.toSet()
    val visibleToFatima = repo.filterOnlineCommunityUsers(allAccounts, fatima.uid, emptySet())
      .map { it.uid }.toSet()

    assertEquals(setOf(ayesha.uid), visibleToAyesha)
    assertEquals(setOf(ayesha.uid, fatima.uid), visibleToFatima)
  }

  @Test
  fun `hidden identity help posts mask author identity and stay visible when public`() = runTest {
    val student = repo.registerOrLoginAccount("Zainab", "zainab@edu.om", "EMAIL", age = 20)
      .copy(showAge = true, hideIdentityOnHelp = true)
      .also { repo.updateAccount(it) }
    val viewer = repo.registerOrLoginAccount("Noor", "noor@edu.om", "EMAIL")

    val helpPost = repo.createPost(
      author = student,
      featureType = FeatureType.HELP,
      issueCategory = IssueCategory.ACADEMIC_STUDY,
      title = "Need exam study partner",
      body = "Looking for Calculus review group.",
      audience = PostAudience.PUBLIC,
      hideIdentity = true,
    )
    assertEquals("Campus Member (ID Hidden)", helpPost.authorName)
    assertTrue(helpPost.isIdentityHidden)
    assertNull(helpPost.authorAge)

    val notesPost = repo.createPost(
      author = viewer,
      featureType = FeatureType.NOTES,
      issueCategory = IssueCategory.ACADEMIC_STUDY,
      title = "CS Lecture Notes",
      body = "Sharing Week 4 summary PDF!",
      audience = PostAudience.PUBLIC,
    )
    assertEquals(FeatureType.NOTES.name, notesPost.featureType)
    assertEquals(2, repo.filterVisiblePosts(repo.observeAllPosts().first(), viewer, emptySet()).size)
  }

  @Test
  fun `urgent messaging notifies admin and admin acknowledgment marks handled`() = runTest {
    val student = repo.registerOrLoginAccount("Sara", "sara@edu.om", "EMAIL")
    val admin = repo.registerOrLoginAccount("Campus Admin", "admin@awaaz.edu", "EMAIL", isAdmin = true)

    val urgent = repo.sendUrgentMessage(
      sender = student,
      urgencyType = "Campus Safety",
      messageText = "Need support near East Gate",
      hideIdentity = true,
    )
    assertEquals("PENDING", urgent.status)
    assertEquals("Campus Student (ID Hidden)", urgent.senderName)
    assertEquals(1, repo.observeAllUrgentMessages().first().size)

    repo.acknowledgeUrgentMessage(
      messageId = urgent.id,
      admin = admin,
      adminReply = "On the way and handling your request right now.",
    )
    val updated = repo.observeUrgentMessagesForSender(student.uid).first().first()
    assertEquals("ACKNOWLEDGED", updated.status)
    assertEquals("Campus Admin", updated.acknowledgedBy)
    assertTrue(updated.adminReply.contains("handling your request"))
  }

  @Test
  fun `admin block globally hides harassing user posts and allows post removal`() = runTest {
    val admin = repo.registerOrLoginAccount("Admin", "admin@edu.om", "EMAIL", isAdmin = true)
    val student = repo.registerOrLoginAccount("Raza", "raza@edu.om", "EMAIL")
    val troll = repo.registerOrLoginAccount("Harasser", "troll@edu.om", "EMAIL")

    val badPost = repo.createPost(
      author = troll,
      featureType = FeatureType.COMMUNITY,
      issueCategory = IssueCategory.NONE,
      title = "Harassing post",
      body = "Inappropriate message",
      audience = PostAudience.PUBLIC,
    )

    repo.blockUser(admin, troll.uid, troll.displayName)
    val accounts = repo.observeAllAccounts().first()
    val adminBlockedUids = accounts.filter { it.isBlockedByAdmin }.map { it.uid }.toSet()
    assertTrue(troll.uid in adminBlockedUids)
    assertTrue(
      repo.filterVisiblePosts(repo.observeAllPosts().first(), student, emptySet(), adminBlockedUids).isEmpty(),
    )

    repo.deletePost(badPost.id, admin)
    assertTrue(repo.observeAllPosts().first().isEmpty())
  }

  @Test
  fun `like and unlike toggles count accurately`() = runTest {
    val user = repo.registerOrLoginAccount("Zain", "zain@edu.om", "EMAIL")
    val story = repo.createPost(
      author = user,
      featureType = FeatureType.STORY,
      issueCategory = IssueCategory.NONE,
      title = "Student Aided With Books",
      body = "Foundation desk funded 4 lab manuals.",
      audience = PostAudience.PUBLIC,
      isAdminImpactStory = true,
    )

    assertTrue(repo.toggleLike(story.id, user.uid))
    assertEquals(1, repo.observeAllPosts().first().first().likesCount)

    assertFalse(repo.toggleLike(story.id, user.uid))
    assertEquals(0, repo.observeAllPosts().first().first().likesCount)
  }

  @Test
  fun `daily reminder scheduling computes future trigger and persists reminder`() = runTest {
    val user = repo.registerOrLoginAccount("Sara", "sara@edu.om", "EMAIL")
    val reminder = DailyReminderEntity(
      id = "rem_1",
      userUid = user.uid,
      title = "Hydration & Calm",
      message = "Drink water and breathe slowly.",
      hour = 10,
      minute = 30,
      isEnabled = true,
    )
    repo.upsertReminder(reminder)
    assertEquals(1, repo.getRemindersSync(user.uid).size)

    val now = 1_700_000_000_000L
    val nextTrigger = DailyReminderScheduler.computeNextTriggerMillis(10, 30, now)
    assertTrue(nextTrigger > now)
  }

  @Test
  fun `custom shops start empty, allow adding shops and items with prices, and support pickup or delivery`() = runTest {
    val user = repo.registerOrLoginAccount("Omar", "omar@edu.om", "EMAIL")
    assertTrue(repo.observeAllCustomShops().first().isEmpty())
    assertTrue(repo.observeAllCustomShopItems().first().isEmpty())

    val shop = repo.saveCustomShop(
      createdByUid = user.uid,
      name = "Campus Book Corner",
      category = ShopCategory.BOOKS,
      locationNote = "Engineering Block B",
    )
    val item = repo.saveCustomShopItem(
      shopId = shop.id,
      name = "Lab Notebook",
      description = "120 pages spiral notebook",
      priceAmount = 1.250,
      currency = "OMR",
    )
    assertEquals("OMR 1.250", item.priceLabel)
    assertEquals("USD 15", formatShopPrice(15.0, "USD"))
    assertEquals(1, repo.observeAllCustomShops().first().size)
    assertEquals(1, repo.observeAllCustomShopItems().first().size)

    val pickupOrder = repo.placeShopOrder(
      userUid = user.uid,
      shop = shop,
      itemsSummary = "1x ${item.name}",
      totalLabel = "OMR 1.250",
      fulfillmentType = OrderFulfillmentType.PICKUP,
      deliveryLocation = "",
    )
    assertEquals(OrderFulfillmentType.PICKUP.name, pickupOrder.fulfillmentType)
    assertTrue(pickupOrder.status.contains("Pickup Confirmed"))

    val deliveryOrder = repo.placeShopOrder(
      userUid = user.uid,
      shop = shop,
      itemsSummary = "2x ${item.name}",
      totalLabel = "OMR 2.500",
      fulfillmentType = OrderFulfillmentType.DELIVERY,
      deliveryLocation = "Library North Entrance",
    )
    assertEquals(OrderFulfillmentType.DELIVERY.name, deliveryOrder.fulfillmentType)
    assertEquals(2, repo.observeOrders(user.uid).first().size)

    repo.deleteCustomShop(shop.id)
    assertTrue(repo.observeAllCustomShops().first().isEmpty())
    assertTrue(repo.observeAllCustomShopItems().first().isEmpty())
  }

  @Test
  fun `home guidance catalogs, help catalog, and light-dark palettes are complete without stress or thank you wall`() {
    assertEquals(listOf(HomeSupportFocus.STUDY, HomeSupportFocus.FAMILY), HomeSupportFocus.entries)
    assertTrue(HomeGuidanceCatalog.studyTechniques.isNotEmpty())
    assertTrue(HomeGuidanceCatalog.familyGuidance.isNotEmpty())
    assertFalse(FeatureType.entries.any { it.name.contains("THANK_YOU", ignoreCase = true) })

    assertEquals(
      listOf(com.example.ui.theme.ThemeAppearanceMode.LIGHT, com.example.ui.theme.ThemeAppearanceMode.DARK),
      com.example.ui.theme.ThemeAppearanceMode.entries,
    )

    IssueCategory.entries.forEach { cat ->
      assertTrue(IssueHelpCatalog.optionsFor(cat).isNotEmpty())
    }
    AwaazThemePreset.entries.forEach { preset ->
      assertFalse(paletteFor(preset, isDark = false).isDark)
      assertTrue(paletteFor(preset, isDark = true).isDark)
    }
  }

  @Test
  fun `live i can help toggle turns on and off and resets when user goes offline`() = runTest {
    val helper = repo.registerOrLoginAccount("Hina", "hina@edu.om", "EMAIL")
    assertFalse(helper.isAvailableToHelp)

    repo.setAvailableToHelp(helper.uid, true)
    assertTrue(repo.observeAccount(helper.uid).first()?.isAvailableToHelp == true)

    repo.setAvailableToHelp(helper.uid, false)
    assertFalse(repo.observeAccount(helper.uid).first()?.isAvailableToHelp == true)

    repo.setAvailableToHelp(helper.uid, true)
    assertTrue(repo.observeAccount(helper.uid).first()?.isAvailableToHelp == true)

    repo.setAccountOnline(helper.uid, false)
    val afterOffline = repo.observeAccount(helper.uid).first()
    assertFalse(afterOffline?.isOnline == true)
    assertFalse(afterOffline?.isAvailableToHelp == true)
  }
}
