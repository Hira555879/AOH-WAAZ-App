package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AwaazPostEntity
import com.example.data.DailyReminderEntity
import com.example.data.FeatureType
import com.example.ui.AwaazUiState
import com.example.ui.components.NotebookLedgerBox
import com.example.ui.components.formatRelativeTime
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
  uiState: AwaazUiState,
  onOpenShop: () -> Unit,
  onOpenCommunity: (FeatureType?) -> Unit,
  onOpenCreatePost: (FeatureType) -> Unit,
  onOpenUrgentMessageSheet: () -> Unit,
  onOpenStory: (AwaazPostEntity) -> Unit,
  onOpenReminderSheet: (DailyReminderEntity?) -> Unit,
  onToggleReminder: (DailyReminderEntity) -> Unit,
  onCompleteReminderToday: (DailyReminderEntity) -> Unit,
  onDeleteReminder: (DailyReminderEntity) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val context = LocalContext.current

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) {
    onOpenReminderSheet(null)
  }

  fun requestNotificationAndOpenReminder() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        return
      }
    }
    onOpenReminderSheet(null)
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Original Hero Safe-Space Banner ("You are not alone" / "Urgent Help")
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.primaryDark,
        shadowElevation = 2.dp,
        modifier = Modifier
          .fillMaxWidth()
          .height(198.dp),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Image(
            painter = painterResource(id = R.drawable.img_hero_student),
            contentDescription = "Friendly student support",
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  0.0f to palette.primaryDark,
                  0.45f to palette.primary.copy(alpha = 0.94f),
                  0.68f to palette.primary.copy(alpha = 0.44f),
                  0.90f to Color.Transparent,
                  1.0f to Color.Transparent,
                ),
              ),
          )
          Column(
            modifier = Modifier
              .fillMaxHeight()
              .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "You are not alone",
                style = MaterialTheme.typography.headlineSmall.copy(
                  fontWeight = FontWeight.Black,
                  fontSize = 24.sp,
                ),
                color = Color.White,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "You're safe here.\nReach an admin directly anytime.",
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontWeight = FontWeight.Medium,
                  lineHeight = 20.sp,
                ),
                color = Color.White.copy(alpha = 0.92f),
              )
            }

            AwaazGlowSurface(
              onClick = onOpenUrgentMessageSheet,
              shape = RoundedCornerShape(50),
              color = Color.White,
              shadowElevation = 2.dp,
              modifier = Modifier
                .height(44.dp)
                .testTag("hero_talk_now_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Headphones,
                  contentDescription = null,
                  tint = palette.primaryDark,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Urgent Help",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = palette.primaryDark,
                )
              }
            }
          }
        }
      }
    }

    // 2. Custom Shop Directory Entry Card
    item {
      Surface(
        onClick = onOpenShop,
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.2.dp, palette.chipOutline),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("home_shop_card"),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(palette.softTint.copy(alpha = 0.72f))
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.Storefront, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
              Text("Shop Directory", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = palette.textSecondary)
          }
          HorizontalDivider(color = palette.chipOutline)
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val shopCount = uiState.shopsWithItems.size
            Text(
              text = if (shopCount == 0) {
                "Empty by default · Add shops, items & prices anytime"
              } else {
                "$shopCount custom ${if (shopCount == 1) "shop" else "shops"} saved in your directory"
              },
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = palette.primary,
            )
            Text(
              text = if (shopCount == 0) {
                "Open Shop to add any shop name, items, descriptions, and prices whenever needed."
              } else {
                "Browse your added shops, edit prices, or place pickup and delivery orders."
              },
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        }
      }
    }

    // 4. Stories of Help (Admin Impact Stories) in a Notebook Table Box
    item {
      NotebookLedgerBox(
        title = "Stories of Help",
        subtitle = "Admin stories showing how students are supported through AWAAZ",
        modifier = Modifier.testTag("home_stories_section"),
        trailing = if (uiState.activeAccount?.isAdmin == true) {
          {
            AwaazGlowSurface(
              onClick = { onOpenCreatePost(FeatureType.STORY) },
              shape = RoundedCornerShape(10.dp),
              color = palette.primary,
              modifier = Modifier.testTag("home_add_story_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Post Story", style = MaterialTheme.typography.labelSmall, color = Color.White)
              }
            }
          }
        } else {
          null
        },
      ) {
        if (uiState.adminStories.isEmpty()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
            Text(
              text = if (uiState.activeAccount?.isAdmin == true) {
                "Tap 'Post Story' above to share a real student impact story."
              } else {
                "Official admin impact stories showing real help outcomes will appear here."
              },
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        } else {
          uiState.adminStories.forEachIndexed { index, story ->
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenStory(story) }
                .padding(horizontal = 14.dp, vertical = 11.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = story.title,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = palette.textPrimary,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = formatRelativeTime(story.createdAtMillis),
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.textSecondary,
                )
              }
              Text(
                text = story.body,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (index < uiState.adminStories.lastIndex) {
              HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    // 5. Urgent Admin Help Desk Table Box
    item {
      NotebookLedgerBox(
        title = "Urgent Admin Help Desk",
        subtitle = "Send an urgent help message directly to campus admins (ID optional)",
        modifier = Modifier.testTag("home_urgent_help_card"),
        trailing = {
          AwaazGlowButton(
            onClick = onOpenUrgentMessageSheet,
            colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
            modifier = Modifier.height(38.dp),
          ) {
            Text("Send Urgent", color = Color.White, style = MaterialTheme.typography.labelSmall)
          }
        },
      ) {
        val recentUrgent = uiState.urgentMessages.firstOrNull()
        if (recentUrgent == null) {
          Text(
            text = "No active urgent messages. Tap 'Send Urgent' anytime if you need immediate admin assistance.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          )
        } else {
          val isAck = recentUrgent.status == "ACKNOWLEDGED"
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = if (isAck) Icons.Filled.CheckCircle else Icons.Filled.SupportAgent,
              contentDescription = null,
              tint = palette.primary,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = if (isAck) "Acknowledged by Admin · Being Handled" else "Sent to Admin · Pending Acknowledgement",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.primary,
              )
              Text(
                text = if (isAck && recentUrgent.adminReply.isNotBlank()) recentUrgent.adminReply else recentUrgent.messageText,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textPrimary,
              )
            }
          }
        }
      }
    }

    // 6. Daily Reminder Ledger Table Box
    item {
      val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
      NotebookLedgerBox(
        title = "Daily Reminder Ledger",
        subtitle = "Local daily alarms for check-ins, study breaks, and hydration",
        modifier = Modifier.testTag("home_daily_reminder_card"),
        trailing = {
          AwaazGlowButton(
            onClick = { requestNotificationAndOpenReminder() },
            colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
            modifier = Modifier
              .height(38.dp)
              .testTag("home_add_reminder_button"),
          ) {
            Icon(Icons.Filled.Alarm, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Set", color = Color.White, style = MaterialTheme.typography.labelSmall)
          }
        },
      ) {
        if (uiState.reminders.isEmpty()) {
          Text(
            text = "No daily reminders set yet. Tap Set to schedule a daily check-in.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          )
        } else {
          uiState.reminders.forEachIndexed { index, reminder ->
            val isDoneToday = reminder.lastCompletedDate == todayKey
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              IconButton(
                onClick = { onCompleteReminderToday(reminder) },
                modifier = Modifier.size(38.dp),
              ) {
                Icon(
                  imageVector = if (isDoneToday) Icons.Filled.CheckCircle else Icons.Filled.Check,
                  contentDescription = "Mark reminder done today",
                  tint = if (isDoneToday) palette.primary else palette.textSecondary,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = String.format(Locale.US, "%02d:%02d · %s", reminder.hour, reminder.minute, reminder.title),
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = palette.textPrimary,
                )
                Text(
                  text = if (isDoneToday) "Completed today · ${reminder.message}" else reminder.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = if (isDoneToday) palette.primary else palette.textSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Switch(checked = reminder.isEnabled, onCheckedChange = { onToggleReminder(reminder) })
              IconButton(onClick = { onDeleteReminder(reminder) }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete reminder", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
              }
            }
            if (index < uiState.reminders.lastIndex) {
              HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    // 6. Explore AWAAZ 2-Column Card Grid (Matches Reference Screenshot)
    item {
      val isDark = palette.isDark
      val shopTint = if (isDark) Color(0xFFC88A55) else Color(0xFFB36522)
      val lostFoundTint = Color(0xFF35B568)
      val foundationTint = if (isDark) Color(0xFFE6C08A) else Color(0xFFC07F24)
      val notesTint = if (isDark) Color(0xFF3B82F6) else Color(0xFF2563EB)
      val helpTint = Color(0xFF35B568)

      val cards = listOf(
        ExploreCardData(
          title = "Shop Directory",
          subtitle = "Add & browse shops, items & prices",
          icon = Icons.Filled.Storefront,
          iconTint = shopTint,
          testTag = "home_option_shop_directory",
          onClick = onOpenShop,
        ),
        ExploreCardData(
          title = "Lost & Found",
          subtitle = "Report lost or found items",
          icon = Icons.Filled.TravelExplore,
          iconTint = lostFoundTint,
          testTag = "home_option_lost_&_found",
          onClick = { onOpenCommunity(FeatureType.LOST_FOUND) },
        ),
        ExploreCardData(
          title = "Foundation",
          subtitle = "Community appeals & aid",
          icon = Icons.Filled.VolunteerActivism,
          iconTint = foundationTint,
          testTag = "home_option_foundation",
          onClick = { onOpenCommunity(FeatureType.FUNDRAISING) },
        ),
        ExploreCardData(
          title = "Study Notes",
          subtitle = "Share & read class notes",
          icon = Icons.Filled.Bookmark,
          iconTint = notesTint,
          testTag = "home_option_study_notes",
          onClick = { onOpenCommunity(FeatureType.NOTES) },
        ),
        ExploreCardData(
          title = "Any Other Help",
          subtitle = "Private help & helpers",
          icon = Icons.Filled.Handshake,
          iconTint = helpTint,
          testTag = "home_option_any_other_help",
          onClick = { onOpenCommunity(FeatureType.HELP) },
        ),
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("home_explore_options_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Community Support & Local Care",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
          color = palette.textPrimary,
          modifier = Modifier.padding(horizontal = 2.dp),
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ExploreGridCard(data = cards[0], modifier = Modifier.weight(1f).fillMaxHeight())
          ExploreGridCard(data = cards[1], modifier = Modifier.weight(1f).fillMaxHeight())
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ExploreGridCard(data = cards[2], modifier = Modifier.weight(1f).fillMaxHeight())
          ExploreGridCard(data = cards[3], modifier = Modifier.weight(1f).fillMaxHeight())
        }

        ExploreGridCard(data = cards[4], modifier = Modifier.fillMaxWidth())
      }
    }

    item { Spacer(modifier = Modifier.height(88.dp)) }
  }
}

private data class ExploreCardData(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val iconTint: Color,
  val testTag: String,
  val onClick: () -> Unit,
)

@Composable
private fun ExploreGridCard(
  data: ExploreCardData,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  AwaazGlowSurface(
    onClick = data.onClick,
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    modifier = modifier.testTag(data.testTag),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = data.icon,
        contentDescription = data.title,
        tint = data.iconTint,
        modifier = Modifier.size(22.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = data.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
          color = palette.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = data.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
