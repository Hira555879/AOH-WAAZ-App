package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AwaazPostEntity
import com.example.data.FeatureType
import com.example.data.HelpOption
import com.example.data.IssueCategory
import com.example.data.IssueHelpCatalog
import com.example.data.PostAudience
import com.example.ui.AwaazUiState
import com.example.ui.components.AwaazDrawableOrAsyncImage
import com.example.ui.components.NotebookLedgerBox
import com.example.ui.components.formatRelativeTime
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette

@Composable
fun CommunityScreen(
  uiState: AwaazUiState,
  initialFeatureFilter: FeatureType?,
  onOpenCreatePost: (FeatureType) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onToggleLike: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
  onUpdateAudience: (String, PostAudience) -> Unit,
  onDeletePost: (String) -> Unit,
  onBlockAuthor: (authorUid: String, authorName: String) -> Unit,
  onHelpAction: (HelpOption) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val isAdmin = uiState.activeAccount?.isAdmin == true
  var searchQuery by remember { mutableStateOf("") }
  var selectedFeature by remember(initialFeatureFilter) { mutableStateOf(initialFeatureFilter) }
  var selectedAudience by remember { mutableStateOf<PostAudience?>(null) }

  val filteredPosts = remember(
    uiState.allVisiblePosts,
    searchQuery,
    selectedFeature,
    selectedAudience,
  ) {
    val q = searchQuery.trim().lowercase()
    uiState.allVisiblePosts.filter { post ->
      val matchesFeature = selectedFeature == null || post.featureType == selectedFeature!!.name
      val matchesAudience = selectedAudience == null || post.audience == selectedAudience!!.name
      val matchesSearch = q.isEmpty() ||
        post.title.lowercase().contains(q) ||
        post.body.lowercase().contains(q) ||
        post.authorName.lowercase().contains(q) ||
        post.locationLabel.lowercase().contains(q) ||
        runCatching { IssueCategory.valueOf(post.issueCategory).label.lowercase() }.getOrDefault("").contains(q)
      matchesFeature && matchesAudience && matchesSearch
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Title + New Post Button
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "AWAAZ Student Community",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
          Text(
            text = "Online campus peers, Lost & Found, Study Notes, Foundation & Help.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        AwaazGlowButton(
          onClick = { onOpenCreatePost(selectedFeature ?: FeatureType.COMMUNITY) },
          colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
          modifier = Modifier
            .height(44.dp)
            .testTag("community_new_post_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Post", color = Color.White, style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    // Online Users Ledger Box (Only Currently Online Non-Private Users)
    item {
      NotebookLedgerBox(
        title = "Online Users Now (${uiState.onlineUsers.size})",
        subtitle = "Only active, non-private members are visible.",
        modifier = Modifier.testTag("community_online_users_strip"),
      ) {
        if (uiState.onlineUsers.isEmpty()) {
          Text(
            text = "No other public members online right now.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        } else {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(uiState.onlineUsers, key = { it.uid }) { user ->
              val isSelf = user.uid == uiState.activeAccount?.uid
              val label = if (isSelf && user.isProfilePrivate) "${user.displayName} (Private)" else user.displayName
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (user.isAvailableToHelp) palette.softTint else palette.pill,
                border = BorderStroke(1.dp, if (user.isAvailableToHelp) palette.primary else palette.border),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(22.dp)
                      .clip(CircleShape)
                      .background(palette.primary)
                      .border(1.5.dp, palette.softTint, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = user.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color.White,
                    )
                  }
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                  )
                  if (user.isAvailableToHelp) {
                    Surface(
                      shape = CircleShape,
                      color = palette.primary,
                    ) {
                      Text(
                        text = "I Can Help",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    // Search + Filter Chips
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search Lost & Found, Study Notes, Foundation, or Help…") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search community") },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Filled.Close, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
            focusedContainerColor = palette.card,
            unfocusedContainerColor = palette.card,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("community_search_input"),
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item { FilterChipPill(label = "All", selected = selectedFeature == null) { selectedFeature = null } }
          items(FeatureType.entries) { type ->
            FilterChipPill(label = type.label, selected = selectedFeature == type) { selectedFeature = type }
          }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item { FilterChipPill(label = "All Audiences", selected = selectedAudience == null) { selectedAudience = null } }
          items(PostAudience.entries) { audience ->
            FilterChipPill(label = audience.shortLabel, selected = selectedAudience == audience) { selectedAudience = audience }
          }
        }
      }
    }

    // Community Feed in Structured Notebook Table Style
    if (filteredPosts.isEmpty()) {
      item {
        NotebookLedgerBox(
          title = "Community Feed",
          subtitle = "All real student and admin posts appear here",
          modifier = Modifier.testTag("community_empty_state"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val previewRes = when (selectedFeature) {
              FeatureType.LOST_FOUND -> R.drawable.img_lost_found
              FeatureType.NOTES -> R.drawable.img_notes_exchange
              FeatureType.FUNDRAISING -> R.drawable.img_fundraising_aid
              FeatureType.HELP -> R.drawable.img_help_assistance
              else -> R.drawable.img_student_community
            }
            Image(
              painter = painterResource(id = previewRes),
              contentDescription = "Community category preview",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp)),
            )
            Text(
              text = if (searchQuery.isNotBlank()) "No matching posts found" else "No posts in this section yet",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
            )
            Text(
              text = "Tap below to share a post publicly, privately, or with your ID hidden.",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
            AwaazGlowButton(
              onClick = { onOpenCreatePost(selectedFeature ?: FeatureType.COMMUNITY) },
              colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
            ) {
              Text("Create Post", color = Color.White)
            }
          }
        }
      }
    } else {
      item {
        NotebookLedgerBox(
          title = "Community Ledger (${filteredPosts.size} posts)",
          subtitle = "Each post is neatly separated inside one structured feed.",
        ) {
          filteredPosts.forEachIndexed { index, post ->
            val isLiked = post.id in uiState.likedPostIds
            val isBookmarked = post.id in uiState.bookmarkedPostIds
            val commentCount = uiState.commentsByPost[post.id]?.size ?: 0
            val isOwnPost = post.authorUid == uiState.activeAccount?.uid

            CommunityPostLedgerRow(
              post = post,
              isLiked = isLiked,
              isBookmarked = isBookmarked,
              commentCount = commentCount,
              isOwnPost = isOwnPost,
              isAdminViewer = isAdmin,
              onClickCard = { onOpenPostDetail(post) },
              onToggleLike = { onToggleLike(post.id) },
              onToggleBookmark = { onToggleBookmark(post.id) },
              onUpdateAudience = { newAudience -> onUpdateAudience(post.id, newAudience) },
              onDeletePost = { onDeletePost(post.id) },
              onBlockAuthor = { onBlockAuthor(post.authorUid, post.authorName) },
              onHelpAction = onHelpAction,
            )
            if (index < filteredPosts.lastIndex) {
              HorizontalDivider(thickness = 1.5.dp, color = palette.chipOutline)
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(88.dp)) }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunityPostLedgerRow(
  post: AwaazPostEntity,
  isLiked: Boolean,
  isBookmarked: Boolean,
  commentCount: Int,
  isOwnPost: Boolean,
  isAdminViewer: Boolean,
  onClickCard: () -> Unit,
  onToggleLike: () -> Unit,
  onToggleBookmark: () -> Unit,
  onUpdateAudience: (PostAudience) -> Unit,
  onDeletePost: () -> Unit,
  onBlockAuthor: () -> Unit,
  onHelpAction: (HelpOption) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val feature = runCatching { FeatureType.valueOf(post.featureType) }.getOrDefault(FeatureType.COMMUNITY)
  val issue = runCatching { IssueCategory.valueOf(post.issueCategory) }.getOrDefault(IssueCategory.NONE)
  val audience = runCatching { PostAudience.valueOf(post.audience) }.getOrDefault(PostAudience.PUBLIC)
  val helpOptions = remember(issue, feature) {
    if (issue != IssueCategory.NONE || feature == FeatureType.HELP) {
      IssueHelpCatalog.optionsFor(issue)
    } else {
      emptyList()
    }
  }
  var menuExpanded by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClickCard)
      .padding(horizontal = 14.dp, vertical = 12.dp)
      .testTag("post_card_${post.id}"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Author & Menu Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(palette.softTint),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (post.isIdentityHidden) "?" else post.authorName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.primary,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = post.authorName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = formatRelativeTime(post.createdAtMillis), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            if (post.authorAge != null && !post.isIdentityHidden) {
              SmallMetaTag(text = "Age ${post.authorAge}")
            }
            SmallMetaTag(text = audience.shortLabel, icon = if (audience == PostAudience.PRIVATE) Icons.Filled.Lock else Icons.Filled.Public)
            SmallMetaTag(text = feature.badge)
          }
        }
      }

      Box {
        IconButton(onClick = { menuExpanded = true }, modifier = Modifier.testTag("post_menu_${post.id}")) {
          Icon(Icons.Filled.MoreVert, contentDescription = "Post options", tint = palette.textSecondary)
        }
        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
          if (isOwnPost) {
            PostAudience.entries.forEach { target ->
              DropdownMenuItem(
                text = { Text("Set Audience: ${target.shortLabel}") },
                onClick = {
                  menuExpanded = false
                  onUpdateAudience(target)
                },
              )
            }
          }
          if (isOwnPost || isAdminViewer) {
            DropdownMenuItem(
              text = { Text("Remove Post") },
              leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onDeletePost()
              },
            )
          }
          if (!isOwnPost) {
            DropdownMenuItem(
              text = { Text(if (isAdminViewer) "Admin Block User" else "Block User") },
              leadingIcon = { Icon(Icons.Filled.Block, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onBlockAuthor()
              },
            )
          }
        }
      }
    }

    Text(text = post.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
    Text(text = post.body, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)

    if (!post.imageUri.isNullOrBlank()) {
      AwaazDrawableOrAsyncImage(
        imageKeyOrUri = post.imageUri,
        contentDescription = post.title,
        modifier = Modifier
          .fillMaxWidth()
          .height(170.dp)
          .clip(RoundedCornerShape(12.dp)),
      )
    }

    if (helpOptions.isNotEmpty()) {
      HorizontalDivider(color = palette.border)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = palette.primary, modifier = Modifier.size(15.dp))
          Text("Help Options (${issue.label})", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.primary)
        }
        helpOptions.take(2).forEach { option ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(option.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
              Text(option.subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            AwaazGlowSurface(onClick = { onHelpAction(option) }, shape = RoundedCornerShape(10.dp), color = palette.primary) {
              Text(option.actionLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
          }
        }
      }
    }

    // Action Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AwaazGlowSurface(
          onClick = onToggleLike,
          shape = RoundedCornerShape(12.dp),
          color = if (isLiked) palette.liveRed.copy(alpha = 0.14f) else palette.pill,
          modifier = Modifier.testTag("like_button_${post.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
              contentDescription = if (isLiked) "Unlike post" else "Like post",
              tint = if (isLiked) palette.liveRed else palette.textSecondary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (isLiked) "Liked (${post.likesCount})" else "Like (${post.likesCount})",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = if (isLiked) palette.liveRed else palette.textPrimary,
            )
          }
        }

        AwaazGlowSurface(onClick = onClickCard, shape = RoundedCornerShape(12.dp), color = palette.pill) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Comments", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
            Text(commentCount.toString(), style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
          }
        }
      }

      AwaazGlowSurface(onClick = onToggleBookmark, shape = CircleShape, color = palette.pill, modifier = Modifier.size(38.dp)) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = if (isBookmarked) "Remove bookmark" else "Save post",
            tint = if (isBookmarked) palette.primary else palette.textSecondary,
            modifier = Modifier.size(17.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun FilterChipPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  AwaazGlowSurface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) palette.primary else palette.card,
    border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
      color = if (selected) Color.White else palette.textPrimary,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
    )
  }
}

@Composable
private fun SmallMetaTag(
  text: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
  val palette = LocalAwaazPalette.current
  Surface(shape = RoundedCornerShape(8.dp), color = palette.pill) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      if (icon != null) {
        Icon(icon, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(11.dp))
      }
      Text(text = text, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
  }
}
