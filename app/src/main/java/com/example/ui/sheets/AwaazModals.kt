package com.example.ui.sheets

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VolunteerActivism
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.AwaazPostEntity
import com.example.data.DailyReminderEntity
import com.example.data.FeatureType
import com.example.data.HelpOption
import com.example.data.IssueCategory
import com.example.data.IssueHelpCatalog
import com.example.data.PostAudience
import com.example.data.PostCommentEntity
import com.example.data.UrgentMessageEntity
import com.example.ui.components.AwaazDrawableOrAsyncImage
import com.example.ui.components.formatRelativeTime
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreatePostSheet(
  initialFeatureType: FeatureType,
  isAdmin: Boolean,
  defaultAudience: PostAudience,
  defaultHideIdentity: Boolean,
  onDismiss: () -> Unit,
  onPublish: (
    featureType: FeatureType,
    issueCategory: IssueCategory,
    title: String,
    body: String,
    audience: PostAudience,
    hideIdentity: Boolean,
    imageUri: String?,
    allowComments: Boolean,
    locationLabel: String,
    contactInfo: String,
    targetAmount: String,
  ) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val availableTypes = remember(isAdmin) {
    FeatureType.entries.filter { it != FeatureType.STORY || isAdmin }
  }
  val safeInitial = if (initialFeatureType == FeatureType.STORY && !isAdmin) {
    FeatureType.COMMUNITY
  } else {
    initialFeatureType
  }

  var featureType by remember(safeInitial) { mutableStateOf(safeInitial) }
  var issueCategory by remember {
    mutableStateOf(
      when (safeInitial) {
        FeatureType.HELP -> IssueCategory.CAMPUS_SAFETY
        FeatureType.LOST_FOUND -> IssueCategory.LOST_FOUND
        FeatureType.FUNDRAISING -> IssueCategory.FINANCIAL_AID
        FeatureType.NOTES -> IssueCategory.ACADEMIC_STUDY
        else -> IssueCategory.NONE
      },
    )
  }
  var audience by remember(defaultAudience) { mutableStateOf(defaultAudience) }
  var hideIdentity by remember(defaultHideIdentity) { mutableStateOf(defaultHideIdentity) }
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var locationLabel by remember { mutableStateOf("") }
  var contactInfo by remember { mutableStateOf("") }
  var targetAmount by remember { mutableStateOf("") }
  var allowComments by remember { mutableStateOf(true) }
  var pickedUri by remember { mutableStateOf<Uri?>(null) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) pickedUri = uri
  }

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
        Text(
          text = if (featureType == FeatureType.STORY) "Publish Admin Impact Story" else "Share in AWAAZ Community",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = palette.textPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      Text(
        text = "Section",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = palette.textPrimary,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        availableTypes.forEach { type ->
          val selected = featureType == type
          AwaazGlowSurface(
            onClick = { featureType = type },
            shape = RoundedCornerShape(12.dp),
            color = if (selected) palette.primary else palette.pill,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
          ) {
            Text(
              text = type.label,
              style = MaterialTheme.typography.labelMedium,
              color = if (selected) Color.White else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }

      Text(
        text = "Who Can View This Post? (Privacy)",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = palette.textPrimary,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PostAudience.entries.forEach { option ->
          val selected = audience == option
          AwaazGlowSurface(
            onClick = { audience = option },
            shape = RoundedCornerShape(12.dp),
            color = if (selected) palette.softTint else palette.pill,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
            modifier = Modifier.testTag("audience_option_${option.name}"),
          ) {
            Text(
              text = option.label,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = if (selected) palette.primary else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.pill,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
            Column {
              Text(
                text = "Hide My ID (Anonymous Help)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
              )
              Text(
                text = "Shows 'Campus Member (ID Hidden)' instead of your name",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
              )
            }
          }
          Switch(
            checked = hideIdentity,
            onCheckedChange = { hideIdentity = it },
            modifier = Modifier.testTag("create_post_hide_id_switch"),
          )
        }
      }

      Text(
        text = "Issue Tag (Adds Relevant Help Options automatically)",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = palette.textPrimary,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        IssueCategory.entries.forEach { cat ->
          val selected = issueCategory == cat
          AwaazGlowSurface(
            onClick = { issueCategory = cat },
            shape = RoundedCornerShape(12.dp),
            color = if (selected) palette.primary else palette.pill,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
          ) {
            Text(
              text = cat.label,
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) Color.White else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
          }
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text(if (featureType == FeatureType.STORY) "Story Headline (How AWAAZ Helped)" else "Headline or Request") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("create_post_title"),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = palette.primary,
          unfocusedBorderColor = palette.border,
        ),
      )

      OutlinedTextField(
        value = body,
        onValueChange = { body = it },
        label = { Text(if (featureType == FeatureType.STORY) "Share how the student or issue was supported" else "Share real details or what help is needed") },
        minLines = 3,
        maxLines = 6,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("create_post_body"),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = palette.primary,
          unfocusedBorderColor = palette.border,
        ),
      )

      if (featureType == FeatureType.LOST_FOUND || featureType == FeatureType.HELP) {
        OutlinedTextField(
          value = locationLabel,
          onValueChange = { locationLabel = it },
          label = { Text("Campus Location (Optional)") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
      if (featureType == FeatureType.FUNDRAISING) {
        OutlinedTextField(
          value = targetAmount,
          onValueChange = { targetAmount = it },
          label = { Text("Target Amount (e.g., OMR 45)") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AwaazGlowSurface(
          onClick = {
            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          shape = RoundedCornerShape(14.dp),
          color = palette.pill,
          border = BorderStroke(1.dp, palette.border),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Filled.Image, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
            Text(
              text = if (pickedUri == null) "Attach Photo" else "Change Photo",
              style = MaterialTheme.typography.labelMedium,
              color = palette.textPrimary,
            )
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Comments", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
          Switch(checked = allowComments, onCheckedChange = { allowComments = it })
        }
      }

      if (pickedUri != null) {
        AsyncImage(
          model = pickedUri.toString(),
          contentDescription = "Selected post attachment",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp)),
        )
      }

      AwaazGlowButton(
        onClick = {
          onPublish(
            featureType,
            issueCategory,
            title,
            body,
            audience,
            hideIdentity,
            pickedUri?.toString(),
            allowComments,
            locationLabel,
            contactInfo,
            targetAmount,
          )
          if (title.isNotBlank() && body.isNotBlank()) onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("publish_post_button"),
      ) {
        Text(
          text = if (featureType == FeatureType.STORY) "Publish Admin Story" else "Publish (${audience.shortLabel})",
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailSheet(
  post: AwaazPostEntity,
  comments: List<PostCommentEntity>,
  isLiked: Boolean,
  isOwnPost: Boolean,
  isAdminViewer: Boolean,
  onDismiss: () -> Unit,
  onToggleLike: () -> Unit,
  onAddComment: (String) -> Unit,
  onDeletePost: () -> Unit,
  onBlockAuthor: () -> Unit,
  onHelpAction: (HelpOption) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var commentText by remember { mutableStateOf("") }
  val issue = runCatching { IssueCategory.valueOf(post.issueCategory) }.getOrDefault(IssueCategory.NONE)
  val helpOptions = IssueHelpCatalog.optionsFor(issue)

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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = post.authorName,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
          val agePart = if (post.authorAge != null && !post.isIdentityHidden) " · Age ${post.authorAge}" else ""
          Text(
            text = "${formatRelativeTime(post.createdAtMillis)}$agePart",
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (isOwnPost || isAdminViewer) {
            AwaazGlowSurface(
              onClick = {
                onDeletePost()
                onDismiss()
              },
              shape = RoundedCornerShape(12.dp),
              color = palette.pill,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(16.dp))
                Text("Remove", style = MaterialTheme.typography.labelSmall, color = palette.liveRed)
              }
            }
          }
          if (!isOwnPost) {
            AwaazGlowSurface(
              onClick = {
                onBlockAuthor()
                onDismiss()
              },
              shape = RoundedCornerShape(12.dp),
              color = palette.liveRed.copy(alpha = 0.12f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.Block, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(16.dp))
                Text(if (isAdminViewer) "Admin Block" else "Block User", style = MaterialTheme.typography.labelSmall, color = palette.liveRed)
              }
            }
          }
        }
      }

      Text(
        text = post.title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )
      Text(
        text = post.body,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textSecondary,
      )

      if (!post.imageUri.isNullOrBlank()) {
        AwaazDrawableOrAsyncImage(
          imageKeyOrUri = post.imageUri,
          contentDescription = post.title,
          modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp)),
        )
      }

      AwaazGlowSurface(
        onClick = onToggleLike,
        shape = RoundedCornerShape(14.dp),
        color = if (isLiked) palette.liveRed.copy(alpha = 0.14f) else palette.pill,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = null,
            tint = if (isLiked) palette.liveRed else palette.textSecondary,
          )
          Text(
            text = if (isLiked) "Liked (${post.likesCount})" else "Like (${post.likesCount})",
            style = MaterialTheme.typography.labelLarge,
            color = palette.textPrimary,
          )
        }
      }

      if (helpOptions.isNotEmpty() && issue != IssueCategory.NONE) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = palette.softTint,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Help Options for ${issue.label}",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
            )
            helpOptions.forEach { option ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(option.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
                  Text(option.subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                AwaazGlowSurface(
                  onClick = { onHelpAction(option) },
                  shape = RoundedCornerShape(10.dp),
                  color = palette.primary,
                ) {
                  Text(option.actionLabel, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
              }
            }
          }
        }
      }

      Text(
        text = "Comments (${comments.size})",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )
      if (comments.isEmpty()) {
        Text("No comments yet. Be supportive and constructive.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
      } else {
        comments.forEach { cmt ->
          Surface(shape = RoundedCornerShape(12.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(cmt.authorName, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
              Text(cmt.text, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
          }
        }
      }

      if (post.allowComments) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = commentText,
            onValueChange = { commentText = it },
            placeholder = { Text("Write a helpful reply…") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f),
          )
          AwaazGlowSurface(
            onClick = {
              if (commentText.isNotBlank()) {
                onAddComment(commentText)
                commentText = ""
              }
            },
            shape = CircleShape,
            color = palette.primary,
            modifier = Modifier.size(48.dp),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send comment", tint = Color.White, modifier = Modifier.size(18.dp))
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
fun UrgentMessageSheet(
  isAdmin: Boolean,
  defaultHideId: Boolean,
  urgentMessages: List<UrgentMessageEntity>,
  onSendUrgentMessage: (urgencyType: String, messageText: String, hideIdentity: Boolean) -> Unit,
  onAcknowledgeUrgentMessage: (messageId: String, adminReply: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val urgencyTypes = listOf(
    "Immediate Peer Support",
    "Campus Safety",
    "Foundation & Aid",
    "Medical / Daily Care",
  )
  var selectedType by remember { mutableStateOf(urgencyTypes.first()) }
  var messageText by remember { mutableStateOf("") }
  var hideIdentity by remember(defaultHideId) { mutableStateOf(defaultHideId) }
  var adminReplyDraft by remember { mutableStateOf("Acknowledged — our campus support team is handling your request now.") }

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
        Text(
          text = if (isAdmin) "Admin Urgent Help Desk" else "Send Urgent Message to Admin",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = palette.textPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      Text(
        text = if (isAdmin) {
          "Acknowledge incoming urgent student messages to confirm their request is being handled."
        } else {
          "Urgent help messages go directly to campus admins. You can keep your ID hidden if needed."
        },
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary,
      )

      if (!isAdmin) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          urgencyTypes.forEach { type ->
            val selected = selectedType == type
            AwaazGlowSurface(
              onClick = { selectedType = type },
              shape = RoundedCornerShape(12.dp),
              color = if (selected) palette.primary else palette.pill,
              border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
            ) {
              Text(
                text = type,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) Color.White else palette.textPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              )
            }
          }
        }

        OutlinedTextField(
          value = messageText,
          onValueChange = { messageText = it },
          label = { Text("Describe what urgent help you need") },
          minLines = 3,
          maxLines = 5,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("urgent_message_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
          ),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Hide My ID", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
            Text("Admin sees 'Campus Student (ID Hidden)'", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
          }
          Switch(checked = hideIdentity, onCheckedChange = { hideIdentity = it })
        }

        AwaazGlowButton(
          onClick = {
            if (messageText.isNotBlank()) {
              onSendUrgentMessage(selectedType, messageText, hideIdentity)
              messageText = ""
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("urgent_send_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Send Urgent Message to Admin", color = Color.White, fontWeight = FontWeight.Bold)
        }
      } else {
        OutlinedTextField(
          value = adminReplyDraft,
          onValueChange = { adminReplyDraft = it },
          label = { Text("Confirmation Note for Student") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }

      HorizontalDivider(color = palette.border)
      Text(
        text = if (isAdmin) "Incoming Urgent Messages (${urgentMessages.size})" else "Your Urgent Requests (${urgentMessages.size})",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )

      if (urgentMessages.isEmpty()) {
        Text(
          text = "No urgent messages yet.",
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      } else {
        urgentMessages.forEach { msg ->
          val isAck = msg.status == "ACKNOWLEDGED"
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.pill,
            border = BorderStroke(1.dp, if (isAck) palette.primary.copy(alpha = 0.4f) else palette.liveRed.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("${msg.senderName} · ${msg.urgencyType}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(
                  text = if (isAck) "ACKNOWLEDGED" else "PENDING",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (isAck) palette.primary else palette.liveRed,
                )
              }
              Text(msg.messageText, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              if (isAck) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                  Text(
                    text = "Handled by ${msg.acknowledgedBy}: ${msg.adminReply}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.primary,
                  )
                }
              } else if (isAdmin) {
                AwaazGlowButton(
                  onClick = { onAcknowledgeUrgentMessage(msg.id, adminReplyDraft) },
                  colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("modal_ack_${msg.id}"),
                ) {
                  Text("Acknowledge & Confirm Handled", color = Color.White, style = MaterialTheme.typography.labelMedium)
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
fun DailyReminderSheet(
  existing: DailyReminderEntity?,
  onDismiss: () -> Unit,
  onSave: (id: String?, title: String, message: String, hour: Int, minute: Int, enabled: Boolean) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember(existing) { mutableStateOf(existing?.title ?: "Daily Study & Hydration Check-In") }
  var message by remember(existing) {
    mutableStateOf(existing?.message ?: "Take a short study break and drink a glass of water.")
  }
  var hour by remember(existing) { mutableIntStateOf(existing?.hour ?: 9) }
  var minute by remember(existing) { mutableIntStateOf(existing?.minute ?: 0) }
  var enabled by remember(existing) { mutableStateOf(existing?.isEnabled ?: true) }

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
      Text(
        text = "Schedule Daily Reminder",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )
      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Reminder Title") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("reminder_title_input"),
      )
      OutlinedTextField(
        value = message,
        onValueChange = { message = it },
        label = { Text("Reminder Message") },
        minLines = 2,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      Surface(shape = RoundedCornerShape(16.dp), color = palette.pill, modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text("Reminder Time (24h)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            Text(String.format(Locale.US, "%02d:%02d daily", hour, minute), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TimeStepper("Hr", { hour = (hour + 23) % 24 }, { hour = (hour + 1) % 24 })
            TimeStepper("Min", { minute = (minute + 55) % 60 }, { minute = (minute + 5) % 60 })
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Enable Daily Notification Alarm", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
        Switch(checked = enabled, onCheckedChange = { enabled = it })
      }

      AwaazGlowButton(
        onClick = {
          onSave(existing?.id, title, message, hour, minute, enabled)
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("save_reminder_button"),
      ) {
        Text("Save & Schedule Reminder", color = Color.White, fontWeight = FontWeight.Bold)
      }
      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}

@Composable
private fun TimeStepper(label: String, onMinus: () -> Unit, onPlus: () -> Unit) {
  val palette = LocalAwaazPalette.current
  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      AwaazGlowSurface(onClick = onMinus, shape = CircleShape, color = palette.card, modifier = Modifier.size(36.dp)) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(Icons.Filled.Remove, contentDescription = "Decrease $label", modifier = Modifier.size(16.dp), tint = palette.textPrimary)
        }
      }
      AwaazGlowSurface(onClick = onPlus, shape = CircleShape, color = palette.card, modifier = Modifier.size(36.dp)) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(Icons.Filled.Add, contentDescription = "Increase $label", modifier = Modifier.size(16.dp), tint = palette.textPrimary)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosSupportSheet(
  isAvailableToHelp: Boolean,
  liveHelpersCount: Int,
  onToggleAvailableToHelp: () -> Unit,
  onOpenUrgentMessage: () -> Unit,
  onPostHelpRequest: () -> Unit,
  onOpenShop: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = palette.card,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Immediate Urgent Help",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )
      Text(
        text = "Reach an admin immediately, turn on I Can Help when free, or ask the community.",
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary,
      )

      AwaazGlowSurface(
        onClick = onToggleAvailableToHelp,
        shape = RoundedCornerShape(16.dp),
        color = if (isAvailableToHelp) palette.softTint else palette.pill,
        border = BorderStroke(
          width = if (isAvailableToHelp) 1.5.dp else 1.dp,
          color = if (isAvailableToHelp) palette.primary else palette.border,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("sos_i_can_help_toggle"),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (isAvailableToHelp) palette.primary else palette.softTint),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.VolunteerActivism,
              contentDescription = "I Can Help live availability",
              tint = if (isAvailableToHelp) Color.White else palette.primary,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "I Can Help",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
              Surface(
                shape = CircleShape,
                color = if (isAvailableToHelp) palette.primary else palette.card,
                border = if (isAvailableToHelp) null else BorderStroke(1.dp, palette.border),
              ) {
                Text(
                  text = if (isAvailableToHelp) "LIVE ON" else "OFF",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (isAvailableToHelp) Color.White else palette.textSecondary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = if (isAvailableToHelp) {
                "LIVE · Online users see you're free to help ($liveHelpersCount live). Turn OFF when busy."
              } else {
                "Turn ON when you're free to help others online; turn OFF when you have work ($liveHelpersCount live)."
              },
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
          Switch(
            checked = isAvailableToHelp,
            onCheckedChange = { onToggleAvailableToHelp() },
          )
        }
      }

      SosActionTile(
        title = "Send Urgent Message to Admin",
        subtitle = "Notifies campus admins right away. Admin confirms once handled.",
        icon = Icons.AutoMirrored.Filled.Send,
        onClick = {
          onDismiss()
          onOpenUrgentMessage()
        },
      )
      SosActionTile(
        title = "Ask Community for Help (Optional Hidden ID)",
        subtitle = "Post in Community with relevant Help Options.",
        icon = Icons.Filled.SupportAgent,
        onClick = {
          onDismiss()
          onPostHelpRequest()
        },
      )
      SosActionTile(
        title = "Open Shop Directory",
        subtitle = "Add or browse your own shops, items & prices.",
        icon = Icons.Filled.Storefront,
        onClick = {
          onDismiss()
          onOpenShop()
        },
      )
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun SosActionTile(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  AwaazGlowSurface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = palette.pill,
    border = BorderStroke(1.dp, palette.border),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(palette.softTint),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = palette.primary)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
      }
    }
  }
}

@Composable
fun StoryViewerDialog(
  story: AwaazPostEntity,
  isLiked: Boolean,
  onToggleLike: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.card,
      border = BorderStroke(1.dp, palette.border),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.primary)
            Column {
              Text(
                text = if (story.isAdminImpactStory) "Admin Impact Story" else story.authorName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
              Text("${story.authorName} · ${formatRelativeTime(story.createdAtMillis)}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = "Close story", tint = palette.textSecondary)
          }
        }
        if (!story.imageUri.isNullOrBlank()) {
          AwaazDrawableOrAsyncImage(
            imageKeyOrUri = story.imageUri,
            contentDescription = story.title,
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp)
              .clip(RoundedCornerShape(16.dp)),
          )
        }
        Text(story.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
        Text(story.body, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        AwaazGlowSurface(
          onClick = onToggleLike,
          shape = RoundedCornerShape(14.dp),
          color = if (isLiked) palette.liveRed.copy(alpha = 0.14f) else palette.pill,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
              contentDescription = null,
              tint = if (isLiked) palette.liveRed else palette.textSecondary,
            )
            Text(
              text = if (isLiked) "Liked (${story.likesCount})" else "Like (${story.likesCount})",
              style = MaterialTheme.typography.labelMedium,
              color = palette.textPrimary,
            )
          }
        }
      }
    }
  }
}
