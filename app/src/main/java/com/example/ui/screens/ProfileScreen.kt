package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AwaazPostEntity
import com.example.data.HomeGuidanceCatalog
import com.example.data.PostAudience
import com.example.ui.AwaazUiState
import com.example.ui.components.formatRelativeTime
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.effects.LocalAwaazSound
import com.example.ui.theme.LocalAwaazPalette
import com.example.ui.theme.ThemeAppearanceMode

@Composable
fun ProfileScreen(
  uiState: AwaazUiState,
  onSaveProfile: (
    displayName: String,
    department: String,
    ageInput: String,
    showAge: Boolean,
    isProfilePrivate: Boolean,
    hideIdentityOnHelp: Boolean,
    defaultAudience: PostAudience,
  ) -> Unit,
  onUpdatePhotoAndName: (displayName: String, photoUriOrNull: String?) -> Boolean,
  onUpdateProfilePhotoOnly: (pickedPhotoUri: String) -> Unit,
  onTogglePrivateProfileNow: () -> Unit,
  onToggleHideIdOnHelpNow: () -> Unit,
  onAcknowledgeUrgentMessage: (messageId: String, reply: String) -> Unit,
  onOpenUrgentMessageSheet: () -> Unit,
  onOpenAdminStoryComposer: () -> Unit,
  onOpenShopTab: () -> Unit,
  onOpenCommunityTab: () -> Unit,
  onReplayWelcomeVoice: () -> Unit,
  onToggleWelcomeMute: () -> Unit,
  onToggleClickSound: () -> Unit,
  onSetAppearanceMode: (ThemeAppearanceMode) -> Unit,
  onSwitchAccount: (String) -> Unit,
  onLogout: () -> Unit,
  onUnblockUser: (String) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onDeletePost: (String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val soundManager = LocalAwaazSound.current
  val account = uiState.activeAccount ?: return
  val isDark = uiState.appearanceMode == ThemeAppearanceMode.DARK

  var showEditPhotoNameSheet by remember { mutableStateOf(false) }
  var showStoriesPrivacySheet by remember { mutableStateOf(false) }
  var showPersonalGuidanceSheet by remember { mutableStateOf(false) }
  var showBlockedUsersSheet by remember { mutableStateOf(false) }
  var showAccountSessionSheet by remember { mutableStateOf(false) }

  val quickPhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      onUpdateProfilePhotoOnly(uri.toString())
    }
  }

  val myPosts = remember(uiState.allVisiblePosts, account.uid) {
    uiState.allVisiblePosts.filter { it.authorUid == account.uid }
  }
  val privateVaultPosts = remember(myPosts) {
    myPosts.filter { it.audience == PostAudience.PRIVATE.name }
  }
  val savedPosts = remember(uiState.allVisiblePosts, uiState.bookmarkedPostIds) {
    uiState.allVisiblePosts.filter { it.id in uiState.bookmarkedPostIds }
  }

  val iconMoonTint = if (isDark) Color(0xFFE8C188) else Color(0xFFB57F2A)
  val iconShopTint = Color(0xFF35B568)
  val iconCommunityTint = if (isDark) Color(0xFFEE9B9B) else Color(0xFFD15B6C)
  val iconBookTint = if (isDark) Color(0xFFEAD2AC) else Color(0xFF9C7248)
  val iconShieldTint = Color(0xFF4BB375)
  val iconHelpTint = if (isDark) Color(0xFFE0B45A) else Color(0xFFB8841E)
  val iconSoundTint = Color(0xFF35B568)
  val iconBlockTint = if (isDark) Color(0xFFE88A8A) else Color(0xFFD63636)

  val themeBadgeBg = if (isDark) Color(0xFFDFA982) else palette.primary
  val themeBadgeText = if (isDark) Color(0xFF221C19) else Color.White

  val soundBadgeBg = if (account.clickSoundEnabled) {
    if (isDark) Color(0xFF163826) else Color(0xFFE0F2E8)
  } else {
    palette.pill
  }
  val soundBadgeText = if (account.clickSoundEnabled) {
    if (isDark) Color(0xFF4DD080) else Color(0xFF1E7E45)
  } else {
    palette.textSecondary
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Top Header + Identity Card ("My Profile & Preferences", Avatar, Name, Edit Photo & Name, Hear Welcome Voice)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "My Profile & Preferences",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
          color = palette.textPrimary,
          modifier = Modifier.padding(horizontal = 2.dp),
        )

        val ringColor = if (isDark) Color(0xFFDFA982) else palette.primary
        val initials = account.displayName
          .trim()
          .split(Regex("\\s+"))
          .take(2)
          .mapNotNull { it.firstOrNull()?.uppercaseChar() }
          .joinToString("")
          .ifEmpty { "A" }

        Surface(
          shape = RoundedCornerShape(22.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_identity_card"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              // Circular Avatar with Camera Badge
              Box(
                modifier = Modifier
                  .size(72.dp)
                  .clickable {
                    soundManager?.playClick()
                    quickPhotoPicker.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                  }
                  .testTag("profile_avatar_picker"),
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(palette.softTint)
                    .border(2.dp, ringColor, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  if (!account.photoUri.isNullOrBlank()) {
                    AsyncImage(
                      model = account.photoUri,
                      contentDescription = "Profile photo of ${account.displayName}",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    )
                  } else {
                    Text(
                      text = initials,
                      style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                      color = if (isDark) ringColor else palette.primaryDark,
                    )
                  }
                }
                Box(
                  modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(ringColor)
                    .border(2.dp, palette.card, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.PhotoCamera,
                    contentDescription = "Change profile photo",
                    tint = if (isDark) Color(0xFF221C19) else Color.White,
                    modifier = Modifier.size(13.dp),
                  )
                }
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = account.displayName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Verified",
                    tint = palette.verifiedBlue,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Text(
                  text = "Saved privately on your device",
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.textSecondary,
                )
              }
            }

            // Action Pill Buttons: Edit Photo & Name | Hear Welcome Voice
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              AwaazGlowSurface(
                onClick = {
                  soundManager?.playClick()
                  showEditPhotoNameSheet = true
                },
                shape = RoundedCornerShape(50),
                color = palette.pill,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("profile_edit_photo_name_button"),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Edit Photo & Name",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              AwaazGlowSurface(
                onClick = {
                  soundManager?.playClick()
                  onReplayWelcomeVoice()
                },
                shape = RoundedCornerShape(50),
                color = palette.pill,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("profile_hear_welcome_button"),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Welcome Voice",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Primary Grouped Settings & Hub Card (Preserved Exact Layout)
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("profile_main_card"),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // 1. App Theme Appearance
          ProfileMenuRow(
            icon = if (isDark) Icons.Filled.NightlightRound else Icons.Filled.LightMode,
            iconTint = iconMoonTint,
            title = "App Theme Appearance",
            subtitle = if (isDark) "Warm Dark Mode active" else "Warm Light Mode active",
            testTag = "profile_theme_toggle",
            onClick = {
              soundManager?.playClick()
              val next = if (isDark) ThemeAppearanceMode.LIGHT else ThemeAppearanceMode.DARK
              onSetAppearanceMode(next)
            },
            trailing = {
              Surface(
                shape = RoundedCornerShape(50),
                color = themeBadgeBg,
              ) {
                Text(
                  text = if (isDark) "Dark" else "Light",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = themeBadgeText,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                )
              }
            },
          )
          HorizontalDivider(color = palette.border)

          // 2. Local Shop & Directory
          ProfileMenuRow(
            icon = Icons.Filled.ShoppingBag,
            iconTint = iconShopTint,
            title = "Local Shop & Directory",
            testTag = "profile_shop_row",
            onClick = {
              soundManager?.playClick()
              onOpenShopTab()
            },
          )
          HorizontalDivider(color = palette.border)

          // 3. Community Hub
          ProfileMenuRow(
            icon = Icons.Outlined.FavoriteBorder,
            iconTint = iconCommunityTint,
            title = "Community Hub",
            testTag = "profile_community_row",
            onClick = {
              soundManager?.playClick()
              onOpenCommunityTab()
            },
          )
          HorizontalDivider(color = palette.border)

          // 4. My Stories & Privacy
          ProfileMenuRow(
            icon = Icons.Filled.Book,
            iconTint = iconBookTint,
            title = "My Stories & Privacy",
            testTag = "profile_stories_privacy_row",
            onClick = {
              soundManager?.playClick()
              showStoriesPrivacySheet = true
            },
          )
          HorizontalDivider(color = palette.border)

          // 5. Personal Guidance
          ProfileMenuRow(
            icon = Icons.Filled.Security,
            iconTint = iconShieldTint,
            title = "Personal Guidance",
            testTag = "profile_guidance_row",
            onClick = {
              soundManager?.playClick()
              showPersonalGuidanceSheet = true
            },
          )
          HorizontalDivider(color = palette.border)

          // 6. Help & Crisis Helplines
          ProfileMenuRow(
            icon = Icons.Outlined.HelpOutline,
            iconTint = iconHelpTint,
            title = "Help & Crisis Helplines",
            testTag = "profile_help_row",
            onClick = {
              soundManager?.playClick()
              onOpenUrgentMessageSheet()
            },
          )
          HorizontalDivider(color = palette.border)

          // 7. Tactile Click Sound
          ProfileMenuRow(
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            iconTint = iconSoundTint,
            title = "Tactile Click Sound",
            subtitle = "Soft organic wooden tick on tap",
            testTag = "profile_sound_row",
            onClick = {
              soundManager?.playClick()
              onToggleClickSound()
            },
            trailing = {
              Surface(
                shape = RoundedCornerShape(50),
                color = soundBadgeBg,
              ) {
                Text(
                  text = if (account.clickSoundEnabled) "On" else "Off",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = soundBadgeText,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                )
              }
            },
          )
        }
      }
    }

    // Second Grouped Card: Blocked Users + Account & Sign Out
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("profile_blocked_section"),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          ProfileMenuRow(
            icon = Icons.Outlined.Block,
            iconTint = iconBlockTint,
            title = "Blocked Users",
            testTag = "profile_blocked_row",
            onClick = {
              soundManager?.playClick()
              showBlockedUsersSheet = true
            },
            trailing = {
              Surface(
                shape = CircleShape,
                color = palette.pill,
              ) {
                Box(
                  modifier = Modifier.size(34.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = uiState.blockedUsers.size.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textSecondary,
                  )
                }
              }
            },
          )
          HorizontalDivider(color = palette.border)

          ProfileMenuRow(
            icon = Icons.Outlined.AccountCircle,
            iconTint = palette.primarySoft,
            title = account.displayName,
            subtitle = "${account.email} · Switch or Log Out",
            testTag = "profile_account_row",
            onClick = {
              soundManager?.playClick()
              showAccountSessionSheet = true
            },
          )
        }
      }
    }

    item { Spacer(modifier = Modifier.height(88.dp)) }
  }

  if (showEditPhotoNameSheet) {
    EditPhotoAndNameSheet(
      currentName = account.displayName,
      currentPhotoUri = account.photoUri,
      onSave = { newName, newPhotoUri ->
        val ok = onUpdatePhotoAndName(newName, newPhotoUri)
        if (ok) showEditPhotoNameSheet = false
      },
      onDismiss = { showEditPhotoNameSheet = false },
    )
  }

  if (showStoriesPrivacySheet) {
    MyStoriesAndPrivacySheet(
      uiState = uiState,
      myPosts = myPosts,
      privateVaultPosts = privateVaultPosts,
      savedPosts = savedPosts,
      onSaveProfile = onSaveProfile,
      onTogglePrivateProfileNow = onTogglePrivateProfileNow,
      onToggleHideIdOnHelpNow = onToggleHideIdOnHelpNow,
      onAcknowledgeUrgentMessage = onAcknowledgeUrgentMessage,
      onOpenUrgentMessageSheet = {
        showStoriesPrivacySheet = false
        onOpenUrgentMessageSheet()
      },
      onOpenAdminStoryComposer = {
        showStoriesPrivacySheet = false
        onOpenAdminStoryComposer()
      },
      onOpenPostDetail = { post ->
        showStoriesPrivacySheet = false
        onOpenPostDetail(post)
      },
      onDeletePost = onDeletePost,
      onDismiss = { showStoriesPrivacySheet = false },
    )
  }

  if (showPersonalGuidanceSheet) {
    PersonalGuidanceSheet(
      welcomeVoiceMuted = account.welcomeVoiceMuted,
      onReplayWelcomeVoice = onReplayWelcomeVoice,
      onToggleWelcomeMute = onToggleWelcomeMute,
      onOpenUrgentMessageSheet = {
        showPersonalGuidanceSheet = false
        onOpenUrgentMessageSheet()
      },
      onDismiss = { showPersonalGuidanceSheet = false },
    )
  }

  if (showBlockedUsersSheet) {
    BlockedUsersSheet(
      uiState = uiState,
      onUnblockUser = onUnblockUser,
      onDismiss = { showBlockedUsersSheet = false },
    )
  }

  if (showAccountSessionSheet) {
    AccountSessionSheet(
      uiState = uiState,
      onSwitchAccount = { uid ->
        showAccountSessionSheet = false
        onSwitchAccount(uid)
      },
      onLogout = {
        showAccountSessionSheet = false
        onLogout()
      },
      onDismiss = { showAccountSessionSheet = false },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditPhotoAndNameSheet(
  currentName: String,
  currentPhotoUri: String?,
  onSave: (name: String, photoUriOrNull: String?) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var nameInput by remember(currentName) { mutableStateOf(currentName) }
  var selectedPhotoUri by remember(currentPhotoUri) { mutableStateOf(currentPhotoUri) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      selectedPhotoUri = uri.toString()
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.card,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Edit Photo & Name",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = palette.textPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(
          modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(palette.softTint)
            .border(2.dp, palette.primarySoft, CircleShape)
            .clickable {
              photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
          contentAlignment = Alignment.Center,
        ) {
          if (!selectedPhotoUri.isNullOrBlank()) {
            AsyncImage(
              model = selectedPhotoUri,
              contentDescription = "Selected profile picture",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
            )
          } else {
            val initials = nameInput.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"
            Text(
              text = initials,
              style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
              color = palette.primarySoft,
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AwaazGlowSurface(
            onClick = {
              photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.pill,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_sheet_choose_photo"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = palette.primarySoft, modifier = Modifier.size(18.dp))
              Text(
                text = if (selectedPhotoUri.isNullOrBlank()) "Choose Photo" else "Change Photo",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
              )
            }
          }

          if (!selectedPhotoUri.isNullOrBlank()) {
            AwaazGlowSurface(
              onClick = { selectedPhotoUri = null },
              shape = RoundedCornerShape(12.dp),
              color = palette.liveRed.copy(alpha = 0.12f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(16.dp))
                Text(
                  text = "Remove Photo",
                  style = MaterialTheme.typography.labelMedium,
                  color = palette.liveRed,
                )
              }
            }
          }
        }
      }

      OutlinedTextField(
        value = nameInput,
        onValueChange = { nameInput = it },
        label = { Text("Your Name") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_sheet_name_input"),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = palette.primary,
          unfocusedBorderColor = palette.border,
        ),
      )

      AwaazGlowButton(
        onClick = { onSave(nameInput, selectedPhotoUri) },
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("edit_sheet_save_button"),
      ) {
        Icon(Icons.Filled.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Save Photo & Name", color = Color.White, fontWeight = FontWeight.Bold)
      }
      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}

@Composable
private fun ProfileMenuRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String? = null,
  testTag: String,
  onClick: () -> Unit,
  trailing: (@Composable () -> Unit)? = null,
) {
  val palette = LocalAwaazPalette.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 18.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = iconTint,
      modifier = Modifier.size(22.dp),
    )
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
        color = palette.textPrimary,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      }
    }
    if (trailing != null) {
      trailing()
    } else {
      Icon(
        imageVector = Icons.Filled.ChevronRight,
        contentDescription = "Open $title",
        tint = palette.textSecondary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MyStoriesAndPrivacySheet(
  uiState: AwaazUiState,
  myPosts: List<AwaazPostEntity>,
  privateVaultPosts: List<AwaazPostEntity>,
  savedPosts: List<AwaazPostEntity>,
  onSaveProfile: (
    displayName: String,
    department: String,
    ageInput: String,
    showAge: Boolean,
    isProfilePrivate: Boolean,
    hideIdentityOnHelp: Boolean,
    defaultAudience: PostAudience,
  ) -> Unit,
  onTogglePrivateProfileNow: () -> Unit,
  onToggleHideIdOnHelpNow: () -> Unit,
  onAcknowledgeUrgentMessage: (messageId: String, reply: String) -> Unit,
  onOpenUrgentMessageSheet: () -> Unit,
  onOpenAdminStoryComposer: () -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onDeletePost: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val account = uiState.activeAccount ?: return
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var nameInput by remember(account.uid, account.displayName) { mutableStateOf(account.displayName) }
  var deptInput by remember(account.uid, account.department) { mutableStateOf(account.department) }
  var ageInput by remember(account.uid, account.age) { mutableStateOf(account.age?.toString().orEmpty()) }
  var showAge by remember(account.uid, account.showAge) { mutableStateOf(account.showAge) }
  var isProfilePrivate by remember(account.uid, account.isProfilePrivate) { mutableStateOf(account.isProfilePrivate) }
  var hideIdentityOnHelp by remember(account.uid, account.hideIdentityOnHelp) { mutableStateOf(account.hideIdentityOnHelp) }
  var defaultAudience by remember(account.uid, account.defaultAudience) {
    mutableStateOf(runCatching { PostAudience.valueOf(account.defaultAudience) }.getOrDefault(PostAudience.PUBLIC))
  }
  var activityTab by remember { mutableIntStateOf(0) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.card,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("My Stories & Privacy", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
          Text("${account.displayName} · ${if (account.isAdmin) "Campus Admin" else "Campus Student"}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      // Privacy Switches
      Surface(shape = RoundedCornerShape(16.dp), color = palette.pill, border = BorderStroke(1.dp, palette.border)) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
              Icon(Icons.Filled.Lock, contentDescription = null, tint = palette.primarySoft, modifier = Modifier.size(18.dp))
              Column {
                Text("Keep My Profile Private", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
                Text("Hides your profile from online lists and other students", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
              }
            }
            Switch(
              checked = account.isProfilePrivate,
              onCheckedChange = {
                isProfilePrivate = !account.isProfilePrivate
                onTogglePrivateProfileNow()
              },
              modifier = Modifier.testTag("profile_private_switch"),
            )
          }
          HorizontalDivider(color = palette.border)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Hide My ID When Asking for Help", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
              Text("Posts your help or urgent request as Campus Member (ID Hidden)", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            }
            Switch(
              checked = account.hideIdentityOnHelp,
              onCheckedChange = {
                hideIdentityOnHelp = !account.hideIdentityOnHelp
                onToggleHideIdOnHelpNow()
              },
              modifier = Modifier.testTag("profile_hide_id_switch"),
            )
          }
        }
      }

      // Edit Profile Form
      Text("Edit Profile Details", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
      OutlinedTextField(
        value = nameInput,
        onValueChange = { nameInput = it },
        label = { Text("Display Name") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.primary, unfocusedBorderColor = palette.border),
      )
      OutlinedTextField(
        value = deptInput,
        onValueChange = { deptInput = it },
        label = { Text("Department or Campus Role") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.primary, unfocusedBorderColor = palette.border),
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
          value = ageInput,
          onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) ageInput = it },
          label = { Text("Age") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.primary, unfocusedBorderColor = palette.border),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1.4f)) {
          Text("Show Age on Posts", style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
          Switch(checked = showAge, onCheckedChange = { showAge = it })
        }
      }

      Text("Default Posting Audience", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PostAudience.entries.forEach { audience ->
          val selected = defaultAudience == audience
          AwaazGlowSurface(
            onClick = { defaultAudience = audience },
            shape = RoundedCornerShape(10.dp),
            color = if (selected) palette.softTint else palette.pill,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
          ) {
            Text(
              text = audience.shortLabel,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = if (selected) palette.primarySoft else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }

      AwaazGlowButton(
        onClick = {
          onSaveProfile(nameInput, deptInput, ageInput, showAge, isProfilePrivate, hideIdentityOnHelp, defaultAudience)
        },
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("profile_save_button"),
      ) {
        Icon(Icons.Filled.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Save Profile", color = Color.White, fontWeight = FontWeight.SemiBold)
      }

      HorizontalDivider(color = palette.border)

      // My Activity Tabs (Posts, Private, Saved, Orders)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("My Stories & Activity", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
        if (account.isAdmin) {
          AwaazGlowSurface(onClick = onOpenAdminStoryComposer, shape = RoundedCornerShape(10.dp), color = palette.primary) {
            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
              Text("Add Story", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val labels = listOf("Posts (${myPosts.size})", "Private (${privateVaultPosts.size})", "Saved (${savedPosts.size})", "Orders (${uiState.orders.size})")
        labels.forEachIndexed { idx, label ->
          val selected = activityTab == idx
          AwaazGlowSurface(
            onClick = { activityTab = idx },
            shape = RoundedCornerShape(10.dp),
            color = if (selected) palette.primary else palette.pill,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
            modifier = Modifier.weight(1f),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 3.dp)) {
              Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = if (selected) Color.White else palette.textPrimary, maxLines = 1)
            }
          }
        }
      }

      if (activityTab == 3) {
        if (uiState.orders.isEmpty()) {
          Text("No orders placed yet.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        } else {
          uiState.orders.forEach { order ->
            Surface(shape = RoundedCornerShape(12.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("${order.shopName} · ${order.totalLabel}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                Text("${order.status} · ${formatRelativeTime(order.createdAtMillis)}", style = MaterialTheme.typography.labelSmall, color = palette.primarySoft)
              }
            }
          }
        }
      } else {
        val posts = when (activityTab) {
          0 -> myPosts
          1 -> privateVaultPosts
          else -> savedPosts
        }
        if (posts.isEmpty()) {
          Text("Nothing in this tab yet.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        } else {
          posts.forEach { post ->
            Surface(shape = RoundedCornerShape(12.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(post.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                  Text("${post.audience} · ${post.likesCount} likes", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  AwaazGlowSurface(onClick = { onOpenPostDetail(post) }, shape = RoundedCornerShape(8.dp), color = palette.card) {
                    Text("Open", style = MaterialTheme.typography.labelSmall, color = palette.primarySoft, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                  }
                  if (post.authorUid == account.uid || account.isAdmin) {
                    AwaazGlowSurface(onClick = { onDeletePost(post.id) }, shape = RoundedCornerShape(8.dp), color = palette.card) {
                      Text("Delete", style = MaterialTheme.typography.labelSmall, color = palette.liveRed, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                    }
                  }
                }
              }
            }
          }
        }
      }

      if (account.isAdmin && uiState.urgentMessages.isNotEmpty()) {
        HorizontalDivider(color = palette.border)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Admin Urgent Inbox (${uiState.urgentMessages.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
          AwaazGlowSurface(onClick = onOpenUrgentMessageSheet, shape = RoundedCornerShape(8.dp), color = palette.pill) {
            Text("Open Desk", style = MaterialTheme.typography.labelSmall, color = palette.primarySoft, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
          }
        }
        uiState.urgentMessages.take(3).forEach { msg ->
          val isAck = msg.status == "ACKNOWLEDGED"
          Surface(shape = RoundedCornerShape(12.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${msg.senderName} · ${msg.urgencyType}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(if (isAck) "ACKNOWLEDGED" else "PENDING", style = MaterialTheme.typography.labelSmall, color = if (isAck) palette.primarySoft else palette.liveRed)
              }
              Text(msg.messageText, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              if (!isAck) {
                AwaazGlowButton(
                  onClick = { onAcknowledgeUrgentMessage(msg.id, "Your request is acknowledged and our campus support team is handling it now.") },
                  colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                  modifier = Modifier.height(38.dp),
                ) {
                  Text("Acknowledge & Handle", color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalGuidanceSheet(
  welcomeVoiceMuted: Boolean,
  onReplayWelcomeVoice: () -> Unit,
  onToggleWelcomeMute: () -> Unit,
  onOpenUrgentMessageSheet: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.card,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Personal Guidance", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      // Voice Greeting Controls
      Surface(shape = RoundedCornerShape(16.dp), color = palette.pill, border = BorderStroke(1.dp, palette.border)) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = palette.primarySoft, modifier = Modifier.size(18.dp))
              Text("Female Welcome Voice", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
            }
            Switch(checked = !welcomeVoiceMuted, onCheckedChange = { onToggleWelcomeMute() })
          }
          HorizontalDivider(color = palette.border)
          Box(modifier = Modifier.padding(12.dp)) {
            AwaazGlowSurface(
              onClick = onReplayWelcomeVoice,
              shape = RoundedCornerShape(12.dp),
              color = palette.softTint,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_replay_voice_button"),
            ) {
              Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = palette.primarySoft, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Play Female Welcome Voice", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.primarySoft)
              }
            }
          }
        }
      }

      Text("Study Techniques", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
      HomeGuidanceCatalog.studyTechniques.forEach { item ->
        Surface(shape = RoundedCornerShape(14.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(item.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            Text(item.detail, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
          }
        }
      }

      Text("Family Balance & Communication", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
      HomeGuidanceCatalog.familyGuidance.forEach { item ->
        Surface(shape = RoundedCornerShape(14.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(item.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            Text(item.detail, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
          }
        }
      }

      AwaazGlowButton(
        onClick = onOpenUrgentMessageSheet,
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
      ) {
        Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Reach Campus Admin Support", color = Color.White, fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BlockedUsersSheet(
  uiState: AwaazUiState,
  onUnblockUser: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.card,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Blocked Users (${uiState.blockedUsers.size})", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      if (uiState.blockedUsers.isEmpty()) {
        Surface(shape = RoundedCornerShape(14.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = palette.primarySoft, modifier = Modifier.size(20.dp))
            Text("No blocked users. Members and admins can block harassing accounts via post options.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
          }
        }
      } else {
        uiState.blockedUsers.forEach { blocked ->
          Surface(shape = RoundedCornerShape(14.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Block, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(18.dp))
                Column {
                  Text(blocked.blockedName, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                  Text(blocked.reason, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
              }
              AwaazGlowSurface(
                onClick = { onUnblockUser(blocked.blockedUid) },
                shape = RoundedCornerShape(10.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.primary),
              ) {
                Text("Unblock", style = MaterialTheme.typography.labelMedium, color = palette.primarySoft, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AccountSessionSheet(
  uiState: AwaazUiState,
  onSwitchAccount: (String) -> Unit,
  onLogout: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val account = uiState.activeAccount ?: return
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.card,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Account & Session", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
          Text("Signed in as ${account.displayName} (${account.email})", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      val otherAccounts = uiState.savedAccounts.filter { it.uid != account.uid }
      if (otherAccounts.isNotEmpty()) {
        Text("Switch Saved Account", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          otherAccounts.forEach { other ->
            AwaazGlowSurface(
              onClick = { onSwitchAccount(other.uid) },
              shape = RoundedCornerShape(12.dp),
              color = palette.pill,
              border = BorderStroke(1.dp, palette.border),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = palette.primarySoft, modifier = Modifier.size(16.dp))
                Text(other.displayName, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
              }
            }
          }
        }
      }

      AwaazGlowSurface(
        onClick = onLogout,
        shape = RoundedCornerShape(14.dp),
        color = palette.liveRed.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, palette.liveRed.copy(alpha = 0.45f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("profile_logout_button"),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Log Out / Switch Account", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.liveRed)
        }
      }
      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}
