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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.CreatorAccount
import com.example.model.GuideArticle
import com.example.model.ReelVideo
import com.example.model.isBannerAvailableToViewers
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

private enum class SearchTab {
    VIDEOS_PRODUCTS,
    GUIDES,
    CREATORS
}

private data class CreatorSearchEntry(
    val handle: String,
    val displayName: String,
    val initials: String,
    val avatarUrl: String,
    val isVerified: Boolean,
    val reelsCount: Int,
    val isVip: Boolean,
    val isBanned: Boolean
)

@Composable
fun SearchModal(
    allVideos: List<ReelVideo>,
    allGuides: List<GuideArticle> = emptyList(),
    creatorAccounts: Map<String, CreatorAccount>,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSelectVideo: (String) -> Unit,
    onSelectGuide: (String) -> Unit = {},
    onOpenCreatorProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(SearchTab.VIDEOS_PRODUCTS) }

    BackHandler(onBack = onDismiss)

    val normalizedQuery = query.trim().lowercase()

    val matchingVideos = remember(allVideos, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            allVideos
        } else {
            allVideos.filter { video ->
                val banner = video.affiliateBanner
                video.titleAr.lowercase().contains(normalizedQuery) ||
                    video.titleEn.lowercase().contains(normalizedQuery) ||
                    video.problemTagAr.lowercase().contains(normalizedQuery) ||
                    video.problemTagEn.lowercase().contains(normalizedQuery) ||
                    video.category.labelAr.lowercase().contains(normalizedQuery) ||
                    video.category.labelEn.lowercase().contains(normalizedQuery) ||
                    (banner?.productNameAr?.lowercase()?.contains(normalizedQuery) == true) ||
                    (banner?.productNameEn?.lowercase()?.contains(normalizedQuery) == true) ||
                    video.creatorHandle.lowercase().contains(normalizedQuery)
            }
        }
    }

    val allCreators = remember(allVideos, creatorAccounts) {
        val handles = (allVideos.map { it.creatorHandle } + creatorAccounts.keys).distinct()
        handles.map { handle ->
            val userVideos = allVideos.filter { it.creatorHandle == handle }
            val firstVideo = userVideos.firstOrNull()
            val account = creatorAccounts[handle]
            val initials = account?.avatarInitials?.ifBlank { null }
                ?: firstVideo?.creatorAvatarInitials
                ?: handle.removePrefix("@").take(2).uppercase().ifEmpty { "CR" }
            val avatarUrl = account?.avatarUrl?.ifBlank { null }
                ?: firstVideo?.creatorAvatarUrl.orEmpty()
            val displayName = account?.displayName?.ifBlank { null }
                ?: firstVideo?.creatorDisplayName?.ifBlank { null }
                ?: handle
            CreatorSearchEntry(
                handle = handle,
                displayName = displayName,
                initials = initials,
                avatarUrl = avatarUrl,
                isVerified = account?.isVerified == true || firstVideo?.isCreatorVerified == true,
                reelsCount = userVideos.size,
                isVip = account?.isVip == true,
                isBanned = account?.isBanned == true
            )
        }
    }

    val matchingGuides = remember(allGuides, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            allGuides
        } else {
            allGuides.filter { guide ->
                guide.title.lowercase().contains(normalizedQuery) ||
                    guide.content.lowercase().contains(normalizedQuery) ||
                    guide.creatorHandle.lowercase().contains(normalizedQuery) ||
                    guide.creatorDisplayName.lowercase().contains(normalizedQuery) ||
                    guide.seoSlug.lowercase().contains(normalizedQuery) ||
                    (guide.affiliateBanner?.productNameAr?.lowercase()?.contains(normalizedQuery) == true) ||
                    (guide.affiliateBanner?.productNameEn?.lowercase()?.contains(normalizedQuery) == true)
            }
        }
    }

    val matchingCreators = remember(allCreators, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            allCreators
        } else {
            allCreators.filter { creator ->
                creator.handle.lowercase().contains(normalizedQuery) ||
                    creator.displayName.lowercase().contains(normalizedQuery)
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("search_modal"),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Search Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("search_close_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeLabel,
                        tint = TextPrimary
                    )
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = strings.searchInputPlaceholder,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MintAccent
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.closeLabel,
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = SurfaceElevated,
                        unfocusedContainerColor = SurfaceElevated
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_input_field")
                )
            }

            // Three Search Tabs (Videos/Products | Guides | Creators)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { activeTab = SearchTab.VIDEOS_PRODUCTS },
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeTab == SearchTab.VIDEOS_PRODUCTS) {
                        CoralPrimary.copy(alpha = 0.2f)
                    } else {
                        SurfaceDark
                    },
                    border = BorderStroke(
                        1.dp,
                        if (activeTab == SearchTab.VIDEOS_PRODUCTS) CoralPrimary else BorderSubtle
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_tab_videos")
                ) {
                    Text(
                        text = "${strings.searchTabVideos} (${matchingVideos.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeTab == SearchTab.VIDEOS_PRODUCTS) CoralPrimary else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }

                Surface(
                    onClick = { activeTab = SearchTab.GUIDES },
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeTab == SearchTab.GUIDES) {
                        AmberHighlight.copy(alpha = 0.2f)
                    } else {
                        SurfaceDark
                    },
                    border = BorderStroke(
                        1.dp,
                        if (activeTab == SearchTab.GUIDES) AmberHighlight else BorderSubtle
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_tab_guides")
                ) {
                    Text(
                        text = "${strings.searchTabGuides} (${matchingGuides.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeTab == SearchTab.GUIDES) AmberHighlight else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }

                Surface(
                    onClick = { activeTab = SearchTab.CREATORS },
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeTab == SearchTab.CREATORS) {
                        MintAccent.copy(alpha = 0.2f)
                    } else {
                        SurfaceDark
                    },
                    border = BorderStroke(
                        1.dp,
                        if (activeTab == SearchTab.CREATORS) MintAccent else BorderSubtle
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_tab_creators")
                ) {
                    Text(
                        text = "${strings.searchTabCreators} (${matchingCreators.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeTab == SearchTab.CREATORS) MintAccent else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }
            }

            if (activeTab == SearchTab.VIDEOS_PRODUCTS) {
                if (matchingVideos.isEmpty()) {
                    SearchEmptyView(
                        icon = Icons.Rounded.Search,
                        message = strings.searchEmptyVideos,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("search_videos_results"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = matchingVideos,
                            key = { it.id }
                        ) { video ->
                            SearchVideoResultCard(
                                video = video,
                                showBannerProduct = isBannerAvailableToViewers(
                                    video,
                                    creatorAccounts[video.creatorHandle]
                                ),
                                language = language,
                                onClick = { onSelectVideo(video.id) }
                            )
                        }
                    }
                }
            } else if (activeTab == SearchTab.GUIDES) {
                if (matchingGuides.isEmpty()) {
                    SearchEmptyView(
                        icon = Icons.Rounded.Search,
                        message = strings.searchEmptyGuides,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("search_guides_results"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = matchingGuides,
                            key = { it.id }
                        ) { guide ->
                            SearchGuideResultCard(
                                guide = guide,
                                language = language,
                                onClick = { onSelectGuide(guide.id) }
                            )
                        }
                    }
                }
            } else {
                if (matchingCreators.isEmpty()) {
                    SearchEmptyView(
                        icon = Icons.Rounded.PersonSearch,
                        message = strings.searchEmptyCreators,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("search_creators_results"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = matchingCreators,
                            key = { it.handle }
                        ) { creator ->
                            CreatorSearchCard(
                                creator = creator,
                                strings = strings,
                                onOpenProfile = { onOpenCreatorProfile(creator.handle) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchGuideResultCard(
    guide: GuideArticle,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_guide_card_${guide.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = guide.coverImageUrl,
                contentDescription = guide.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 76.dp, height = 64.dp)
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
                Text(
                    text = "${guide.targetCountry.flag} ${guide.targetCountry.localizedName(language)} • ${guide.creatorHandle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SearchVideoResultCard(
    video: ReelVideo,
    showBannerProduct: Boolean,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_video_card_${video.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 68.dp, height = 84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(video.accentHex).copy(alpha = 0.3f), SurfaceElevated)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = Color(video.accentHex),
                    modifier = Modifier.size(24.dp)
                )
                val imgRes = video.visualRes ?: video.affiliateBanner?.productImageRes
                val imgUri = video.affiliateBanner?.productImageUri
                if (imgRes != null) {
                    Image(
                        painter = painterResource(id = imgRes),
                        contentDescription = video.localizedTitle(language),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (!imgUri.isNullOrBlank()) {
                    AsyncImage(
                        model = imgUri,
                        contentDescription = video.localizedTitle(language),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA090B10))
                        .padding(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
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
                if (banner != null && showBannerProduct) {
                    Text(
                        text = "${banner.actionType.emoji} ${banner.localizedProductName(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatorSearchCard(
    creator: CreatorSearchEntry,
    strings: AppStrings,
    onOpenProfile: () -> Unit
) {
    Surface(
        onClick = onOpenProfile,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_creator_card_${creator.handle}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(CoralPrimary, MintAccent))
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (creator.avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = creator.avatarUrl,
                        contentDescription = creator.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = creator.initials,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = creator.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (creator.isVerified) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = MintAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (creator.isVip) {
                        Text(
                            text = "👑 VIP",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberHighlight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = String.format(
                            java.util.Locale.US,
                            strings.creatorReelsCountFormat,
                            creator.reelsCount
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    if (creator.isBanned) {
                        Text(
                            text = strings.creatorBannedBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ErrorRed
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenProfile,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MintAccent),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("search_open_creator_${creator.handle}")
            ) {
                Text(
                    text = strings.viewCreatorProfileButton,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SearchEmptyView(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = SurfaceDark,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier
                    .padding(18.dp)
                    .size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
    }
}
