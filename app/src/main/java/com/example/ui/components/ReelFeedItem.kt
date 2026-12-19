package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.localization.badgeFor
import com.example.model.ActionType
import com.example.model.AffiliateBanner
import com.example.model.AppLanguage
import com.example.model.CreatorAccount
import com.example.model.ReelVideo
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.VIEW_QUALIFYING_MILLIS
import com.example.model.VerificationStatus
import com.example.model.formatBannerStoreName
import com.example.model.isRewardsTaskTag
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.ExternalGray
import com.example.ui.theme.ExternalGrayBg
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import kotlinx.coroutines.delay

@Composable
fun ReelFeedItem(
    video: ReelVideo,
    isActivePage: Boolean,
    isLiked: Boolean,
    isSaved: Boolean,
    isReported: Boolean,
    isMuted: Boolean,
    isBannerAvailable: Boolean,
    isAdminMode: Boolean,
    language: AppLanguage,
    selectedCountry: TargetCountry,
    strings: AppStrings,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenReport: () -> Unit,
    onToggleMute: () -> Unit,
    onBannerClick: () -> Unit,
    onOpenAdminControls: () -> Unit,
    onQualifiedView: () -> Unit = {},
    isFollowingCreator: Boolean = false,
    isOwnReel: Boolean = false,
    onToggleFollowCreator: () -> Unit = {},
    onOpenCreatorProfile: () -> Unit = {},
    creatorAccount: CreatorAccount? = null,
    trustedDomains: TrustedDomainsConfig = TrustedDomainsConfig(),
    modifier: Modifier = Modifier
) {
    val resolvedAvatarUrl = creatorAccount?.avatarUrl?.ifBlank { null } ?: video.creatorAvatarUrl
    val resolvedHandle = creatorAccount?.handle?.ifBlank { null } ?: video.creatorHandle
    val resolvedDisplayName = creatorAccount?.displayName?.ifBlank { null }
        ?: video.creatorDisplayName.ifBlank { null }
        ?: resolvedHandle
    val resolvedInitials = creatorAccount?.avatarInitials?.ifBlank { null }
        ?: video.creatorAvatarInitials
    val resolvedVerified = creatorAccount?.isVerified == true || video.isCreatorVerified

    var isPlaying by remember(video.id) { mutableStateOf(true) }
    var progress by remember(video.id) { mutableFloatStateOf(0f) }
    var accumulatedWatchMs by remember(video.id) { mutableLongStateOf(0L) }
    var viewQualifiedReported by remember(video.id) { mutableStateOf(false) }

    LaunchedEffect(isActivePage, isPlaying, video.id) {
        if (isActivePage && isPlaying) {
            val stepMs = 80L
            val totalMs = (video.durationSeconds.coerceAtLeast(5)) * 1000f
            while (true) {
                delay(stepMs)
                progress = (progress + stepMs / totalMs).let { if (it >= 1f) 0f else it }
                if (!viewQualifiedReported) {
                    accumulatedWatchMs += stepMs
                    if (accumulatedWatchMs >= VIEW_QUALIFYING_MILLIS) {
                        viewQualifiedReported = true
                        onQualifiedView()
                    }
                }
            }
        }
    }

    val likeScale by animateFloatAsState(
        targetValue = if (isLiked) 1.18f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "like_scale"
    )

    val saveScale by animateFloatAsState(
        targetValue = if (isSaved) 1.18f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "save_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { isPlaying = !isPlaying }
            )
    ) {
        // 1. Visual Video Surface (Real VideoView for Cloudinary/local URI, or animated fallback)
        var videoStreamFailed by remember(video.id, video.localVideoUri) { mutableStateOf(false) }
        var mediaPlayerRef by remember(video.id) { mutableStateOf<android.media.MediaPlayer?>(null) }

        LaunchedEffect(isMuted, mediaPlayerRef) {
            mediaPlayerRef?.let { mp ->
                val vol = if (isMuted) 0f else 1f
                runCatching { mp.setVolume(vol, vol) }
            }
        }

        if (!video.localVideoUri.isNullOrBlank() && !videoStreamFailed) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.parse(video.localVideoUri))
                        setOnPreparedListener { mp ->
                            mediaPlayerRef = mp
                            mp.isLooping = true
                            val vol = if (isMuted) 0f else 1f
                            mp.setVolume(vol, vol)
                            if (isActivePage && isPlaying) start()
                        }
                        setOnErrorListener { _, _, _ ->
                            videoStreamFailed = true
                            true
                        }
                    }
                },
                update = { view ->
                    if (isActivePage && isPlaying) {
                        if (!view.isPlaying) view.start()
                    } else {
                        if (view.isPlaying) view.pause()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AnimatedReelBackdrop(
                video = video,
                isAnimating = isActivePage && isPlaying,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top and bottom cinematic vignettes for crystal clear text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x88090B10),
                        0.28f to Color.Transparent,
                        0.55f to Color(0x22090B10),
                        1.0f to Color(0xF0090B10)
                    )
                )
        )

        // Play / Pause subtle indicator when paused
        AnimatedVisibility(
            visible = !isPlaying,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xAA090B10),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = strings.pausedLabel,
                        tint = TextPrimary,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }

        // Optional Highlight On-Video Text Overlay (Translucent pill over top-center video zone)
        if (video.onVideoText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 136.dp, start = 24.dp, end = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xB8090B10),
                    border = BorderStroke(
                        1.2.dp,
                        Brush.horizontalGradient(
                            listOf(
                                MintAccent.copy(alpha = 0.72f),
                                CoralPrimary.copy(alpha = 0.72f)
                            )
                        )
                    ),
                    modifier = Modifier.testTag("reel_on_video_text_${video.id}")
                ) {
                    Text(
                        text = video.onVideoText,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // 2. End-side interactive rail (Like, Comments, Share, Bookmark, Admin Shield, Mute)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(
                    end = 14.dp,
                    bottom = if (video.affiliateBanner != null && isBannerAvailable) 166.dp else 94.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Creator Avatar Badge
            Box(contentAlignment = Alignment.BottomCenter) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(video.accentHex), CoralPrimary)
                            )
                        )
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    if (resolvedAvatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = resolvedAvatarUrl,
                            contentDescription = resolvedDisplayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = resolvedInitials,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (resolvedVerified) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = MintAccent,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg)
                    )
                }
            }

            // Like Button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier.testTag("like_button_${video.id}")
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.likesLabel,
                        tint = if (isLiked) CoralPrimary else TextPrimary,
                        modifier = Modifier
                            .size(30.dp)
                            .scale(likeScale)
                    )
                }
                Text(
                    text = formatCompactCount(video.likesCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }

            // Comments Button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onOpenComments,
                    modifier = Modifier.testTag("comment_button_${video.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = strings.commentsLabel,
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = formatCompactCount(maxOf(video.commentsCount, video.comments.size)),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    modifier = Modifier.testTag("comment_count_${video.id}")
                )
            }

            // Share Button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("share_button_${video.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = strings.shareLabel,
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = formatCompactCount(video.sharesCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }

            // Bookmark / Save Button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("bookmark_button_${video.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) strings.savedShortLabel else strings.saveLabel,
                        tint = if (isSaved) AmberHighlight else TextPrimary,
                        modifier = Modifier
                            .size(28.dp)
                            .scale(saveScale)
                    )
                }
                Text(
                    text = if (isSaved) strings.savedShortLabel else strings.saveLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSaved) AmberHighlight else TextPrimary,
                    fontWeight = if (isSaved) FontWeight.Bold else FontWeight.Normal
                )
            }

            // Report Video Button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onOpenReport,
                    modifier = Modifier.testTag("report_button_${video.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = strings.reportShortLabel,
                        tint = if (isReported) CoralPrimary else TextPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = strings.reportShortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isReported) CoralPrimary else TextSecondary
                )
            }

            // Admin Shield Floating Button (Visible in Admin Mode only)
            if (isAdminMode) {
                Surface(
                    onClick = onOpenAdminControls,
                    shape = CircleShape,
                    color = AmberHighlight.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, AmberHighlight),
                    modifier = Modifier.testTag("admin_shield_button_${video.id}")
                ) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = strings.adminShieldLabel,
                            tint = AmberHighlight,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Mute / Unmute Button
            Surface(
                onClick = onToggleMute,
                shape = CircleShape,
                color = SurfaceGlass,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.testTag("mute_button_${video.id}")
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = strings.muteToggleLabel,
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // 3. Bottom-Start Creator Info, Title, Progress, and Optional Smart Banner
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.80f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Problem category & country pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(video.accentHex).copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color(video.accentHex).copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "# ${video.localizedTag(language)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceGlass
                    ) {
                        Text(
                            text = "${video.targetCountry.flag} ${video.durationSeconds}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceGlass,
                        border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.28f)),
                        modifier = Modifier.testTag("reel_views_badge_${video.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = strings.viewsLabelDesc,
                                tint = MintAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = formatCompactCount(video.viewsCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                    if (video.isPinned) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmberHighlight.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.65f)),
                            modifier = Modifier.testTag("pinned_video_badge_${video.id}")
                        ) {
                            Text(
                                text = strings.pinnedBadgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberHighlight,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Creator Avatar, Name/Handle, Verified Badge & Follow Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenCreatorProfile)
                            .padding(end = 2.dp)
                            .testTag("reel_creator_row_${video.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(video.accentHex), CoralPrimary)
                                    )
                                )
                                .padding(1.5.dp)
                                .clip(CircleShape)
                                .background(SurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            if (resolvedAvatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = resolvedAvatarUrl,
                                    contentDescription = resolvedDisplayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = resolvedInitials,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = resolvedDisplayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (resolvedVerified) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = MintAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            if (resolvedDisplayName != resolvedHandle) {
                                Text(
                                    text = resolvedHandle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (!isOwnReel && video.creatorUid.isNotBlank()) {
                        Surface(
                            onClick = onToggleFollowCreator,
                            shape = RoundedCornerShape(14.dp),
                            color = if (isFollowingCreator) {
                                MintAccent.copy(alpha = 0.22f)
                            } else {
                                CoralPrimary.copy(alpha = 0.90f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isFollowingCreator) MintAccent else CoralPrimary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reel_follow_button_${video.id}")
                        ) {
                            Text(
                                text = if (isFollowingCreator) strings.followingButtonLabel else strings.followButtonLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFollowingCreator) MintAccent else Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Video Problem-Solution Caption / Title
                Text(
                    text = video.localizedTitle(language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("reel_caption_${video.id}")
                )
            }

            // Optional Smart Affiliate Banner (Hidden automatically if exhausted or stopped by Admin)
            val banner = video.affiliateBanner
            if (banner != null && isBannerAvailable) {
                val isCpaByTag = isRewardsTaskTag(video.problemTagAr) || isRewardsTaskTag(video.problemTagEn)
                SmartAffiliateBanner(
                    banner = banner,
                    language = language,
                    selectedCountry = selectedCountry,
                    strings = strings,
                    trustedDomains = trustedDomains,
                    isCpaVerifiedByTag = isCpaByTag,
                    onClick = onBannerClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("smart_banner_${video.id}")
                )
            } else if (isAdminMode && banner != null && !banner.isEnabledByAdmin) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceGlass,
                    border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = strings.bannerPausedByAdminNotice,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberHighlight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Subtle Video Playback Progress Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = CoralPrimary,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun SmartAffiliateBanner(
    banner: AffiliateBanner,
    language: AppLanguage,
    selectedCountry: TargetCountry,
    strings: AppStrings,
    trustedDomains: TrustedDomainsConfig = TrustedDomainsConfig(),
    isCpaVerifiedByTag: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPaidTask = banner.actionType == ActionType.PAID_TASK
    val resolvedStatus = banner.resolveVerificationStatus(trustedDomains)
    val isVerifiedCpaOffer = resolvedStatus == VerificationStatus.VERIFIED_CPA_OFFER || isCpaVerifiedByTag
    val isVerified = resolvedStatus.isVerified || isVerifiedCpaOffer
    val badgeBg = if (isVerified) VerifiedGreenBg else ExternalGrayBg
    val badgeFg = if (isVerified) VerifiedGreen else ExternalGray
    val storeLabel = formatBannerStoreName(
        rawUrl = banner.url,
        selectedCountry = selectedCountry,
        fallbackExternalLabel = strings.bannerExternalStoreLabel,
        customDomains = trustedDomains
    )
    val badgeText = when {
        isVerifiedCpaOffer -> strings.verifiedCpaOfferBadge
        resolvedStatus.isVerified -> strings.badgeFor(resolvedStatus)
        else -> strings.bannerExternalShort
    }
    val clicksText = String.format(java.util.Locale.US, strings.bannerClicksFormat, banner.realClicks)

    val containerBg = if (isPaidTask) Color(0xE6221908) else Color(0xD9161B28)
    val borderBrush = when {
        isPaidTask -> Brush.horizontalGradient(
            colors = listOf(
                AmberHighlight.copy(alpha = 0.85f),
                Color(0xFFFFE082).copy(alpha = 0.7f)
            )
        )
        isVerifiedCpaOffer -> Brush.horizontalGradient(
            colors = listOf(
                VerifiedGreen.copy(alpha = 0.8f),
                AmberHighlight.copy(alpha = 0.75f)
            )
        )
        else -> Brush.horizontalGradient(
            colors = listOf(
                CoralPrimary.copy(alpha = 0.7f),
                MintAccent.copy(alpha = 0.6f)
            )
        )
    }
    val iconPillBg = when {
        isPaidTask -> AmberHighlight.copy(alpha = 0.22f)
        isVerifiedCpaOffer -> VerifiedGreen.copy(alpha = 0.18f)
        else -> CoralPrimary.copy(alpha = 0.16f)
    }
    val iconTint = when {
        isPaidTask -> AmberHighlight
        isVerifiedCpaOffer -> VerifiedGreen
        else -> CoralPrimary
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerBg,
        border = BorderStroke(
            width = if (isPaidTask) 1.4.dp else 1.dp,
            brush = borderBrush
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Action Icon Pill
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconPillBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (banner.actionType) {
                        ActionType.BUY -> Icons.Rounded.ShoppingCart
                        ActionType.REGISTER -> Icons.Rounded.EditNote
                        ActionType.DOWNLOAD -> Icons.Rounded.Download
                        ActionType.PAID_TASK -> Icons.Rounded.Paid
                    },
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Line 1: Reward Text (for Paid Task) OR Action Emoji + Product Name
                Text(
                    text = if (isPaidTask) {
                        "${banner.actionType.emoji} ${banner.rewardText.ifBlank { banner.localizedProductName(language) }}"
                    } else {
                        "${banner.actionType.emoji} ${banner.localizedProductName(language)}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isPaidTask) AmberHighlight else TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Line 2: Info Strip
                if (isPaidTask) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = banner.rewardType?.localizedLabel(language) ?: strings.paidTaskBadgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = banner.localizedProductName(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = clicksText,
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberHighlight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.testTag("banner_clicks_count")
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = storeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("banner_store_label")
                        )

                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeBg
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        Text(
                            text = clicksText,
                            style = MaterialTheme.typography.labelSmall,
                            color = CoralPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.testTag("banner_clicks_count")
                        )
                    }
                }

                if (isVerifiedCpaOffer) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VerifiedGreenBg,
                        border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("banner_cpa_verified_badge")
                    ) {
                        Text(
                            text = strings.verifiedCpaBadgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedGreen,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isPaidTask) AmberHighlight else MintAccent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AnimatedReelBackdrop(
    video: ReelVideo,
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "reel_motion")
    val zoom by infiniteTransition.animateFloat(
        initialValue = 1.02f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_zoom"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "diy_pulse"
    )

    Box(modifier = modifier) {
        if (video.visualRes != null) {
            Image(
                painter = painterResource(id = video.visualRes),
                contentDescription = video.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = if (isAnimating) zoom else 1.03f
                        scaleX = s
                        scaleY = s
                    }
            )
        } else {
            // Rich custom Canvas scene for the organic no-banner DIY lifehack reel
            val accent = Color(video.accentHex)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.28f),
                                Color(0xFF101524),
                                ObsidianBg
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerX = size.width * 0.5f
                    val centerY = size.height * 0.42f
                    val ringRadius = size.minDimension * (0.20f + 0.04f * pulse)

                    drawCircle(
                        color = accent.copy(alpha = 0.14f),
                        radius = ringRadius * 1.45f,
                        center = Offset(centerX, centerY)
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.35f),
                        radius = ringRadius,
                        center = Offset(centerX, centerY),
                        style = Stroke(width = 4f)
                    )

                    // Stylized coiled spring & cable lines
                    val cableStartY = centerY - ringRadius * 0.9f
                    val cableEndY = centerY + ringRadius * 0.9f
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(centerX, cableStartY),
                        end = Offset(centerX, cableEndY),
                        strokeWidth = 18f,
                        cap = StrokeCap.Round
                    )
                    for (i in -3..3) {
                        val y = centerY + i * 24f
                        drawArc(
                            color = accent,
                            startAngle = -40f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = Offset(centerX - 30f, y - 10f),
                            size = androidx.compose.ui.geometry.Size(60f, 20f),
                            style = Stroke(width = 7f, cap = StrokeCap.Round)
                        )
                    }
                }

                // Floating tip icon at center
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 140.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(14.dp)
                            .size(28.dp)
                    )
                }
            }
        }
    }
}

internal fun formatCompactCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", count / 1_000_000f)
        count >= 1_000 -> String.format(java.util.Locale.US, "%.1fK", count / 1_000f)
        else -> count.toString()
    }
}
