package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

enum class PostAudience(
  val label: String,
  val shortLabel: String,
  val description: String,
) {
  PUBLIC("Public (Everyone)", "Public", "Visible to all AWAAZ members"),
  PRIVATE("Private (Only Me)", "Private", "Visible only to you"),
  VERIFIED_CAMPUS("Campus Members", "Campus", "Visible to signed-in campus members"),
}

enum class FeatureType(
  val label: String,
  val badge: String,
) {
  COMMUNITY("Community", "Community"),
  LOST_FOUND("Lost & Found", "Lost & Found"),
  NOTES("Study Notes", "Study Notes"),
  FUNDRAISING("Foundation", "Foundation"),
  HELP("Any Other Help", "Help"),
  STORY("Impact Story", "Admin Story"),
}

enum class IssueCategory(
  val label: String,
  val summary: String,
) {
  NONE("General Discussion", "Open campus update or peer discussion"),
  ACADEMIC_STUDY("Study & Exams", "Study techniques, deadlines, or lecture notes"),
  FINANCIAL_AID("Foundation & Aid", "Tuition support, meal help, or bursary grants"),
  LOST_FOUND("Lost & Found Item", "Missing ID cards, laptops, books, or keys"),
  CAMPUS_SAFETY("Urgent Safety & Respect", "Harassment, unsafe areas, or immediate escort"),
  HEALTH_MEDICAL("Health & Medical Care", "Clinic guidance, hydration, or care support"),
}

enum class HelpActionType {
  OPEN_URGENT_ADMIN,
  OPEN_SHOP,
  CREATE_HELP_POST,
  VIEW_SUPPORT_GUIDE,
}

data class HelpOption(
  val title: String,
  val subtitle: String,
  val actionLabel: String,
  val actionType: HelpActionType,
)

object IssueHelpCatalog {
  fun optionsFor(category: IssueCategory): List<HelpOption> = when (category) {
    IssueCategory.ACADEMIC_STUDY -> listOf(
      HelpOption(
        title = "Request or Share Study Notes",
        subtitle = "Exchange lecture summaries and past-paper guides in Study Notes.",
        actionLabel = "Post Note Request",
        actionType = HelpActionType.CREATE_HELP_POST,
      ),
      HelpOption(
        title = "Message Campus Admin Support",
        subtitle = "Need academic coordination or faculty help? Reach an admin directly.",
        actionLabel = "Message Admin",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
    )
    IssueCategory.FINANCIAL_AID -> listOf(
      HelpOption(
        title = "AWAAZ Foundation Aid Desk",
        subtitle = "Request confidential fee or textbook assistance (hidden ID option supported).",
        actionLabel = "Message Admin",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
      HelpOption(
        title = "Community Aid Request",
        subtitle = "Share verified student support needs in Foundation.",
        actionLabel = "Create Aid Post",
        actionType = HelpActionType.CREATE_HELP_POST,
      ),
    )
    IssueCategory.LOST_FOUND -> listOf(
      HelpOption(
        title = "Campus Lost & Found Desk",
        subtitle = "Check Student Affairs Security Desk near Main Gate Plaza.",
        actionLabel = "Desk Info",
        actionType = HelpActionType.VIEW_SUPPORT_GUIDE,
      ),
      HelpOption(
        title = "Report Lost or Found Item",
        subtitle = "Include building, time, and safe drop-off contact.",
        actionLabel = "Post Item",
        actionType = HelpActionType.CREATE_HELP_POST,
      ),
    )
    IssueCategory.CAMPUS_SAFETY -> listOf(
      HelpOption(
        title = "Urgent Admin Safety Alert",
        subtitle = "Send an immediate safety message directly to campus admins.",
        actionLabel = "Urgent Help",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
      HelpOption(
        title = "Safety Desk & Escort Info",
        subtitle = "Contact campus security patrol or request safe accompaniment.",
        actionLabel = "View Info",
        actionType = HelpActionType.VIEW_SUPPORT_GUIDE,
      ),
    )
    IssueCategory.HEALTH_MEDICAL -> listOf(
      HelpOption(
        title = "Open Local Shop Directory",
        subtitle = "Browse or add local shops for hydration, supplies, or daily essentials.",
        actionLabel = "Open Shop",
        actionType = HelpActionType.OPEN_SHOP,
      ),
      HelpOption(
        title = "Message Campus Admin Support",
        subtitle = "Get fast assistance from an admin if you feel unwell on campus.",
        actionLabel = "Urgent Help",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
    )
    IssueCategory.NONE -> listOf(
      HelpOption(
        title = "Peer & Admin Support",
        subtitle = "Ask the community or reach an admin directly anytime.",
        actionLabel = "Message Admin",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
    )
  }
}

enum class HomeSupportFocus(val title: String, val subtitle: String) {
  STUDY("Study", "Focused learning & exam techniques"),
  FAMILY("Family", "Balance & healthy conversations"),
}

data class GuidanceStepItem(
  val title: String,
  val detail: String,
)

object HomeGuidanceCatalog {
  val studyTechniques = listOf(
    GuidanceStepItem(
      title = "Pomodoro 25 / 5 Focus Cycles",
      detail = "Study with full focus for 25 minutes, then take a 5-minute away-from-screen break.",
    ),
    GuidanceStepItem(
      title = "Active Recall Over Re-Reading",
      detail = "Close your notes after each section and write or speak 3 key ideas from memory.",
    ),
    GuidanceStepItem(
      title = "Feynman Explain-Simply Method",
      detail = "Explain a difficult concept in plain words as if teaching a classmate.",
    ),
    GuidanceStepItem(
      title = "Spaced Repetition Review",
      detail = "Revisit new material after 1 day, 3 days, and 7 days instead of cramming overnight.",
    ),
  )

  val familyGuidance = listOf(
    GuidanceStepItem(
      title = "Quick Family Check-In Timing",
      detail = "Pick a quiet 15-minute window to call or talk with family when neither side is rushed.",
    ),
    GuidanceStepItem(
      title = "Clear Schedule Communication",
      detail = "Try: 'I care about talking with you — my exams are heavy right now, can we catch up at 8 PM?'",
    ),
    GuidanceStepItem(
      title = "Share Needs Clearly",
      detail = "State whether you want practical advice or simply someone to listen for a few minutes.",
    ),
    GuidanceStepItem(
      title = "Need Confidential Support?",
      detail = "Reach out in Any Other Help or send an urgent message to Admin with your identity hidden.",
    ),
  )
}

enum class ShopCategory(val label: String) {
  ALL("All"),
  FOOD("Food & Cafe"),
  BOOKS("Study & Print"),
  HEALTH("Care & Daily"),
  SERVICES("Services"),
  GENERAL("General"),
}

enum class OrderFulfillmentType(val label: String, val shortLabel: String) {
  PICKUP("Pick Up at Shop", "Shop Pickup"),
  DELIVERY("Shop Delivers to You", "Deliver to Me"),
}

fun formatShopPrice(amount: Double, currency: String): String {
  val cleanCurrency = currency.trim().ifEmpty { "OMR" }
  return if (cleanCurrency.equals("OMR", ignoreCase = true)) {
    String.format(Locale.US, "OMR %.3f", amount)
  } else if (amount % 1.0 == 0.0) {
    "$cleanCurrency ${amount.toInt()}"
  } else {
    String.format(Locale.US, "%s %.2f", cleanCurrency, amount)
  }
}

@Entity(tableName = "custom_shops")
data class CustomShopEntity(
  @PrimaryKey val id: String,
  val createdByUid: String,
  val name: String,
  val category: String = ShopCategory.GENERAL.name,
  val locationNote: String = "",
  val pickupMinutes: Int = 10,
  val deliveryMinutes: Int = 20,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_shop_items")
data class CustomShopItemEntity(
  @PrimaryKey val id: String,
  val shopId: String,
  val name: String,
  val description: String = "",
  val priceAmount: Double,
  val currency: String = "OMR",
  val priceLabel: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
  @PrimaryKey val uid: String,
  val displayName: String,
  val email: String,
  val authProvider: String = "EMAIL", // EMAIL or GOOGLE
  val age: Int? = null,
  val showAge: Boolean = false,
  val department: String = "Campus Student",
  val defaultAudience: String = PostAudience.PUBLIC.name,
  val isProfilePrivate: Boolean = false,
  val hideIdentityOnHelp: Boolean = false,
  val isOnline: Boolean = true,
  val isAvailableToHelp: Boolean = false,
  val isAdmin: Boolean = false,
  val isBlockedByAdmin: Boolean = false,
  val welcomeVoiceMuted: Boolean = false,
  val clickSoundEnabled: Boolean = true,
  val photoUri: String? = null,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "awaaz_posts")
data class AwaazPostEntity(
  @PrimaryKey val id: String,
  val authorUid: String,
  val authorName: String,
  val authorAge: Int? = null,
  val isIdentityHidden: Boolean = false,
  val isAdminImpactStory: Boolean = false,
  val featureType: String = FeatureType.COMMUNITY.name,
  val issueCategory: String = IssueCategory.NONE.name,
  val title: String,
  val body: String,
  val imageUri: String? = null,
  val audience: String = PostAudience.PUBLIC.name,
  val allowComments: Boolean = true,
  val likesCount: Int = 0,
  val locationLabel: String = "",
  val contactInfo: String = "",
  val targetAmount: String = "",
  val raisedAmount: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "post_likes",
  primaryKeys = ["postId", "userUid"],
)
data class PostLikeEntity(
  val postId: String,
  val userUid: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "post_bookmarks",
  primaryKeys = ["postId", "userUid"],
)
data class PostBookmarkEntity(
  val postId: String,
  val userUid: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "post_comments")
data class PostCommentEntity(
  @PrimaryKey val id: String,
  val postId: String,
  val authorUid: String,
  val authorName: String,
  val text: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "blocked_users",
  primaryKeys = ["blockerUid", "blockedUid"],
)
data class BlockedUserEntity(
  val blockerUid: String,
  val blockedUid: String,
  val blockedName: String,
  val reason: String = "Blocked for community safety",
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "urgent_messages")
data class UrgentMessageEntity(
  @PrimaryKey val id: String,
  val senderUid: String,
  val senderName: String,
  val isIdentityHidden: Boolean = false,
  val urgencyType: String = "Immediate Help",
  val messageText: String,
  val status: String = "PENDING", // PENDING or ACKNOWLEDGED
  val adminReply: String = "",
  val acknowledgedBy: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val acknowledgedAtMillis: Long? = null,
)

@Entity(tableName = "daily_reminders")
data class DailyReminderEntity(
  @PrimaryKey val id: String,
  val userUid: String,
  val title: String,
  val message: String,
  val hour: Int,
  val minute: Int,
  val isEnabled: Boolean = true,
  val lastCompletedDate: String = "",
)

@Entity(tableName = "shop_orders")
data class ShopOrderEntity(
  @PrimaryKey val id: String,
  val userUid: String,
  val shopId: String,
  val shopName: String,
  val itemsSummary: String,
  val totalLabel: String,
  val fulfillmentType: String = OrderFulfillmentType.DELIVERY.name,
  val deliveryLocation: String,
  val estimatedMinutes: Int,
  val status: String = "Confirmed",
  val createdAtMillis: Long = System.currentTimeMillis(),
)
