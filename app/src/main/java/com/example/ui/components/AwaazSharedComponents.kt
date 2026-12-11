package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AddModerator
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserAccountEntity
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette
import java.util.Calendar

enum class AwaazTab(val label: String) {
  HOME("Home"),
  SHOP("Shop"),
  COMMUNITY("Community"),
  PROFILE("Profile"),
}

@Composable
fun AwaazDrawableOrAsyncImage(
  imageKeyOrUri: String?,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val drawableRes = when (imageKeyOrUri) {
    "drawable:img_hero_student" -> R.drawable.img_hero_student
    "drawable:img_student_community" -> R.drawable.img_student_community
    "drawable:img_lost_found" -> R.drawable.img_lost_found
    "drawable:img_notes_exchange" -> R.drawable.img_notes_exchange
    "drawable:img_fundraising_aid" -> R.drawable.img_fundraising_aid
    "drawable:img_help_assistance" -> R.drawable.img_help_assistance
    "drawable:img_food_samosa" -> R.drawable.img_food_samosa
    "drawable:img_food_biryani" -> R.drawable.img_food_biryani
    "drawable:img_food_pizza" -> R.drawable.img_food_pizza
    "drawable:img_food_shawarma" -> R.drawable.img_food_shawarma
    "drawable:img_food_burger" -> R.drawable.img_food_burger
    else -> null
  }
  if (drawableRes != null) {
    Image(
      painter = painterResource(id = drawableRes),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else if (!imageKeyOrUri.isNullOrBlank()) {
    AsyncImage(
      model = imageKeyOrUri,
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  }
}

/**
 * Structured single-box notebook table container:
 * displays a crisp bordered header bar followed by horizontal ruled lines between items.
 */
@Composable
fun NotebookLedgerBox(
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null,
  content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = palette.card,
    border = BorderStroke(1.2.dp, palette.chipOutline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(palette.softTint.copy(alpha = 0.72f))
          .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = palette.textSecondary,
            )
          }
        }
        if (trailing != null) {
          Spacer(modifier = Modifier.width(8.dp))
          trailing()
        }
      }
      androidx.compose.material3.HorizontalDivider(thickness = 1.dp, color = palette.chipOutline)
      Column(
        modifier = Modifier.fillMaxWidth(),
        content = content,
      )
    }
  }
}

@Composable
fun AwaazBrandHeader(
  activeAccount: UserAccountEntity?,
  isDarkTheme: Boolean,
  onToggleAppearance: () -> Unit,
  onOpenProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 0..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    else -> "Good evening"
  }
  val userName = activeAccount?.displayName ?: "Student"

  Surface(
    color = palette.background,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .statusBarsPadding()
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        // Original Maroon Speaker Logo + AWAAZ Wordmark + Verified badge
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(palette.primary),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = "AWAAZ Speaker Logo",
              tint = Color.White,
              modifier = Modifier.size(24.dp),
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = stringResource(id = R.string.app_name),
              style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp,
              ),
              color = if (palette.isDark) palette.textPrimary else palette.primaryDark,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = "Verified campus network",
              tint = palette.verifiedBlue,
              modifier = Modifier
                .size(18.dp)
                .offset(y = (-4).dp),
            )
          }
        }

        // Clean Dark/Light toggle + Profile initials avatar (no bell, no theme color block)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AwaazGlowSurface(
            onClick = onToggleAppearance,
            shape = CircleShape,
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .size(44.dp)
              .testTag("header_appearance_toggle"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Icon(
                imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                tint = palette.primary,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          val initials = userName
            .trim()
            .split(Regex("\\s+"))
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifEmpty { "AW" }

          AwaazGlowSurface(
            onClick = onOpenProfile,
            shape = CircleShape,
            color = palette.primary,
            modifier = Modifier
              .size(44.dp)
              .testTag("header_profile_button"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              val avatarUri = activeAccount?.photoUri
              if (!avatarUri.isNullOrBlank()) {
                AsyncImage(
                  model = avatarUri,
                  contentDescription = "Profile photo",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                )
              } else {
                Text(
                  text = initials,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$greeting, $userName",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = palette.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (activeAccount?.isAdmin == true) {
          Surface(shape = RoundedCornerShape(10.dp), color = palette.softTint) {
            Text(
              text = "ADMIN",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun AwaazBottomNavBar(
  currentTab: AwaazTab,
  cartCount: Int,
  pendingUrgentCount: Int,
  onSelectTab: (AwaazTab) -> Unit,
  onOpenSos: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 12.dp, vertical = 6.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = palette.card,
      shadowElevation = 4.dp,
      border = BorderStroke(1.dp, palette.border),
      modifier = Modifier
        .fillMaxWidth()
        .height(68.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        NavTabButton(
          tab = AwaazTab.HOME,
          selected = currentTab == AwaazTab.HOME,
          icon = if (currentTab == AwaazTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
          badgeCount = 0,
          testTag = "nav_home",
          onClick = { onSelectTab(AwaazTab.HOME) },
          modifier = Modifier.weight(1f),
        )
        NavTabButton(
          tab = AwaazTab.SHOP,
          selected = currentTab == AwaazTab.SHOP,
          icon = if (currentTab == AwaazTab.SHOP) Icons.Filled.Storefront else Icons.Outlined.Storefront,
          badgeCount = cartCount,
          testTag = "nav_shop",
          onClick = { onSelectTab(AwaazTab.SHOP) },
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(74.dp))
        NavTabButton(
          tab = AwaazTab.COMMUNITY,
          selected = currentTab == AwaazTab.COMMUNITY,
          icon = if (currentTab == AwaazTab.COMMUNITY) Icons.Filled.Groups else Icons.Outlined.Groups,
          badgeCount = 0,
          testTag = "nav_community",
          onClick = { onSelectTab(AwaazTab.COMMUNITY) },
          modifier = Modifier.weight(1f),
        )
        NavTabButton(
          tab = AwaazTab.PROFILE,
          selected = currentTab == AwaazTab.PROFILE,
          icon = if (currentTab == AwaazTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
          badgeCount = pendingUrgentCount,
          testTag = "nav_profile",
          onClick = { onSelectTab(AwaazTab.PROFILE) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Center elevated maroon SOS / Urgent Admin Help button (matches original aesthetic)
    AwaazGlowSurface(
      onClick = onOpenSos,
      shape = CircleShape,
      color = palette.primary,
      glowColor = palette.glowColor,
      shadowElevation = 5.dp,
      border = BorderStroke(3.dp, palette.background),
      modifier = Modifier
        .offset(y = (-20).dp)
        .size(66.dp)
        .testTag("nav_sos"),
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AddModerator,
          contentDescription = "SOS Urgent Admin Support",
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = "SOS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Black,
            fontSize = 11.sp,
          ),
          color = Color.White,
        )
      }
    }
  }
}

@Composable
private fun NavTabButton(
  tab: AwaazTab,
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  badgeCount: Int,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  AwaazGlowSurface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = if (selected) palette.softTint else Color.Transparent,
    modifier = modifier
      .height(52.dp)
      .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box {
        Icon(
          imageVector = icon,
          contentDescription = tab.label,
          tint = if (selected) palette.primary else palette.textSecondary,
          modifier = Modifier.size(22.dp),
        )
        if (badgeCount > 0) {
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .size(16.dp)
              .clip(CircleShape)
              .background(palette.liveRed),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = badgeCount.coerceAtMost(9).toString(),
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
              color = Color.White,
            )
          }
        }
      }
      Text(
        text = tab.label,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        ),
        color = if (selected) palette.primary else palette.textSecondary,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun AwaazSplashOverlay() {
  val palette = LocalAwaazPalette.current
  val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
  val scale by pulseTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(900),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "splash_scale",
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = palette.primary,
        shadowElevation = 6.dp,
        modifier = Modifier
          .size(104.dp)
          .scale(scale),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_awaaz_icon),
          contentDescription = "AWAAZ Speaker Logo",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "AWAAZ",
          style = MaterialTheme.typography.displayMedium.copy(
            fontWeight = FontWeight.Black,
            letterSpacing = 1.6.sp,
          ),
          color = if (palette.isDark) palette.textPrimary else palette.primaryDark,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.Rounded.Verified,
          contentDescription = "Verified",
          tint = palette.verifiedBlue,
          modifier = Modifier
            .size(22.dp)
            .offset(y = (-6).dp),
        )
      }
      Text(
        text = stringResource(id = R.string.tagline_safe_community),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = palette.textSecondary,
      )
    }
  }
}

fun formatRelativeTime(createdAtMillis: Long): String {
  val diff = (System.currentTimeMillis() - createdAtMillis).coerceAtLeast(0L)
  val minutes = diff / 60_000L
  val hours = minutes / 60L
  val days = hours / 24L
  return when {
    minutes < 1L -> "Just now"
    minutes < 60L -> "${minutes}m ago"
    hours < 24L -> "${hours}h ago"
    else -> "${days}d ago"
  }
}
