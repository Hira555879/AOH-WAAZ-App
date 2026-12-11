package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AwaazPostEntity
import com.example.data.DailyReminderEntity
import com.example.data.FeatureType
import com.example.data.HelpActionType
import com.example.data.PostAudience
import com.example.ui.AwaazViewModel
import com.example.ui.AwaazVoiceGreeter
import com.example.ui.components.AwaazBottomNavBar
import com.example.ui.components.AwaazBrandHeader
import com.example.ui.components.AwaazSplashOverlay
import com.example.ui.components.AwaazTab
import com.example.ui.effects.AwaazSoundManager
import com.example.ui.effects.LocalAwaazSound
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginRegisterScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.sheets.CreatePostSheet
import com.example.ui.sheets.DailyReminderSheet
import com.example.ui.sheets.PostDetailSheet
import com.example.ui.sheets.SosSupportSheet
import com.example.ui.sheets.StoryViewerDialog
import com.example.ui.sheets.UrgentMessageSheet
import com.example.ui.theme.AwaazTheme
import com.example.ui.theme.ThemeAppearanceMode
import kotlinx.coroutines.delay

private const val ROUTE_HOME = "home"
private const val ROUTE_SHOP = "shop"
private const val ROUTE_COMMUNITY = "community"
private const val ROUTE_PROFILE = "profile"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: AwaazViewModel = viewModel()
      AwaazAppRoot(viewModel = viewModel)
    }
  }
}

@Composable
fun AwaazAppRoot(viewModel: AwaazViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  val soundManager = remember(context) { AwaazSoundManager(context) }
  val voiceGreeter = remember(context) { AwaazVoiceGreeter(context) }

  DisposableEffect(Unit) {
    onDispose {
      soundManager.release()
      voiceGreeter.release()
    }
  }

  LaunchedEffect(uiState.activeAccount?.clickSoundEnabled) {
    soundManager.isClickSoundEnabled = uiState.activeAccount?.clickSoundEnabled ?: true
  }

  var showSplash by remember { mutableStateOf(true) }
  LaunchedEffect(Unit) {
    delay(850L)
    showSplash = false
  }

  // Personalized Female Welcome Voice plays once when opening the app
  LaunchedEffect(
    uiState.activeAccount?.uid,
    uiState.hasPlayedWelcomeThisSession,
    showSplash,
  ) {
    val account = uiState.activeAccount
    if (!showSplash && account != null && !uiState.hasPlayedWelcomeThisSession) {
      viewModel.markWelcomeVoicePlayed()
      voiceGreeter.speakWelcome(
        displayName = account.displayName,
        isMuted = account.welcomeVoiceMuted,
      )
    }
  }

  val isDarkEffective = uiState.appearanceMode == ThemeAppearanceMode.DARK

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  var showSosSheet by remember { mutableStateOf(false) }
  var showUrgentSheet by remember { mutableStateOf(false) }
  var createPostInitialFeature by remember { mutableStateOf<FeatureType?>(null) }
  var detailPost by remember { mutableStateOf<AwaazPostEntity?>(null) }
  var activeStory by remember { mutableStateOf<AwaazPostEntity?>(null) }
  var editingReminder by remember { mutableStateOf<DailyReminderEntity?>(null) }
  var showReminderSheet by remember { mutableStateOf(false) }
  var communityFilterFeature by remember { mutableStateOf<FeatureType?>(null) }

  CompositionLocalProvider(LocalAwaazSound provides soundManager) {
    AwaazTheme(
      themePreset = uiState.themePreset,
      fontPreset = uiState.fontPreset,
      appearanceMode = uiState.appearanceMode,
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        if (!uiState.isAuthenticated) {
          LoginRegisterScreen(
            savedAccounts = uiState.savedAccounts,
            googlePendingProfile = uiState.googlePendingProfile,
            isGoogleBusy = uiState.isGoogleBusy,
            authErrorMessage = uiState.authErrorMessage,
            isDarkTheme = isDarkEffective,
            onToggleAppearance = { viewModel.toggleLightDarkQuick() },
            onContinueWithEmail = { name, email, ageInput, isAdmin ->
              viewModel.loginWithEmailAndName(name, email, ageInput, isAdmin)
            },
            onClickContinueWithGoogle = { viewModel.launchGoogleSignIn(context) },
            onConfirmGoogleProfile = { name, email, ageInput ->
              viewModel.confirmGoogleProfile(name, email, ageInput)
            },
            onCancelGoogleConfirmation = { viewModel.cancelGoogleConfirmation() },
            onSwitchAccount = { uid -> viewModel.switchAccount(uid) },
            onClearError = { viewModel.clearAuthError() },
          )
        } else {
          val navController = rememberNavController()
          val navBackStackEntry by navController.currentBackStackEntryAsState()
          val currentDestinationRoute = navBackStackEntry?.destination?.route.orEmpty()
          val currentTab = when (currentDestinationRoute) {
            ROUTE_SHOP -> AwaazTab.SHOP
            ROUTE_COMMUNITY -> AwaazTab.COMMUNITY
            ROUTE_PROFILE -> AwaazTab.PROFILE
            else -> AwaazTab.HOME
          }

          fun navigateToTab(tab: AwaazTab) {
            val target = when (tab) {
              AwaazTab.HOME -> ROUTE_HOME
              AwaazTab.SHOP -> ROUTE_SHOP
              AwaazTab.COMMUNITY -> ROUTE_COMMUNITY
              AwaazTab.PROFILE -> ROUTE_PROFILE
            }
            navController.navigate(target) {
              popUpTo(ROUTE_HOME) { saveState = true }
              launchSingleTop = true
              restoreState = true
            }
          }

          fun handleHelpAction(actionType: HelpActionType, title: String, subtitle: String) {
            when (actionType) {
              HelpActionType.OPEN_URGENT_ADMIN -> {
                showUrgentSheet = true
              }
              HelpActionType.OPEN_SHOP -> {
                navigateToTab(AwaazTab.SHOP)
              }
              HelpActionType.CREATE_HELP_POST -> {
                createPostInitialFeature = FeatureType.HELP
              }
              HelpActionType.VIEW_SUPPORT_GUIDE -> {
                viewModel.showMessage("$title: $subtitle")
              }
            }
          }

          Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
              AwaazBrandHeader(
                activeAccount = uiState.activeAccount,
                isDarkTheme = isDarkEffective,
                onToggleAppearance = { viewModel.toggleLightDarkQuick() },
                onOpenProfile = { navigateToTab(AwaazTab.PROFILE) },
              )
            },
            bottomBar = {
              AwaazBottomNavBar(
                currentTab = currentTab,
                cartCount = uiState.cartItemCount,
                pendingUrgentCount = if (uiState.activeAccount?.isAdmin == true) uiState.pendingUrgentCount else 0,
                onSelectTab = { tab ->
                  if (tab != AwaazTab.COMMUNITY) communityFilterFeature = null
                  navigateToTab(tab)
                },
                onOpenSos = { showSosSheet = true },
              )
            },
          ) { innerPadding ->
            NavHost(
              navController = navController,
              startDestination = ROUTE_HOME,
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            ) {
              composable(ROUTE_HOME) {
                HomeScreen(
                  uiState = uiState,
                  onOpenShop = { navigateToTab(AwaazTab.SHOP) },
                  onOpenCommunity = { feature ->
                    communityFilterFeature = feature
                    navigateToTab(AwaazTab.COMMUNITY)
                  },
                  onOpenCreatePost = { feature -> createPostInitialFeature = feature },
                  onOpenUrgentMessageSheet = { showUrgentSheet = true },
                  onOpenStory = { story -> activeStory = story },
                  onOpenReminderSheet = { rem ->
                    editingReminder = rem
                    showReminderSheet = true
                  },
                  onToggleReminder = { viewModel.toggleReminderEnabled(it) },
                  onCompleteReminderToday = { viewModel.markReminderCompletedToday(it) },
                  onDeleteReminder = { viewModel.deleteReminder(it) },
                )
              }

              composable(ROUTE_SHOP) {
                ShopScreen(
                  uiState = uiState,
                  onSaveShopAndOptionalItem = { existingShopId, shopName, category, locationNote, itemName, itemDesc, priceText, currency ->
                    viewModel.saveCustomShopWithOptionalItem(
                      existingShopId = existingShopId,
                      shopName = shopName,
                      category = category,
                      locationNote = locationNote,
                      itemName = itemName,
                      itemDescription = itemDesc,
                      priceText = priceText,
                      currency = currency,
                    )
                  },
                  onSaveShopItem = { existingItemId, shopId, itemName, description, priceText, currency ->
                    viewModel.saveCustomShopItem(
                      existingItemId = existingItemId,
                      shopId = shopId,
                      itemName = itemName,
                      description = description,
                      priceText = priceText,
                      currency = currency,
                    )
                  },
                  onDeleteShop = { viewModel.deleteCustomShop(it) },
                  onDeleteShopItem = { viewModel.deleteCustomShopItem(it) },
                  onSelectFulfillmentType = { viewModel.selectFulfillmentType(it) },
                  onAddToCart = { viewModel.addToCart(it) },
                  onDecrementCartItem = { viewModel.decrementCartItem(it) },
                  onPlaceOrder = { fulfillmentType, location ->
                    viewModel.placeOrder(fulfillmentType, location)
                  },
                )
              }

              composable(ROUTE_COMMUNITY) {
                CommunityScreen(
                  uiState = uiState,
                  initialFeatureFilter = communityFilterFeature,
                  onOpenCreatePost = { feature -> createPostInitialFeature = feature },
                  onOpenPostDetail = { post -> detailPost = post },
                  onToggleLike = { postId -> viewModel.toggleLike(postId) },
                  onToggleBookmark = { postId -> viewModel.toggleBookmark(postId) },
                  onUpdateAudience = { postId, audience -> viewModel.updatePostAudience(postId, audience) },
                  onDeletePost = { postId -> viewModel.deletePost(postId) },
                  onBlockAuthor = { uid, name -> viewModel.blockUser(uid, name) },
                  onHelpAction = { option -> handleHelpAction(option.actionType, option.title, option.subtitle) },
                )
              }

              composable(ROUTE_PROFILE) {
                ProfileScreen(
                  uiState = uiState,
                  onSaveProfile = { name, dept, ageInput, showAge, isPrivate, hideId, defaultAudience ->
                    viewModel.updateProfileSettings(
                      displayName = name,
                      department = dept,
                      ageInput = ageInput,
                      showAge = showAge,
                      isProfilePrivate = isPrivate,
                      hideIdentityOnHelp = hideId,
                      defaultAudience = defaultAudience,
                    )
                  },
                  onUpdatePhotoAndName = { name, photoUriOrNull ->
                    viewModel.updatePhotoAndName(name, photoUriOrNull)
                  },
                  onUpdateProfilePhotoOnly = { pickedUri ->
                    viewModel.updateProfilePhotoOnly(pickedUri)
                  },
                  onTogglePrivateProfileNow = { viewModel.toggleCurrentUserPrivateProfile() },
                  onToggleHideIdOnHelpNow = { viewModel.toggleCurrentUserHideIdOnHelp() },
                  onAcknowledgeUrgentMessage = { id, reply -> viewModel.acknowledgeUrgentMessage(id, reply) },
                  onOpenUrgentMessageSheet = { showUrgentSheet = true },
                  onOpenAdminStoryComposer = { createPostInitialFeature = FeatureType.STORY },
                  onOpenShopTab = { navigateToTab(AwaazTab.SHOP) },
                  onOpenCommunityTab = {
                    communityFilterFeature = null
                    navigateToTab(AwaazTab.COMMUNITY)
                  },
                  onReplayWelcomeVoice = {
                    val account = uiState.activeAccount
                    voiceGreeter.speakWelcome(
                      displayName = account?.displayName,
                      isMuted = false,
                    )
                  },
                  onToggleWelcomeMute = { viewModel.toggleWelcomeVoiceMute() },
                  onToggleClickSound = { viewModel.toggleClickSoundEnabled() },
                  onSetAppearanceMode = { viewModel.setAppearanceMode(it) },
                  onSwitchAccount = { uid -> viewModel.switchAccount(uid) },
                  onLogout = { viewModel.logout() },
                  onUnblockUser = { uid -> viewModel.unblockUser(uid) },
                  onOpenPostDetail = { post -> detailPost = post },
                  onDeletePost = { postId -> viewModel.deletePost(postId) },
                )
              }
            }
          }

          if (createPostInitialFeature != null) {
            val defaultAudience = runCatching {
              PostAudience.valueOf(uiState.activeAccount?.defaultAudience ?: PostAudience.PUBLIC.name)
            }.getOrDefault(PostAudience.PUBLIC)
            CreatePostSheet(
              initialFeatureType = createPostInitialFeature!!,
              isAdmin = uiState.activeAccount?.isAdmin == true,
              defaultAudience = defaultAudience,
              defaultHideIdentity = uiState.activeAccount?.hideIdentityOnHelp ?: false,
              onDismiss = { createPostInitialFeature = null },
              onPublish = { featureType, issueCat, title, body, audience, hideId, imageUri, allowComments, loc, contact, target ->
                viewModel.createPost(
                  featureType = featureType,
                  issueCategory = issueCat,
                  title = title,
                  body = body,
                  audience = audience,
                  hideIdentity = hideId,
                  imageUri = imageUri,
                  allowComments = allowComments,
                  locationLabel = loc,
                  contactInfo = contact,
                  targetAmount = target,
                )
              },
            )
          }

          detailPost?.let { selected ->
            val livePost = uiState.allVisiblePosts.firstOrNull { it.id == selected.id } ?: selected
            PostDetailSheet(
              post = livePost,
              comments = uiState.commentsByPost[livePost.id].orEmpty(),
              isLiked = livePost.id in uiState.likedPostIds,
              isOwnPost = livePost.authorUid == uiState.activeAccount?.uid,
              isAdminViewer = uiState.activeAccount?.isAdmin == true,
              onDismiss = { detailPost = null },
              onToggleLike = { viewModel.toggleLike(livePost.id) },
              onAddComment = { text -> viewModel.addComment(livePost.id, text) },
              onDeletePost = { viewModel.deletePost(livePost.id) },
              onBlockAuthor = { viewModel.blockUser(livePost.authorUid, livePost.authorName) },
              onHelpAction = { option ->
                detailPost = null
                handleHelpAction(option.actionType, option.title, option.subtitle)
              },
            )
          }

          if (showUrgentSheet) {
            UrgentMessageSheet(
              isAdmin = uiState.activeAccount?.isAdmin == true,
              defaultHideId = uiState.activeAccount?.hideIdentityOnHelp ?: false,
              urgentMessages = uiState.urgentMessages,
              onSendUrgentMessage = { type, text, hideId ->
                viewModel.sendUrgentMessage(type, text, hideId)
              },
              onAcknowledgeUrgentMessage = { id, reply ->
                viewModel.acknowledgeUrgentMessage(id, reply)
              },
              onDismiss = { showUrgentSheet = false },
            )
          }

          activeStory?.let { story ->
            val liveStory = uiState.allVisiblePosts.firstOrNull { it.id == story.id } ?: story
            StoryViewerDialog(
              story = liveStory,
              isLiked = liveStory.id in uiState.likedPostIds,
              onToggleLike = { viewModel.toggleLike(liveStory.id) },
              onDismiss = { activeStory = null },
            )
          }

          if (showReminderSheet) {
            DailyReminderSheet(
              existing = editingReminder,
              onDismiss = {
                showReminderSheet = false
                editingReminder = null
              },
              onSave = { id, title, message, hour, minute, enabled ->
                viewModel.saveReminder(
                  existingId = id,
                  title = title,
                  message = message,
                  hour = hour,
                  minute = minute,
                  isEnabled = enabled,
                )
              },
            )
          }

          if (showSosSheet) {
            SosSupportSheet(
              isAvailableToHelp = uiState.activeAccount?.isAvailableToHelp == true,
              liveHelpersCount = uiState.onlineUsers.count { it.isAvailableToHelp },
              onToggleAvailableToHelp = { viewModel.toggleAvailableToHelp() },
              onOpenUrgentMessage = { showUrgentSheet = true },
              onPostHelpRequest = {
                createPostInitialFeature = FeatureType.HELP
              },
              onOpenShop = {
                navigateToTab(AwaazTab.SHOP)
              },
              onDismiss = { showSosSheet = false },
            )
          }
        }

        AnimatedVisibility(
          visible = showSplash,
          exit = fadeOut(),
        ) {
          AwaazSplashOverlay()
        }
      }
    }
  }
}
