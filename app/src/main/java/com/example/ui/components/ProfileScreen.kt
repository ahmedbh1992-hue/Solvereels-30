package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.ActionType
import com.example.model.AppLanguage
import com.example.model.CreatorAccount
import com.example.model.DEFAULT_RATE_PER_1000_VIEWS_USD
import com.example.model.GuideArticle
import com.example.model.LegalSection
import com.example.model.MIN_WITHDRAWAL_USD
import com.example.model.ReelVideo
import com.example.model.TargetCountry
import com.example.model.UserSession
import com.example.model.WithdrawalRequest
import com.example.model.WithdrawalStatus
import com.example.model.deriveAvatarInitials
import com.example.model.formatLocalPrice
import com.example.model.formatUsdEarnings
import com.example.model.isFreeQuotaExhausted
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

private enum class ProfileTab {
    SAVED,
    MY_REELS
}

@Composable
fun ProfileScreen(
    userSession: UserSession,
    viewedCreatorHandle: String?,
    creatorAccount: CreatorAccount?,
    savedVideos: List<ReelVideo>,
    myVideos: List<ReelVideo>,
    likedCount: Int,
    unreadNotificationsCount: Int,
    ratePer1000ViewsUsd: Double = DEFAULT_RATE_PER_1000_VIEWS_USD,
    withdrawalRequests: List<WithdrawalRequest> = emptyList(),
    isAdminAccount: Boolean = false,
    isAdminMode: Boolean,
    language: AppLanguage,
    selectedCountry: TargetCountry,
    strings: AppStrings,
    onClose: () -> Unit,
    onOpenVideo: (String) -> Unit,
    onRemoveSaved: (String) -> Unit,
    onRequestSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onOpenPackages: () -> Unit,
    onOpenWithdrawModal: () -> Unit = {},
    onOpenNotifications: () -> Unit,
    onEnterAdminMode: () -> Unit = {},
    onExitAdminMode: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenLegalSection: (LegalSection) -> Unit = { onOpenTerms() },
    onOpenEditProfile: () -> Unit = {},
    onShareApp: () -> Unit = {},
    unreadAdminChatCount: Int = 0,
    onOpenAdminChat: () -> Unit = {},
    creatorGuides: List<GuideArticle> = emptyList(),
    onOpenGuide: (String) -> Unit = {},
    onShareProfile: (String) -> Unit = {},
    isFollowingCreator: Boolean = false,
    onToggleFollowCreator: () -> Unit = {},
    onEditReel: (ReelVideo) -> Unit = {},
    onDeleteReel: (ReelVideo) -> Unit = {},
    onEditGuide: (GuideArticle) -> Unit = {},
    onDeleteGuide: (GuideArticle) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isOwnProfile = viewedCreatorHandle == null
    var activeTab by remember(viewedCreatorHandle) {
        mutableStateOf(if (isOwnProfile) ProfileTab.SAVED else ProfileTab.MY_REELS)
    }
    var previewProofUrl by remember { mutableStateOf<String?>(null) }

    val ownWithdrawals = remember(withdrawalRequests, userSession.uid) {
        if (userSession.uid.isBlank()) emptyList()
        else withdrawalRequests.filter { it.creatorUid == userSession.uid }
    }

    val exhaustedVideos = remember(myVideos, creatorAccount) {
        myVideos.filter { isFreeQuotaExhausted(it, creatorAccount) }
    }

    BackHandler(onBack = onClose)

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeLabel,
                        tint = TextPrimary
                    )
                }

                Text(
                    text = viewedCreatorHandle ?: strings.profileTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                if (isOwnProfile) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("profile_notifications_bell")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(
                                            containerColor = CoralPrimary,
                                            contentColor = Color.White
                                        ) {
                                            Text(text = unreadNotificationsCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = strings.notificationsTitle,
                                    tint = if (unreadNotificationsCount > 0) AmberHighlight else TextPrimary
                                )
                            }
                        }

                        if (userSession.isLoggedIn) {
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("profile_sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = strings.signOutLabel,
                                    tint = TextSecondary
                                )
                            }
                        } else {
                            Surface(
                                onClick = onRequestSignIn,
                                shape = RoundedCornerShape(14.dp),
                                color = CoralPrimary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("profile_top_sign_in_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Login,
                                        contentDescription = strings.signInFromProfileButton,
                                        tint = CoralPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.signInFromProfileButton,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CoralPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("profile_reels_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // User Card & Stats
                item {
                    ProfileHeaderCard(
                        isOwnProfile = isOwnProfile,
                        viewedCreatorHandle = viewedCreatorHandle,
                        userSession = userSession,
                        creatorAccount = creatorAccount,
                        savedCount = savedVideos.size,
                        likedCount = likedCount,
                        myReelsCount = myVideos.size,
                        strings = strings,
                        onRequestSignIn = onRequestSignIn,
                        onOpenEditProfile = onOpenEditProfile,
                        onOpenPackages = onOpenPackages
                    )
                }

                // Follow / Unfollow Button when visiting another creator's profile
                if (!isOwnProfile && creatorAccount?.uid?.isNotBlank() == true &&
                    creatorAccount.uid != userSession.uid
                ) {
                    item {
                        Button(
                            onClick = onToggleFollowCreator,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowingCreator) {
                                    MintAccent.copy(alpha = 0.18f)
                                } else {
                                    CoralPrimary
                                },
                                contentColor = if (isFollowingCreator) MintAccent else Color.White
                            ),
                            border = if (isFollowingCreator) {
                                BorderStroke(1.2.dp, MintAccent.copy(alpha = 0.7f))
                            } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_follow_button")
                        ) {
                            Text(
                                text = if (isFollowingCreator) strings.followingButtonLabel else strings.followButtonLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Share Creator Profile Link Button (Visible on own signed-in profile AND visited creator profiles)
                val profileHandleToShare = viewedCreatorHandle ?: userSession.handle
                if (!isOwnProfile || (userSession.isLoggedIn && profileHandleToShare.isNotBlank())) {
                    item {
                        Button(
                            onClick = { onShareProfile(profileHandleToShare) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoralPrimary.copy(alpha = 0.16f),
                                contentColor = CoralPrimary
                            ),
                            border = BorderStroke(1.2.dp, CoralPrimary.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_share_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.shareProfileButtonLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Share App with Friends Button (Right below Profile Card)
                item {
                    OutlinedButton(
                        onClick = onShareApp,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, MintAccent.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MintAccent.copy(alpha = 0.1f),
                            contentColor = MintAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_share_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.shareAppButtonLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Direct Support Chat with Admin Button (Own Profile only)
                if (isOwnProfile) {
                    item {
                        Button(
                            onClick = onOpenAdminChat,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberHighlight.copy(alpha = 0.16f),
                                contentColor = AmberHighlight
                            ),
                            border = BorderStroke(1.2.dp, AmberHighlight.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_chat_with_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.chatWithAdminButton,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (unreadAdminChatCount > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = CoralPrimary,
                                    modifier = Modifier.testTag("profile_admin_chat_unread_badge")
                                ) {
                                    Text(
                                        text = unreadAdminChatCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Creator Views Earnings Wallet Card (Own Profile when signed in)
                if (isOwnProfile && userSession.isLoggedIn) {
                    item {
                        ProfileViewsEarningsCard(
                            totalViews = creatorAccount?.totalViews ?: 0L,
                            viewsEarnings = creatorAccount?.viewsEarnings ?: 0.0,
                            ratePer1000ViewsUsd = ratePer1000ViewsUsd,
                            ownWithdrawals = ownWithdrawals,
                            language = language,
                            strings = strings,
                            onWithdrawClick = onOpenWithdrawModal,
                            onPreviewProof = { url -> previewProofUrl = url }
                        )
                    }
                }

                // Free 25-Click Exhaustion Alert Banner (Own Profile)
                if (isOwnProfile && exhaustedVideos.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ErrorRed.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("free_quota_exhausted_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.freeQuotaExhaustedAlert,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ErrorRed,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = onOpenPackages,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CoralPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("exhausted_top_up_button")
                                ) {
                                    Text(
                                        text = strings.topUpCreditsButton,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Admin Panel & Exit Admin Mode (Visible ONLY to verified Admin Account)
                if (isOwnProfile && isAdminAccount) {
                    if (isAdminMode) {
                        item {
                            ProfileAdminControlsCard(
                                strings = strings,
                                onOpenAdminPanel = onOpenAdminPanel,
                                onExitAdminMode = onExitAdminMode
                            )
                        }
                    } else {
                        item {
                            OutlinedButton(
                                onClick = onEnterAdminMode,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberHighlight),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_enter_admin_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.adminModeActiveBadge,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Segmented Tabs (only on own profile; other creator shows their reels directly)
                if (isOwnProfile) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileTabButton(
                                selected = activeTab == ProfileTab.SAVED,
                                icon = Icons.Rounded.Bookmark,
                                label = "${strings.savedTabLabel} (${savedVideos.size})",
                                activeColor = AmberHighlight,
                                testTag = "profile_tab_saved",
                                onClick = { activeTab = ProfileTab.SAVED },
                                modifier = Modifier.weight(1f)
                            )
                            ProfileTabButton(
                                selected = activeTab == ProfileTab.MY_REELS,
                                icon = Icons.Rounded.VideoLibrary,
                                label = "${strings.myReelsTabLabel} (${myVideos.size})",
                                activeColor = MintAccent,
                                testTag = "profile_tab_my_reels",
                                onClick = { activeTab = ProfileTab.MY_REELS },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                val displayedList = if (!isOwnProfile || activeTab == ProfileTab.MY_REELS) {
                    myVideos
                } else {
                    savedVideos
                }

                if (displayedList.isEmpty()) {
                    item {
                        ProfileEmptyState(
                            isSavedTab = isOwnProfile && activeTab == ProfileTab.SAVED,
                            title = if (isOwnProfile && activeTab == ProfileTab.SAVED) {
                                strings.noSavedReelsTitle
                            } else {
                                strings.noMyReelsTitle
                            },
                            body = if (isOwnProfile && activeTab == ProfileTab.SAVED) {
                                strings.noSavedReelsBody
                            } else {
                                strings.noMyReelsBody
                            },
                            actionLabel = strings.browseReelsButton,
                            onAction = onClose,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    items(
                        items = displayedList,
                        key = { it.id }
                    ) { video ->
                        val canManagePost = (isOwnProfile && activeTab == ProfileTab.MY_REELS && userSession.isLoggedIn) ||
                            (isAdminMode && video.creatorUid.isNotBlank())
                        ProfileReelCard(
                            video = video,
                            isSavedTab = isOwnProfile && activeTab == ProfileTab.SAVED,
                            showQuotaMeter = isOwnProfile && activeTab == ProfileTab.MY_REELS,
                            showOwnerOptions = canManagePost,
                            creatorAccount = creatorAccount,
                            language = language,
                            selectedCountry = selectedCountry,
                            strings = strings,
                            onClick = { onOpenVideo(video.id) },
                            onRemoveSaved = { onRemoveSaved(video.id) },
                            onOpenPackages = onOpenPackages,
                            onEdit = { onEditReel(video) },
                            onDelete = { onDeleteReel(video) }
                        )
                    }
                }

                // Creator's published SEO guides/posts (when viewing a creator profile or My Reels tab)
                if ((!isOwnProfile || activeTab == ProfileTab.MY_REELS) && creatorGuides.isNotEmpty()) {
                    item {
                        Text(
                            text = "${strings.profileGuidesSectionTitle} (${creatorGuides.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MintAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(
                        items = creatorGuides,
                        key = { "profile_guide_${it.id}" }
                    ) { guide ->
                        Surface(
                            onClick = { onOpenGuide(guide.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceDark,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_guide_card_${guide.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = guide.coverImageUrl,
                                    contentDescription = guide.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SurfaceElevated)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = guide.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val bannerLabel = guide.affiliateBanner?.localizedProductName(language)
                                    if (!bannerLabel.isNullOrBlank()) {
                                        Text(
                                            text = "🛍️ $bannerLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AmberHighlight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Text(
                                            text = guide.seoMetaDescription,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Visibility,
                                            contentDescription = strings.viewsLabelDesc,
                                            tint = MintAccent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = String.format(
                                                java.util.Locale.US,
                                                strings.viewsCountFormat,
                                                formatCompactCount(guide.views)
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MintAccent,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                                val canManageGuide = (isOwnProfile && activeTab == ProfileTab.MY_REELS && userSession.isLoggedIn) ||
                                    (isAdminMode && guide.creatorUid.isNotBlank())
                                if (canManageGuide) {
                                    PostOptionsMenuButton(
                                        strings = strings,
                                        testTagPrefix = "profile_guide_${guide.id}",
                                        onEdit = { onEditGuide(guide) },
                                        onDelete = { onDeleteGuide(guide) }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    LegalLinksFooter(
                        strings = strings,
                        onOpenSection = onOpenLegalSection
                    )
                }
            }
        }
    }

    val proofUrl = previewProofUrl
    if (!proofUrl.isNullOrBlank()) {
        Dialog(
            onDismissRequest = { previewProofUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE000000))
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = proofUrl,
                    contentDescription = strings.viewPaymentProofButton,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
                IconButton(
                    onClick = { previewProofUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .testTag("profile_proof_preview_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileHeaderCard(
    isOwnProfile: Boolean,
    viewedCreatorHandle: String?,
    userSession: UserSession,
    creatorAccount: CreatorAccount?,
    savedCount: Int,
    likedCount: Int,
    myReelsCount: Int,
    strings: AppStrings,
    onRequestSignIn: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenPackages: () -> Unit
) {
    val displayHandle = viewedCreatorHandle
        ?: if (userSession.isLoggedIn) userSession.handle else strings.guestBadge
    val displayTitle = when {
        viewedCreatorHandle != null -> creatorAccount?.displayName?.ifBlank { viewedCreatorHandle } ?: viewedCreatorHandle
        userSession.isLoggedIn -> userSession.displayName.ifBlank { userSession.handle }
        else -> strings.guestBadge
    }
    val avatarUrl = when {
        isOwnProfile && userSession.isLoggedIn ->
            userSession.avatarUrl.ifBlank { creatorAccount?.avatarUrl.orEmpty() }
        viewedCreatorHandle != null ->
            creatorAccount?.avatarUrl.orEmpty()
        else -> ""
    }
    val initials = deriveAvatarInitials(displayTitle, displayHandle)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CoralPrimary, AmberHighlight))),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = displayTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("profile_avatar_image")
                        )
                    } else if (initials.isNotBlank() && (viewedCreatorHandle != null || userSession.isLoggedIn)) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isOwnProfile && userSession.isLoggedIn) {
                            Surface(
                                onClick = onOpenEditProfile,
                                shape = RoundedCornerShape(10.dp),
                                color = MintAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_profile_button")
                            ) {
                                Text(
                                    text = strings.editProfileButton,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintAccent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    if (creatorAccount?.isBanned == true) {
                        Text(
                            text = strings.creatorBannedBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = ErrorRed,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (isOwnProfile) {
                        Text(
                            text = if (userSession.isLoggedIn) {
                                userSession.handle
                            } else {
                                strings.loginSubtitle
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (userSession.isLoggedIn) MintAccent else TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = displayHandle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MintAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (creatorAccount?.isVip == true) {
                            Text(
                                text = strings.creatorBalanceVipLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberHighlight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (isOwnProfile && !userSession.isLoggedIn) {
                OutlinedButton(
                    onClick = onRequestSignIn,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_sign_in_button")
                ) {
                    Text(
                        text = strings.signInFromProfileButton,
                        style = MaterialTheme.typography.labelLarge,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isOwnProfile && userSession.isLoggedIn) {
                val balanceLabel = if (creatorAccount?.isVip == true) {
                    strings.creatorBalanceVipLabel
                } else {
                    String.format(
                        java.util.Locale.US,
                        strings.creatorBalanceClicksFormat,
                        creatorAccount?.paidClicksBalance ?: 0
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = balanceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (creatorAccount?.isVip == true) AmberHighlight else MintAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onOpenPackages,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPrimary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_top_up_button")
                        ) {
                            Text(
                                text = strings.topUpCreditsButton,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatChip(
                    label = strings.followersStatLabel,
                    count = creatorAccount?.followersCount ?: 0,
                    accentColor = CoralPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_followers_stat_chip")
                )
                if (isOwnProfile) {
                    ProfileStatChip(
                        label = strings.savedTabLabel,
                        count = savedCount,
                        accentColor = AmberHighlight,
                        modifier = Modifier.weight(1f)
                    )
                }
                ProfileStatChip(
                    label = strings.myReelsTabLabel,
                    count = myReelsCount,
                    accentColor = MintAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileViewsEarningsCard(
    totalViews: Long,
    viewsEarnings: Double,
    ratePer1000ViewsUsd: Double,
    ownWithdrawals: List<WithdrawalRequest>,
    language: AppLanguage,
    strings: AppStrings,
    onWithdrawClick: () -> Unit,
    onPreviewProof: (String) -> Unit
) {
    val canWithdraw = viewsEarnings >= MIN_WITHDRAWAL_USD

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_views_earnings_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.viewsEarningsCardTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberHighlight,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = String.format(java.util.Locale.US, strings.ratePer1000HintFormat, ratePer1000ViewsUsd),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = totalViews.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MintAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("profile_total_views_value")
                        )
                        Text(
                            text = strings.totalViewsStatLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = formatUsdEarnings(viewsEarnings),
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberHighlight,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("profile_views_balance_value")
                        )
                        Text(
                            text = strings.currentBalanceStatLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Button(
                onClick = onWithdrawClick,
                enabled = canWithdraw,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberHighlight,
                    contentColor = Color.Black,
                    disabledContainerColor = SurfaceElevated,
                    disabledContentColor = TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_withdraw_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Payments,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.withdrawEarningsButton,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!canWithdraw) {
                Text(
                    text = strings.withdrawMinimumHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (ownWithdrawals.isNotEmpty()) {
                HorizontalDivider(color = BorderSubtle)
                Text(
                    text = strings.myWithdrawalsHeader,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                ownWithdrawals.take(5).forEach { req ->
                    val isPaid = req.status == WithdrawalStatus.PAID
                    val badgeColor = if (isPaid) VerifiedGreen else AmberHighlight
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${formatUsdEarnings(req.amountUsd)} • ${req.paymentMethod.localizedLabel(language)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${req.localizedTimestamp(language)} • ${if (isPaid) strings.withdrawalStatusPaid else strings.withdrawalStatusPending}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeColor
                                )
                            }

                            if (isPaid && req.paymentProofImageUrl.isNotBlank()) {
                                TextButton(
                                    onClick = { onPreviewProof(req.paymentProofImageUrl) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = VerifiedGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = strings.viewPaymentProofButton,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VerifiedGreen,
                                        fontWeight = FontWeight.Bold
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

@Composable
private fun ProfileAdminControlsCard(
    strings: AppStrings,
    onOpenAdminPanel: () -> Unit,
    onExitAdminMode: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AmberHighlight.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_admin_controls_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = AmberHighlight,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = strings.adminModeActiveBadge,
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberHighlight,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onOpenAdminPanel,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberHighlight,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_open_admin_panel_button")
            ) {
                Text(
                    text = strings.adminOpenCreditsPanelAction,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onExitAdminMode,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_exit_admin_mode_button")
            ) {
                Text(
                    text = strings.exitAdminModeButton,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ProfileTabButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) activeColor.copy(alpha = 0.18f) else SurfaceDark,
        border = BorderStroke(1.dp, if (selected) activeColor else BorderSubtle),
        modifier = modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeColor else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) activeColor else TextSecondary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileStatChip(
    label: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileReelCard(
    video: ReelVideo,
    isSavedTab: Boolean,
    showQuotaMeter: Boolean,
    showOwnerOptions: Boolean = false,
    creatorAccount: CreatorAccount?,
    language: AppLanguage,
    selectedCountry: TargetCountry,
    strings: AppStrings,
    onClick: () -> Unit,
    onRemoveSaved: () -> Unit,
    onOpenPackages: () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    val exhausted = isFreeQuotaExhausted(video, creatorAccount)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark,
        border = BorderStroke(
            1.dp,
            if (showQuotaMeter && exhausted) ErrorRed.copy(alpha = 0.55f) else BorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_reel_card_${video.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 76.dp, height = 96.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(video.accentHex).copy(alpha = 0.35f), SurfaceElevated)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Color(video.accentHex),
                        modifier = Modifier.size(28.dp)
                    )

                    val imageRes = video.visualRes ?: video.affiliateBanner?.productImageRes
                    val imageUri = video.affiliateBanner?.productImageUri
                    if (imageRes != null) {
                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = video.localizedTitle(language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (!imageUri.isNullOrBlank()) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = video.localizedTitle(language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA090B10))
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(video.accentHex).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = video.category.localizedLabel(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "${video.targetCountry.flag} ${video.durationSeconds}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    Text(
                        text = video.localizedTitle(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = video.creatorHandle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MintAccent
                    )

                    val banner = video.affiliateBanner
                    if (banner != null) {
                        val priceLabel = if (banner.actionType == ActionType.PAID_TASK) {
                            banner.rewardText.ifBlank { strings.paidTaskBadgeLabel }
                        } else if (banner.actionType == ActionType.REGISTER ||
                            (banner.priceUsd <= 0.0 && banner.actionType == ActionType.DOWNLOAD)
                        ) {
                            strings.freeLabel
                        } else {
                            formatLocalPrice(banner.priceUsd, selectedCountry, video.targetCountry)
                        }
                        Text(
                            text = "${banner.actionType.emoji} ${banner.localizedProductName(language)} • $priceLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberHighlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isSavedTab) {
                    IconButton(
                        onClick = onRemoveSaved,
                        modifier = Modifier.testTag("remove_saved_${video.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = strings.removeSavedLabel,
                            tint = AmberHighlight,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else if (showOwnerOptions) {
                    PostOptionsMenuButton(
                        strings = strings,
                        testTagPrefix = "profile_reel_${video.id}",
                        onEdit = onEdit,
                        onDelete = onDelete
                    )
                }
            }

            val banner = video.affiliateBanner
            if (showQuotaMeter && banner != null) {
                if (exhausted) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.freeQuotaExhaustedAlert,
                            style = MaterialTheme.typography.labelSmall,
                            color = ErrorRed,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onOpenPackages,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CoralPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPrimary),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = strings.topUpCreditsButton,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    val used = banner.realClicks.coerceAtMost(banner.freeClicksLimit)
                    Text(
                        text = String.format(
                            java.util.Locale.US,
                            strings.freeQuotaProgressFormat,
                            used,
                            banner.freeClicksLimit
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MintAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileEmptyState(
    isSavedTab: Boolean,
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = SurfaceDark,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Icon(
                imageVector = if (isSavedTab) Icons.Rounded.Bookmark else Icons.Rounded.VideoLibrary,
                contentDescription = null,
                tint = if (isSavedTab) AmberHighlight else MintAccent,
                modifier = Modifier
                    .padding(20.dp)
                    .size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onAction,
            colors = ButtonDefaults.buttonColors(
                containerColor = CoralPrimary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(48.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
