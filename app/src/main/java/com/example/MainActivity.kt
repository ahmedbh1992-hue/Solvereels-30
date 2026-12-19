package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.CloudinaryRepository
import com.example.data.PreferencesManager
import com.example.data.SolveReelsFirestoreRepository
import com.example.localization.AppStrings
import com.example.localization.stringsFor
import com.example.model.MainFeedTab
import com.example.model.ReelCategory
import com.example.model.ReelsFeedTab
import com.example.model.SOLVEREELS_MEDIAFIRE_URL
import com.example.model.TargetCountry
import com.example.model.buildCreatorProfileShareUrl
import com.example.model.extractProfileUsernameFromUriString
import com.example.model.isBannerAvailableToViewers
import com.example.model.isGuideBannerAvailableToViewers
import com.example.model.toBannerPreviewReelVideo
import com.example.ui.components.AdminCreditsPanelModal
import com.example.ui.components.AdminDirectChatModal
import com.example.ui.components.AdminQuickControlSheet
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.CreateGuideModal
import com.example.ui.components.CreatePostModal
import com.example.ui.components.DeletePostConfirmDialog
import com.example.ui.components.EditPostModal
import com.example.ui.components.EditProfileModal
import com.example.ui.components.EditablePostTarget
import com.example.ui.components.GoogleSignInModal
import com.example.ui.components.GuideReaderModal
import com.example.ui.components.GuidesFeedScreen
import com.example.ui.components.InAppBrowserSheet
import com.example.ui.components.NotificationsModal
import com.example.ui.components.PackagesModal
import com.example.ui.components.PostTypeChooserDialog
import com.example.ui.components.ProductBottomSheet
import com.example.ui.components.ProfileScreen
import com.example.ui.components.ReelFeedItem
import com.example.ui.components.ReportVideoBottomSheet
import com.example.ui.components.SearchModal
import com.example.ui.components.TermsAndPrivacyModal
import com.example.ui.components.TopControlBar
import com.example.ui.components.WithdrawEarningsModal
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SolveReelsTheme
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ReelsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val pendingProfileDeepLink = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        handleIncomingProfileIntent(intent)
        setContent {
            AppContent(
                pendingProfileDeepLink = pendingProfileDeepLink,
                onConsumeProfileDeepLink = { pendingProfileDeepLink.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingProfileIntent(intent)
    }

    private fun handleIncomingProfileIntent(intent: Intent?) {
        val handle = extractProfileUsernameFromUriString(intent?.dataString)
        if (!handle.isNullOrBlank()) {
            pendingProfileDeepLink.value = handle
        }
    }
}

@Composable
private fun AppContent(
    pendingProfileDeepLink: MutableStateFlow<String?>,
    onConsumeProfileDeepLink: () -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val prefs = remember(appContext) { PreferencesManager(appContext) }
    val repository = remember(appContext) { SolveReelsFirestoreRepository(appContext) }
    val cloudinaryRepo = remember { CloudinaryRepository() }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val deepLinkHandle by pendingProfileDeepLink.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val sessionKey = currentUser?.uid?.ifBlank { "guest" } ?: "guest"
    key(sessionKey) {
        SolveReelsMainApp(
            user = currentUser,
            prefs = prefs,
            repository = repository,
            cloudinaryRepo = cloudinaryRepo,
            credentialManager = credentialManager,
            deepLinkProfileHandle = deepLinkHandle,
            onConsumeDeepLinkProfile = onConsumeProfileDeepLink
        )
    }
}

@Composable
private fun SolveReelsMainApp(
    user: FirebaseUser?,
    prefs: PreferencesManager,
    repository: SolveReelsFirestoreRepository,
    cloudinaryRepo: CloudinaryRepository,
    credentialManager: CredentialManager,
    deepLinkProfileHandle: String? = null,
    onConsumeDeepLinkProfile: () -> Unit = {}
) {
    val sessionKey = user?.uid?.ifBlank { "guest" } ?: "guest"
    val viewModel: ReelsViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                ReelsViewModel(
                    repository = repository,
                    cloudinaryRepo = cloudinaryRepo,
                    prefs = prefs,
                    currentUid = user?.uid.orEmpty(),
                    currentEmail = user?.email.orEmpty(),
                    isEmailVerified = user?.isEmailVerified == true,
                    currentDisplayName = user?.displayName.orEmpty()
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { stringsFor(state.language) }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editingPost by remember { mutableStateOf<EditablePostTarget?>(null) }
    var deletingPost by remember { mutableStateOf<EditablePostTarget?>(null) }

    fun showToastMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            showToastMessage(msg)
        }
    }

    LaunchedEffect(deepLinkProfileHandle, viewModel) {
        val handle = deepLinkProfileHandle
        if (!handle.isNullOrBlank()) {
            viewModel.openCreatorProfile(handle)
            onConsumeDeepLinkProfile()
        }
    }

    val latestUnreadNotification = state.currentUserNotifications.firstOrNull { !it.isRead }
    LaunchedEffect(latestUnreadNotification?.id) {
        if (latestUnreadNotification != null) {
            showToastMessage(latestUnreadNotification.localizedMessage(state.language))
        }
    }

    SolveReelsTheme(language = state.language) {
        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            modifier = Modifier.fillMaxSize()
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                val videos = state.filteredVideos
                val pagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { videos.size }
                )

                LaunchedEffect(state.scrollToTopTrigger, videos.size) {
                    if (videos.isNotEmpty() && state.scrollToTopTrigger > 0 && state.targetScrollVideoId == null) {
                        pagerState.animateScrollToPage(0)
                    }
                }

                LaunchedEffect(state.targetScrollVideoId, videos) {
                    val targetId = state.targetScrollVideoId
                    if (targetId != null && videos.isNotEmpty()) {
                        val index = videos.indexOfFirst { it.id == targetId }
                        if (index >= 0) {
                            pagerState.scrollToPage(index)
                            viewModel.clearTargetScrollVideo()
                        }
                    }
                }

                when {
                    state.activeMainTab == MainFeedTab.GUIDES -> {
                        GuidesFeedScreen(
                            guides = state.filteredGuides,
                            creatorAccountsByUid = state.creatorAccountsByUid,
                            creatorAccountsByHandle = state.creatorAccounts,
                            trustedDomains = state.trustedDomains,
                            isAdminMode = state.isAdminMode,
                            language = state.language,
                            selectedCountry = state.selectedCountry,
                            strings = strings,
                            onOpenGuide = { guideId -> viewModel.openGuide(guideId) },
                            onCreateGuide = { viewModel.openCreateGuideModal() },
                            onAdminDeleteGuide = { guideId ->
                                viewModel.adminDeleteGuide(guideId)
                                showToastMessage(strings.guideDeleteConfirmNotice)
                            },
                            onOpenLegalSection = { section -> viewModel.openTermsModal(section) }
                        )
                    }

                    state.isLoadingFeed && state.allVideos.isEmpty() -> {
                        FeedLoadingState(label = strings.loadingLiveFeedLabel)
                    }

                    videos.isEmpty() -> {
                        val isFollowingTab = state.activeReelsFeedTab == ReelsFeedTab.FOLLOWING
                        val hasFilters = !isFollowingTab && (
                            state.allVideos.isNotEmpty() ||
                                state.selectedCategory != ReelCategory.ALL ||
                                state.selectedCountry != TargetCountry.ALL
                            )
                        val emptyMessage = when {
                            isFollowingTab && !state.userSession.isLoggedIn -> strings.followingEmptySignInTitle
                            isFollowingTab -> strings.followingEmptyNoneTitle
                            state.feedErrorMessage != null -> state.feedErrorMessage!!
                            hasFilters -> strings.noVideosForFilter
                            else -> strings.emptyLiveFeedMessage
                        }
                        val emptyActionLabel = when {
                            isFollowingTab && !state.userSession.isLoggedIn -> strings.signInFromProfileButton
                            isFollowingTab -> strings.followingExploreButton
                            hasFilters -> strings.resetFiltersLabel
                            else -> strings.postFirstReelLabel
                        }
                        EmptyFeedState(
                            message = emptyMessage,
                            actionLabel = emptyActionLabel,
                            onAction = {
                                when {
                                    isFollowingTab && !state.userSession.isLoggedIn -> viewModel.openAuthModal()
                                    isFollowingTab -> viewModel.selectReelsFeedTab(ReelsFeedTab.FOR_YOU)
                                    hasFilters -> viewModel.resetAllFilters()
                                    else -> viewModel.onCreateButtonClicked(
                                        onBannedCreator = {
                                            showToastMessage(strings.creatorBannedPublishError)
                                        }
                                    )
                                }
                            }
                        )
                    }

                    else -> {
                        VerticalPager(
                            state = pagerState,
                            beyondViewportPageCount = 1,
                            key = { index -> videos[index].id },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("reels_vertical_pager")
                        ) { pageIndex ->
                            val video = videos[pageIndex]
                            val creatorAccount = state.creatorAccountsByUid[video.creatorUid]
                                ?: state.creatorAccounts[video.creatorHandle]
                            val bannerAvailable = isBannerAvailableToViewers(video, creatorAccount)

                            ReelFeedItem(
                                video = video,
                                isActivePage = state.activeMainTab == MainFeedTab.REELS &&
                                    pagerState.currentPage == pageIndex &&
                                    state.activeBrowserVideoId == null &&
                                    state.activeGuideId == null &&
                                    !state.showCreatePostModal &&
                                    !state.showCreateGuideModal &&
                                    !state.showPostTypeChooser &&
                                    !state.showProfileScreen &&
                                    !state.showEditProfileModal &&
                                    !state.showSearchModal &&
                                    !state.showAdminPanelModal &&
                                    !state.showNotificationsModal &&
                                    !state.showAuthModal &&
                                    !state.showWithdrawModal &&
                                    state.activeReportVideoId == null,
                                isLiked = state.likedVideoIds.contains(video.id),
                                isSaved = state.savedVideoIds.contains(video.id),
                                isReported = state.hasCurrentUserReported(video.id),
                                isMuted = state.isMuted,
                                isBannerAvailable = bannerAvailable,
                                isAdminMode = state.isAdminMode,
                                language = state.language,
                                selectedCountry = state.selectedCountry,
                                strings = strings,
                                onToggleLike = { viewModel.toggleLike(video.id) },
                                onOpenComments = { viewModel.openCommentsSheet(video.id) },
                                onShare = {
                                    viewModel.incrementShareCount(video.id)
                                    val shareText = String.format(
                                        java.util.Locale.US,
                                        strings.shareMessageTemplate,
                                        video.localizedTitle(state.language)
                                    )
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, strings.shareChooserTitle)
                                    )
                                },
                                onToggleSave = {
                                    viewModel.toggleSave(video.id) { nowSaved ->
                                        showToastMessage(
                                            if (nowSaved) strings.savedToastAdded else strings.savedToastRemoved
                                        )
                                    }
                                },
                                onOpenReport = { viewModel.openReportSheet(video.id) },
                                onToggleMute = { viewModel.toggleMute() },
                                onBannerClick = { viewModel.openProductSheet(video.id) },
                                onOpenAdminControls = { viewModel.openAdminControls(video.id) },
                                onQualifiedView = { viewModel.onVideoQualifiedView(video.id) },
                                isFollowingCreator = video.creatorUid.isNotBlank() &&
                                    state.followingUids.contains(video.creatorUid),
                                isOwnReel = state.userSession.uid.isNotBlank() &&
                                    video.creatorUid == state.userSession.uid,
                                onToggleFollowCreator = {
                                    viewModel.toggleFollowCreator(
                                        targetCreatorUid = video.creatorUid,
                                        targetCreatorLabel = creatorAccount?.handle ?: video.creatorHandle,
                                        followedToastFormat = strings.followedToastFormat,
                                        unfollowedToastFormat = strings.unfollowedToastFormat,
                                        failedToast = strings.followActionFailedToast
                                    )
                                },
                                onOpenCreatorProfile = {
                                    viewModel.openCreatorProfile(creatorAccount?.handle ?: video.creatorHandle)
                                },
                                creatorAccount = creatorAccount,
                                trustedDomains = state.trustedDomains
                            )
                        }
                    }
                }

                // Floating Top Control Bar (Brand, Search, Country Targeting, AR/EN + Quick Categories Bar)
                TopControlBar(
                    language = state.language,
                    selectedCountry = state.selectedCountry,
                    selectedCategory = state.selectedCategory,
                    strings = strings,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onSelectCountry = { viewModel.selectCountry(it) },
                    onSelectCategory = { viewModel.selectCategory(it) },
                    onOpenSearch = { viewModel.openSearchModal() },
                    onShareApp = {
                        shareSolveReelsApp(
                            context = context,
                            strings = strings,
                            onCopiedToast = { msg -> showToastMessage(msg) }
                        )
                    },
                    showCategoriesBar = state.activeMainTab == MainFeedTab.REELS,
                    activeReelsFeedTab = state.activeReelsFeedTab,
                    followingCount = state.followingUids.size,
                    onSelectReelsFeedTab = { tab -> viewModel.selectReelsFeedTab(tab) },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Bottom Floating Action Dock (Reels, Guides, (+) Create, Profile & Saved)
                BottomReelsDock(
                    activeMainTab = state.activeMainTab,
                    reelsTabLabel = strings.reelsTabLabel,
                    guidesTabLabel = strings.guidesTabLabel,
                    isLoggedIn = state.userSession.isLoggedIn,
                    handle = state.userSession.handle,
                    profileLabel = strings.profileTitle,
                    savedCount = state.savedVideoIds.size,
                    unreadNotificationsCount = state.unreadNotificationsCount,
                    createPostLabel = strings.createPostButton,
                    onSelectTab = { tab -> viewModel.selectMainTab(tab) },
                    onCreateClick = {
                        viewModel.onCreateButtonClicked(
                            onBannedCreator = {
                                showToastMessage(strings.creatorBannedPublishError)
                            }
                        )
                    },
                    onOpenProfile = { viewModel.openProfile() },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                // User Profile Screen (Own Profile w/ Saved & Quotas, OR Viewed Creator Profile)
                if (state.showProfileScreen) {
                    val targetHandle = state.viewedCreatorHandle ?: state.userSession.handle
                    val creatorAccount = if (state.viewedCreatorHandle == null && state.userSession.isLoggedIn) {
                        state.creatorAccountsByUid[state.userSession.uid]
                            ?: state.creatorAccounts.entries.firstOrNull {
                                it.key.equals(targetHandle, ignoreCase = true)
                            }?.value
                    } else if (targetHandle.isNotBlank()) {
                        state.creatorAccounts.entries.firstOrNull {
                            it.key.equals(targetHandle, ignoreCase = true)
                        }?.value
                    } else {
                        null
                    }
                    val targetCreatorUid = creatorAccount?.uid.orEmpty()
                    val myVideos = remember(state.allVideos, targetHandle, targetCreatorUid, state.viewedCreatorHandle, state.userSession) {
                        if (state.viewedCreatorHandle != null || state.userSession.isLoggedIn) {
                            state.allVideos.filter {
                                !it.isUnderReview && (
                                    (targetCreatorUid.isNotBlank() && it.creatorUid == targetCreatorUid) ||
                                        it.creatorHandle.equals(targetHandle, ignoreCase = true)
                                )
                            }
                        } else {
                            emptyList()
                        }
                    }
                    val creatorGuides = remember(state.publicGuides, targetHandle, targetCreatorUid, state.viewedCreatorHandle, state.userSession) {
                        if (state.viewedCreatorHandle != null || state.userSession.isLoggedIn) {
                            state.publicGuides.filter {
                                (targetCreatorUid.isNotBlank() && it.creatorUid == targetCreatorUid) ||
                                    it.creatorHandle.equals(targetHandle, ignoreCase = true)
                            }
                        } else {
                            emptyList()
                        }
                    }
                    ProfileScreen(
                        userSession = state.userSession,
                        viewedCreatorHandle = state.viewedCreatorHandle,
                        creatorAccount = creatorAccount,
                        savedVideos = state.savedVideos,
                        myVideos = myVideos,
                        likedCount = state.likedVideoIds.size,
                        unreadNotificationsCount = state.unreadNotificationsCount,
                        ratePer1000ViewsUsd = state.ratePer1000ViewsUsd,
                        withdrawalRequests = state.withdrawalRequests,
                        isAdminAccount = state.isAdminAccount,
                        isAdminMode = state.isAdminMode,
                        language = state.language,
                        selectedCountry = state.selectedCountry,
                        strings = strings,
                        onClose = { viewModel.closeProfile() },
                        onOpenVideo = { videoId -> viewModel.jumpToVideo(videoId) },
                        onRemoveSaved = { videoId -> viewModel.toggleSave(videoId) },
                        onRequestSignIn = { viewModel.openAuthModal() },
                        onSignOut = {
                            signOut(
                                credentialManager = credentialManager,
                                scope = scope
                            )
                        },
                        onOpenPackages = { viewModel.openPackagesModal() },
                        onOpenWithdrawModal = { viewModel.openWithdrawModal() },
                        onOpenNotifications = { viewModel.openNotificationsModal() },
                        onEnterAdminMode = {
                            viewModel.enterAdminMode()
                            showToastMessage(strings.adminModeActiveBadge)
                        },
                        onExitAdminMode = {
                            viewModel.exitAdminMode()
                            showToastMessage(strings.adminModeExitedNotice)
                        },
                        onOpenAdminPanel = { viewModel.openAdminPanel() },
                        onOpenTerms = { viewModel.openTermsModal() },
                        onOpenLegalSection = { section -> viewModel.openTermsModal(section) },
                        onOpenEditProfile = { viewModel.openEditProfileModal() },
                        onShareApp = {
                            shareSolveReelsApp(
                                context = context,
                                strings = strings,
                                onCopiedToast = { msg -> showToastMessage(msg) }
                            )
                        },
                        unreadAdminChatCount = state.unreadUserAdminChatCount,
                        onOpenAdminChat = { viewModel.openUserAdminChat() },
                        creatorGuides = creatorGuides,
                        onOpenGuide = { guideId ->
                            viewModel.closeProfile()
                            viewModel.openGuide(guideId)
                        },
                        onShareProfile = { handleToShare ->
                            shareCreatorProfileLink(
                                context = context,
                                handle = handleToShare,
                                strings = strings,
                                onCopiedToast = { msg -> showToastMessage(msg) }
                            )
                        },
                        isFollowingCreator = targetCreatorUid.isNotBlank() &&
                            state.followingUids.contains(targetCreatorUid),
                        onToggleFollowCreator = {
                            if (targetCreatorUid.isNotBlank()) {
                                viewModel.toggleFollowCreator(
                                    targetCreatorUid = targetCreatorUid,
                                    targetCreatorLabel = creatorAccount?.handle ?: targetHandle,
                                    followedToastFormat = strings.followedToastFormat,
                                    unfollowedToastFormat = strings.unfollowedToastFormat,
                                    failedToast = strings.followActionFailedToast
                                )
                            }
                        },
                        onEditReel = { reel -> editingPost = EditablePostTarget.Reel(reel) },
                        onDeleteReel = { reel -> deletingPost = EditablePostTarget.Reel(reel) },
                        onEditGuide = { guide -> editingPost = EditablePostTarget.Guide(guide) },
                        onDeleteGuide = { guide -> deletingPost = EditablePostTarget.Guide(guide) }
                    )
                }

                // Edit Post & Banner Modal (Reel or Guide)
                editingPost?.let { target ->
                    EditPostModal(
                        target = target,
                        language = state.language,
                        trustedDomains = state.trustedDomains,
                        strings = strings,
                        onDismiss = { editingPost = null },
                        onSaveReel = { reel, title, onVideoText, category, country, enableBanner, actionType, productName, priceUsd, rewardText, rewardType, promoCode, bannerUrl ->
                            viewModel.updateOwnReel(
                                reel = reel,
                                title = title,
                                onVideoText = onVideoText,
                                category = category,
                                targetCountry = country,
                                enableBanner = enableBanner,
                                actionType = actionType,
                                productName = productName,
                                priceUsd = priceUsd,
                                rewardText = rewardText,
                                rewardType = rewardType,
                                promoCode = promoCode,
                                bannerUrl = bannerUrl
                            )
                        },
                        onSaveGuide = { guide, title, content, country, enableBanner, actionType, productName, priceUsd, rewardText, rewardType, promoCode, bannerUrl ->
                            viewModel.updateOwnGuide(
                                guide = guide,
                                title = title,
                                content = content,
                                targetCountry = country,
                                enableBanner = enableBanner,
                                actionType = actionType,
                                productName = productName,
                                priceUsd = priceUsd,
                                rewardText = rewardText,
                                rewardType = rewardType,
                                promoCode = promoCode,
                                bannerUrl = bannerUrl
                            )
                        },
                        onSavedToast = { msg -> showToastMessage(msg) }
                    )
                }

                // Delete Post Confirmation Dialog
                deletingPost?.let { target ->
                    DeletePostConfirmDialog(
                        strings = strings,
                        onDismiss = { deletingPost = null },
                        onConfirmDelete = {
                            deletingPost = null
                            when (target) {
                                is EditablePostTarget.Reel -> viewModel.deleteOwnReel(
                                    videoId = target.reel.id,
                                    onSuccess = { showToastMessage(strings.deletePostSuccessToast) },
                                    onError = { showToastMessage(strings.deletePostFailedToast) }
                                )
                                is EditablePostTarget.Guide -> viewModel.deleteOwnGuide(
                                    guideId = target.guide.id,
                                    onSuccess = { showToastMessage(strings.deletePostSuccessToast) },
                                    onError = { showToastMessage(strings.deletePostFailedToast) }
                                )
                            }
                        }
                    )
                }

                // Integrated Search Modal (Videos/Products, SEO Guides & Users/Creators)
                if (state.showSearchModal) {
                    SearchModal(
                        allVideos = state.publicVideos,
                        allGuides = state.publicGuides,
                        creatorAccounts = state.creatorAccounts,
                        language = state.language,
                        strings = strings,
                        onDismiss = { viewModel.closeSearchModal() },
                        onSelectVideo = { videoId -> viewModel.jumpToVideo(videoId) },
                        onSelectGuide = { guideId -> viewModel.openGuide(guideId) },
                        onOpenCreatorProfile = { handle -> viewModel.openCreatorProfile(handle) }
                    )
                }

                // Admin Credits, Top-Up Requests, Reports & Sub-Admins Panel Modal (Super Admin & Sub-Admins)
                if (state.showAdminPanelModal && state.isAdminAccount) {
                    AdminCreditsPanelModal(
                        allVideos = state.allVideos,
                        reports = state.reports,
                        supportRequests = state.supportRequests,
                        withdrawalRequests = state.withdrawalRequests,
                        ratePer1000ViewsUsd = state.ratePer1000ViewsUsd,
                        trustedDomains = state.trustedDomains,
                        creatorAccounts = state.creatorAccounts,
                        creatorAccountsByUid = state.creatorAccountsByUid,
                        isSuperAdmin = state.isSuperAdminAccount,
                        managedUsers = state.managedUsers,
                        adminChatThreads = state.adminChatThreads,
                        unreadAdminChatsCount = state.unreadAdminChatsCount,
                        language = state.language,
                        strings = strings,
                        onDismiss = { viewModel.closeAdminPanel() },
                        onOpenAdminChat = { targetUid -> viewModel.openAdminChatAsAdmin(targetUid) },
                        onAddCredits = { handle, amount ->
                            viewModel.adminAddCredits(handle, amount)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onToggleVip = { handle ->
                            viewModel.adminActivateVip(handle)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onUnbanCreator = { handle ->
                            viewModel.adminUnbanCreator(handle)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onRechargeAndReactivate = { videoId, handle ->
                            viewModel.adminRechargeAndReactivateVideo(videoId, handle)
                            showToastMessage(strings.adminBannerReactivatedNotice)
                        },
                        onDeleteReportedVideo = { videoId ->
                            viewModel.adminDeleteVideo(videoId)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onBanReportedCreator = { videoId, handle ->
                            viewModel.adminDeleteVideoAndBanCreator(videoId, handle)
                            showToastMessage(strings.adminReportBannedDeletedNotice)
                        },
                        onDismissReportsAndRestore = { videoId ->
                            viewModel.adminDismissReportsAndRestoreVideo(videoId)
                            showToastMessage(strings.adminReportRestoredNotice)
                        },
                        onFulfillRequestCredits = { requestId, creatorUid, creatorHandle, amount ->
                            viewModel.adminFulfillSupportRequestCredits(
                                requestId = requestId,
                                creatorUid = creatorUid,
                                creatorHandle = creatorHandle,
                                amount = amount
                            )
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onFulfillRequestVip = { requestId, creatorUid, creatorHandle ->
                            viewModel.adminFulfillSupportRequestVip(
                                requestId = requestId,
                                creatorUid = creatorUid,
                                creatorHandle = creatorHandle
                            )
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onReplyToSupportRequest = { requestId, creatorUid, creatorHandle, replyText ->
                            viewModel.adminReplyToSupportRequest(
                                requestId = requestId,
                                creatorUid = creatorUid,
                                creatorHandle = creatorHandle,
                                replyText = replyText
                            )
                        },
                        onToggleUserAdmin = { targetUid, targetEmail, label, makeAdmin ->
                            viewModel.superAdminSetUserAdminStatus(
                                targetUid = targetUid,
                                targetEmail = targetEmail,
                                makeAdmin = makeAdmin,
                                onSuccess = {
                                    val fmt = if (makeAdmin) {
                                        strings.adminPromotedNoticeFormat
                                    } else {
                                        strings.adminRevokedNoticeFormat
                                    }
                                    showToastMessage(String.format(java.util.Locale.US, fmt, label))
                                }
                            )
                        },
                        onSaveViewsRate = { newRate ->
                            viewModel.adminUpdateRatePer1000Views(newRate) { res ->
                                res.onSuccess {
                                    showToastMessage(strings.adminViewsRateSavedNotice)
                                }.onFailure { err ->
                                    showToastMessage(err.localizedMessage ?: "Failed to update rate")
                                }
                            }
                        },
                        onAddTrustedDomain = { domain, category ->
                            viewModel.adminAddTrustedDomain(domain, category) { res ->
                                res.onSuccess { clean ->
                                    showToastMessage(
                                        String.format(
                                            java.util.Locale.US,
                                            strings.adminDomainAddedNoticeFormat,
                                            clean
                                        )
                                    )
                                }.onFailure { err ->
                                    showToastMessage(err.localizedMessage ?: strings.adminDomainInvalidError)
                                }
                            }
                        },
                        onRemoveTrustedDomain = { domain, category ->
                            viewModel.adminRemoveTrustedDomain(domain, category) { res ->
                                res.onSuccess {
                                    showToastMessage(strings.adminDomainRemovedNotice)
                                }.onFailure { err ->
                                    showToastMessage(err.localizedMessage ?: "Failed to remove domain")
                                }
                            }
                        },
                        onUploadTransferProofSuspend = viewModel::uploadWithdrawalImage,
                        onConfirmWithdrawalPayoutSuspend = viewModel::adminConfirmWithdrawalPayout,
                        onAdminReplySentNotice = {
                            showToastMessage(strings.adminReplySentNotice)
                        },
                        onAdminPayoutConfirmedNotice = {
                            showToastMessage(strings.adminPayoutConfirmedNotice)
                        },
                        onAdminRateErrorNotice = { msg ->
                            showToastMessage(msg)
                        },
                        onCopiedNotice = { msg ->
                            showToastMessage(msg)
                        }
                    )
                }

                // Creator Views Earnings Withdrawal Bottom Sheet
                if (state.showWithdrawModal && state.userSession.isLoggedIn) {
                    val ownCreatorAccount = state.creatorAccountsByUid[state.userSession.uid]
                        ?: state.creatorAccounts[state.userSession.handle]
                    WithdrawEarningsModal(
                        availableBalanceUsd = ownCreatorAccount?.viewsEarnings ?: 0.0,
                        language = state.language,
                        strings = strings,
                        onDismiss = { viewModel.closeWithdrawModal() },
                        onUploadAttachmentImageSuspend = viewModel::uploadWithdrawalImage,
                        onSubmitWithdrawSuspend = viewModel::submitWithdrawalRequest,
                        onWithdrawSuccess = { msg -> showToastMessage(msg) },
                        unreadAdminChatCount = state.unreadUserAdminChatCount,
                        onOpenAdminChat = { viewModel.openUserAdminChat() }
                    )
                }

                // Click Packages & In-App Support / Receipt Bottom Sheet
                if (state.showPackagesModal) {
                    val ownCreatorAccount = if (state.userSession.isLoggedIn) {
                        state.creatorAccountsByUid[state.userSession.uid]
                            ?: state.creatorAccounts[state.userSession.handle]
                    } else null
                    PackagesModal(
                        isLoggedIn = state.userSession.isLoggedIn,
                        userHandle = state.userSession.handle,
                        creatorAccount = ownCreatorAccount,
                        language = state.language,
                        strings = strings,
                        onDismiss = { viewModel.closePackagesModal() },
                        onRequestSignIn = { viewModel.openAuthModal() },
                        onUploadReceiptSuspend = viewModel::uploadReceiptImage,
                        onSubmitSupportRequestSuspend = viewModel::submitSupportRequest,
                        onRequestSentSuccess = { message -> showToastMessage(message) },
                        onCopiedNotice = { message -> showToastMessage(message) },
                        onEmailFallback = {
                            showToastMessage(strings.gmailFallbackNotice)
                        },
                        unreadAdminChatCount = state.unreadUserAdminChatCount,
                        onOpenAdminChat = { viewModel.openUserAdminChat() }
                    )
                }

                // Creator Recharge & Activation Notifications Bottom Sheet
                if (state.showNotificationsModal) {
                    NotificationsModal(
                        userSession = state.userSession,
                        notifications = state.currentUserNotifications,
                        language = state.language,
                        strings = strings,
                        onDismiss = { viewModel.closeNotificationsModal() },
                        onMarkAllRead = { viewModel.markCurrentUserNotificationsRead() },
                        onRequestSignIn = {
                            viewModel.closeNotificationsModal()
                            viewModel.openAuthModal()
                        },
                        onCopiedNotice = { message -> showToastMessage(message) }
                    )
                }

                // Admin Quick Controls Sheet (Floating Shield Menu)
                val activeAdminVideo = state.activeAdminVideo
                if (activeAdminVideo != null && state.isAdminAccount && state.isAdminMode) {
                    AdminQuickControlSheet(
                        video = activeAdminVideo,
                        language = state.language,
                        strings = strings,
                        onDismiss = { viewModel.closeAdminControls() },
                        onToggleBanner = {
                            viewModel.adminToggleBanner(activeAdminVideo.id)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onToggleManualVerify = {
                            viewModel.adminToggleManualVerify(activeAdminVideo.id)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onTogglePin = {
                            viewModel.adminTogglePin(activeAdminVideo.id)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onDeleteVideo = {
                            viewModel.adminDeleteVideo(activeAdminVideo.id)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onBanCreator = {
                            viewModel.adminBanCreator(activeAdminVideo.creatorHandle, activeAdminVideo.creatorUid)
                            showToastMessage(strings.adminActionDoneNotice)
                        },
                        onOpenCreditsPanel = {
                            viewModel.openAdminPanel()
                        }
                    )
                }

                // Product Bottom Sheet
                val activeSheetVideo = state.activeProductSheetVideo
                if (activeSheetVideo != null) {
                    ProductBottomSheet(
                        video = activeSheetVideo,
                        selectedCountry = state.selectedCountry,
                        language = state.language,
                        strings = strings,
                        hasAlreadyClicked = state.clickedVideoIds.contains(activeSheetVideo.id),
                        onDismiss = { viewModel.closeProductSheet() },
                        onOpenInAppBrowser = {
                            viewModel.openInAppBrowserAndTrackClick(activeSheetVideo.id)
                        },
                        onContactAdvertiser = {
                            viewModel.recordBannerClickOnly(activeSheetVideo.id)
                        },
                        onCopiedContactNotice = { msg ->
                            showToastMessage(msg)
                        },
                        trustedDomains = state.trustedDomains
                    )
                }

                // Comments Bottom Sheet with Smart Spam & Link Filter
                val activeCommentsVideo = state.activeCommentsVideo
                if (activeCommentsVideo != null) {
                    CommentsBottomSheet(
                        video = activeCommentsVideo,
                        comments = state.activeComments,
                        userSession = state.userSession,
                        language = state.language,
                        strings = strings,
                        onDismiss = { viewModel.closeCommentsSheet() },
                        onToggleCommentLike = { commentId ->
                            viewModel.toggleCommentLike(activeCommentsVideo.id, commentId)
                        },
                        onSubmitComment = { text ->
                            viewModel.submitComment(activeCommentsVideo.id, text)
                        },
                        onRequestSignIn = { viewModel.openAuthModal() }
                    )
                }

                // Video Reporting Bottom Sheet
                val activeReportVideo = state.activeReportVideo
                if (activeReportVideo != null) {
                    ReportVideoBottomSheet(
                        video = activeReportVideo,
                        hasAlreadyReported = state.hasCurrentUserReported(activeReportVideo.id),
                        language = state.language,
                        strings = strings,
                        onDismiss = { viewModel.closeReportSheet() },
                        onSubmitReport = { reason ->
                            viewModel.submitVideoReport(activeReportVideo.id, reason) { submitted ->
                                showToastMessage(
                                    if (submitted) strings.reportThankYouNotice else strings.reportAlreadySubmittedNotice
                                )
                            }
                        }
                    )
                }

                // In-App Browser Overlay
                val activeBrowserVideo = state.activeBrowserVideo
                if (activeBrowserVideo != null) {
                    InAppBrowserSheet(
                        video = activeBrowserVideo,
                        selectedCountry = state.selectedCountry,
                        language = state.language,
                        strings = strings,
                        trustedDomains = state.trustedDomains,
                        onClose = { viewModel.closeInAppBrowser() }
                    )
                }

                // Create Post Modal (Cloudinary Direct Upload + Firestore Save)
                if (state.showCreatePostModal) {
                    CreatePostModal(
                        language = state.language,
                        defaultCountry = state.selectedCountry,
                        dailyQuota = state.currentDailyUploadQuota,
                        trustedDomains = state.trustedDomains,
                        strings = strings,
                        onDismiss = { viewModel.dismissCreatePostModal() },
                        onUpgradeToVip = {
                            viewModel.dismissCreatePostModal()
                            viewModel.openPackagesModal()
                        },
                        onPublishSuspend = viewModel::uploadAndPublishReel,
                        onPublishedSuccess = {
                            showToastMessage(strings.publishedSuccess)
                        }
                    )
                }

                // Edit Profile Modal (Cloudinary Avatar Upload + Firestore Propagation)
                if (state.showEditProfileModal && state.userSession.isLoggedIn) {
                    EditProfileModal(
                        userSession = state.userSession,
                        strings = strings,
                        onDismiss = { viewModel.closeEditProfileModal() },
                        onSaveProfileSuspend = viewModel::updateProfile,
                        onProfileSaved = {
                            showToastMessage(strings.profileUpdatedSuccess)
                        }
                    )
                }

                // Guide Article Reader Overlay (Dynamic SEO Title + Mid/End Smart Banners)
                val activeGuide = state.activeGuide
                if (activeGuide != null) {
                    val guideCreator = state.creatorAccountsByUid[activeGuide.creatorUid]
                        ?: state.creatorAccounts[activeGuide.creatorHandle]
                    GuideReaderModal(
                        guide = activeGuide,
                        bannerAvailable = isGuideBannerAvailableToViewers(activeGuide, guideCreator),
                        trustedDomains = state.trustedDomains,
                        isAdminMode = state.isAdminMode,
                        language = state.language,
                        selectedCountry = state.selectedCountry,
                        strings = strings,
                        onClose = { viewModel.closeGuide() },
                        onOpenBannerSheet = { viewModel.openGuideBannerSheet(activeGuide.id) },
                        onShareGuide = { canonicalUrl ->
                            viewModel.incrementGuideShareCount(activeGuide.id)
                            val shareText = String.format(
                                java.util.Locale.US,
                                strings.guideShareMessageTemplate,
                                activeGuide.title,
                                canonicalUrl
                            )
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            context.startActivity(
                                Intent.createChooser(sendIntent, strings.guideShareChooserTitle)
                            )
                        },
                        onAdminDelete = {
                            viewModel.adminDeleteGuide(activeGuide.id)
                            showToastMessage(strings.guideDeleteConfirmNotice)
                        },
                        onOpenLegalSection = { section -> viewModel.openTermsModal(section) },
                        onCopiedNotice = { msg -> showToastMessage(msg) }
                    )
                }

                // Guide Banner Product Sheet (Reuses exact same banner engine & sheet)
                val activeGuideSheet = state.activeGuideBannerSheet
                if (activeGuideSheet != null) {
                    ProductBottomSheet(
                        video = activeGuideSheet.toBannerPreviewReelVideo(),
                        selectedCountry = state.selectedCountry,
                        language = state.language,
                        strings = strings,
                        hasAlreadyClicked = state.clickedGuideIds.contains(activeGuideSheet.id),
                        onDismiss = { viewModel.closeGuideBannerSheet() },
                        onOpenInAppBrowser = {
                            viewModel.openGuideInAppBrowserAndTrackClick(activeGuideSheet.id)
                        },
                        onContactAdvertiser = {
                            viewModel.recordGuideBannerClickOnly(activeGuideSheet.id)
                        },
                        onCopiedContactNotice = { msg -> showToastMessage(msg) },
                        trustedDomains = state.trustedDomains
                    )
                }

                // Guide Banner In-App Browser Overlay
                val activeGuideBrowser = state.activeGuideBrowser
                if (activeGuideBrowser != null) {
                    InAppBrowserSheet(
                        video = activeGuideBrowser.toBannerPreviewReelVideo(),
                        selectedCountry = state.selectedCountry,
                        language = state.language,
                        strings = strings,
                        trustedDomains = state.trustedDomains,
                        onClose = { viewModel.closeGuideInAppBrowser() }
                    )
                }

                // Post Type Chooser (Reel vs SEO Guide)
                if (state.showPostTypeChooser) {
                    PostTypeChooserDialog(
                        strings = strings,
                        onDismiss = { viewModel.dismissPostTypeChooser() },
                        onSelectReel = { viewModel.choosePostTypeReel() },
                        onSelectGuide = { viewModel.choosePostTypeGuide() }
                    )
                }

                // Create SEO Guide Modal
                if (state.showCreateGuideModal) {
                    CreateGuideModal(
                        language = state.language,
                        defaultCountry = state.selectedCountry,
                        trustedDomains = state.trustedDomains,
                        strings = strings,
                        onDismiss = { viewModel.dismissCreateGuideModal() },
                        onPublishSuspend = viewModel::uploadAndPublishGuide,
                        onPublishedSuccess = {
                            showToastMessage(strings.guidePublishedSuccess)
                        }
                    )
                }

                // Terms & Privacy Modal
                if (state.showAuthModal && user == null) {
                    GoogleSignInModal(
                        strings = strings,
                        onDismiss = { viewModel.dismissAuthModal() },
                        onOpenTerms = { viewModel.openTermsModal() },
                        onAuthSuccess = { viewModel.dismissAuthModal() }
                    )
                }

                if (state.showTermsModal) {
                    TermsAndPrivacyModal(
                        strings = strings,
                        initialSection = state.activeLegalSection,
                        onDismiss = { viewModel.closeTermsModal() },
                        onCopiedNotice = { msg -> showToastMessage(msg) }
                    )
                }

                // Direct Admin-User Messaging Screen (Strictly Admin <-> Single Member)
                val activeChatUserId = state.activeAdminChatUserId
                if (activeChatUserId != null && state.userSession.isLoggedIn) {
                    val isAdminChatSender = state.activeAdminChatAsAdmin && state.isAdminAccount
                    val threadMeta = state.adminChatThreads.find { it.userId == activeChatUserId }
                        ?: state.myAdminChatThread?.takeIf { it.userId == activeChatUserId }
                    val creatorMeta = state.creatorAccountsByUid[activeChatUserId]
                    val managedMeta = state.managedUsers.find { it.uid == activeChatUserId }

                    val peerHandle = threadMeta?.userHandle?.ifBlank { null }
                        ?: creatorMeta?.handle?.ifBlank { null }
                        ?: managedMeta?.handle?.ifBlank { null }
                        ?: state.userSession.handle
                    val peerName = threadMeta?.userDisplayName?.ifBlank { null }
                        ?: creatorMeta?.displayName?.ifBlank { null }
                        ?: managedMeta?.displayName?.ifBlank { null }
                        ?: peerHandle
                    val peerInitials = threadMeta?.userAvatarInitials?.ifBlank { null }
                        ?: creatorMeta?.avatarInitials?.ifBlank { null }
                        ?: peerName.removePrefix("@").take(2).uppercase().ifBlank { "SR" }
                    val peerAvatar = threadMeta?.userAvatarUrl?.ifBlank { null }
                        ?: creatorMeta?.avatarUrl?.ifBlank { null }
                        ?: managedMeta?.avatarUrl.orEmpty()

                    AdminDirectChatModal(
                        isAdminSender = isAdminChatSender,
                        peerDisplayName = peerName,
                        peerHandle = peerHandle,
                        peerAvatarInitials = peerInitials,
                        peerAvatarUrl = peerAvatar,
                        messages = state.activeAdminChatMessages,
                        strings = strings,
                        onClose = { viewModel.closeAdminChat() },
                        onUploadImageSuspend = viewModel::uploadAdminChatImage,
                        onSendMessageSuspend = { text, imageUrl ->
                            viewModel.sendAdminChatMessage(
                                targetUserId = activeChatUserId,
                                text = text,
                                imageUrl = imageUrl,
                                asAdmin = isAdminChatSender
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomReelsDock(
    activeMainTab: MainFeedTab,
    reelsTabLabel: String,
    guidesTabLabel: String,
    isLoggedIn: Boolean,
    handle: String,
    profileLabel: String,
    savedCount: Int,
    unreadNotificationsCount: Int,
    createPostLabel: String,
    onSelectTab: (MainFeedTab) -> Unit,
    onCreateClick: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xEC0B0E16),
        border = BorderStroke(1.dp, BorderSubtle),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Reels Tab
            Surface(
                onClick = { onSelectTab(MainFeedTab.REELS) },
                shape = RoundedCornerShape(14.dp),
                color = if (activeMainTab == MainFeedTab.REELS) MintAccent.copy(alpha = 0.16f) else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .weight(1f)
                    .testTag("bottom_tab_reels")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = reelsTabLabel,
                        tint = if (activeMainTab == MainFeedTab.REELS) MintAccent else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = reelsTabLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeMainTab == MainFeedTab.REELS) MintAccent else TextSecondary,
                        fontWeight = if (activeMainTab == MainFeedTab.REELS) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            // Guides Tab
            Surface(
                onClick = { onSelectTab(MainFeedTab.GUIDES) },
                shape = RoundedCornerShape(14.dp),
                color = if (activeMainTab == MainFeedTab.GUIDES) AmberHighlight.copy(alpha = 0.18f) else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .weight(1.1f)
                    .testTag("bottom_tab_guides")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = guidesTabLabel,
                        tint = if (activeMainTab == MainFeedTab.GUIDES) AmberHighlight else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = guidesTabLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeMainTab == MainFeedTab.GUIDES) AmberHighlight else TextSecondary,
                        fontWeight = if (activeMainTab == MainFeedTab.GUIDES) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            // (+) Create Button
            Surface(
                onClick = onCreateClick,
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("create_post_fab")
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(listOf(CoralPrimary, Color(0xFFFF7A59))),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = createPostLabel,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Profile Pill
            Surface(
                onClick = onOpenProfile,
                shape = RoundedCornerShape(16.dp),
                color = if (isLoggedIn) SurfaceElevated else SurfaceGlass,
                border = BorderStroke(
                    1.dp,
                    if (savedCount > 0) AmberHighlight.copy(alpha = 0.55f)
                    else if (isLoggedIn) MintAccent.copy(alpha = 0.45f)
                    else BorderSubtle
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .weight(1f)
                    .testTag("open_profile_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = when {
                            unreadNotificationsCount > 0 -> Icons.Rounded.Notifications
                            savedCount > 0 -> Icons.Rounded.Bookmark
                            else -> Icons.Rounded.PersonOutline
                        },
                        contentDescription = profileLabel,
                        tint = when {
                            unreadNotificationsCount > 0 -> CoralPrimary
                            savedCount > 0 -> AmberHighlight
                            isLoggedIn -> MintAccent
                            else -> TextSecondary
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isLoggedIn) handle else profileLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLoggedIn) MintAccent else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .weight(1f, fill = false)
                    )
                    if (unreadNotificationsCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = CoralPrimary,
                            modifier = Modifier.padding(start = 3.dp)
                        ) {
                            Text(
                                text = unreadNotificationsCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    } else if (savedCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = AmberHighlight.copy(alpha = 0.2f),
                            modifier = Modifier.padding(start = 3.dp)
                        ) {
                            Text(
                                text = savedCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberHighlight,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedLoadingState(label: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(color = MintAccent)
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyFeedState(
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = SurfaceDark,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VideoLibrary,
                    contentDescription = null,
                    tint = MintAccent,
                    modifier = Modifier
                        .padding(20.dp)
                        .size(40.dp)
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(text = actionLabel)
            }
        }
    }
}

private fun shareSolveReelsApp(
    context: Context,
    strings: AppStrings,
    onCopiedToast: (String) -> Unit
) {
    val shareMessage = String.format(
        java.util.Locale.US,
        strings.shareAppMessageTemplate,
        SOLVEREELS_MEDIAFIRE_URL
    )
    try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, shareMessage)
            type = "text/plain"
        }
        val chooser = Intent.createChooser(sendIntent, strings.shareAppChooserTitle)
        context.startActivity(chooser)
    } catch (_: Exception) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("SolveReels", SOLVEREELS_MEDIAFIRE_URL))
        onCopiedToast(strings.appLinkCopiedToast)
    }
}

private fun shareCreatorProfileLink(
    context: Context,
    handle: String,
    strings: AppStrings,
    onCopiedToast: (String) -> Unit
) {
    val cleanHandle = handle.trim().let { if (it.startsWith("@")) it else "@$it" }
    val profileUrl = buildCreatorProfileShareUrl(cleanHandle)
    val shareMessage = String.format(
        java.util.Locale.US,
        strings.shareProfileMessageTemplate,
        cleanHandle,
        profileUrl
    )
    try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, shareMessage)
            type = "text/plain"
        }
        val chooser = Intent.createChooser(sendIntent, strings.shareProfileChooserTitle)
        context.startActivity(chooser)
    } catch (_: Exception) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("SolveReels Profile", profileUrl))
        onCopiedToast(strings.shareProfileCopiedToast)
    }
}

