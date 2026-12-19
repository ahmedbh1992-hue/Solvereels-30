package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.localization.badgeFor
import com.example.localization.ctaFor
import com.example.model.ActionType
import com.example.model.AffiliateBanner
import com.example.model.AppLanguage
import com.example.model.CreatorAccount
import com.example.model.GuideArticle
import com.example.model.LegalSection
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.buildGuideCanonicalUrl
import com.example.model.formatGuideShortDate
import com.example.model.formatLocalPrice
import com.example.model.isGuideBannerAvailableToViewers
import com.example.model.splitGuideParagraphs
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.ExternalGray
import com.example.ui.theme.ExternalGrayBg
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@Composable
fun GuidesFeedScreen(
    guides: List<GuideArticle>,
    creatorAccountsByUid: Map<String, CreatorAccount>,
    creatorAccountsByHandle: Map<String, CreatorAccount>,
    trustedDomains: TrustedDomainsConfig,
    isAdminMode: Boolean,
    language: AppLanguage,
    selectedCountry: TargetCountry,
    strings: AppStrings,
    onOpenGuide: (String) -> Unit,
    onCreateGuide: () -> Unit,
    onAdminDeleteGuide: (String) -> Unit,
    onOpenLegalSection: (LegalSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("guides_feed_screen")
    ) {
        if (guides.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(top = 84.dp, bottom = 92.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceDark,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MintAccent,
                            modifier = Modifier
                                .padding(18.dp)
                                .size(38.dp)
                        )
                    }
                    Text(
                        text = strings.guidesEmptyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.guidesEmptyBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onCreateGuide,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("guides_empty_create_button")
                    ) {
                        Text(
                            text = strings.guidesPostFirstButton,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                LegalLinksFooter(
                    strings = strings,
                    onOpenSection = onOpenLegalSection
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 92.dp,
                    bottom = 112.dp,
                    start = 14.dp,
                    end = 14.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(
                    items = guides,
                    key = { it.id }
                ) { guide ->
                    val creatorAccount = creatorAccountsByUid[guide.creatorUid]
                        ?: creatorAccountsByHandle[guide.creatorHandle]
                    GuideFeedCard(
                        guide = guide,
                        bannerAvailable = isGuideBannerAvailableToViewers(guide, creatorAccount),
                        trustedDomains = trustedDomains,
                        isAdminMode = isAdminMode,
                        language = language,
                        selectedCountry = selectedCountry,
                        strings = strings,
                        onClick = { onOpenGuide(guide.id) },
                        onDeleteClick = { onAdminDeleteGuide(guide.id) }
                    )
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
}

@Composable
private fun GuideFeedCard(
    guide: GuideArticle,
    bannerAvailable: Boolean,
    trustedDomains: TrustedDomainsConfig,
    isAdminMode: Boolean,
    language: AppLanguage,
    selectedCountry: TargetCountry,
    strings: AppStrings,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_card_${guide.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .background(SurfaceElevated)
            ) {
                AsyncImage(
                    model = guide.coverImageUrl,
                    contentDescription = guide.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x28000000), Color.Transparent, Color(0xBB090B10))
                            )
                        )
                )
                // Country pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xCC0D101A),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${guide.targetCountry.flag} ${guide.targetCountry.localizedName(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                if (isAdminMode) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .testTag("guide_admin_delete_${guide.id}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC7F1D1D)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = strings.adminDeleteVideoAction,
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }

                val banner = guide.affiliateBanner
                if (banner != null && bannerAvailable) {
                    val status = banner.resolveVerificationStatus(trustedDomains)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (status.isVerified) VerifiedGreenBg else ExternalGrayBg,
                        border = BorderStroke(
                            1.dp,
                            if (status.isVerified) VerifiedGreen.copy(alpha = 0.55f) else ExternalGray.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = strings.badgeFor(status),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status.isVerified) VerifiedGreen else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = guide.seoMetaDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val shortDate = remember(guide.createdAtMillis, language) {
                    formatGuideShortDate(guide.createdAtMillis, language)
                }
                val viewsLabel = remember(guide.views, strings.viewsCountFormat) {
                    String.format(java.util.Locale.US, strings.viewsCountFormat, formatCompactCount(guide.views))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (guide.creatorAvatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = guide.creatorAvatarUrl,
                                contentDescription = guide.creatorHandle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = guide.creatorAvatarInitials,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = guide.creatorDisplayName.ifBlank { guide.creatorHandle },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (guide.isCreatorVerified) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = MintAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.testTag("guide_card_views_${guide.id}")
                            ) {
                                if (shortDate.isNotBlank()) {
                                    Text(
                                        text = shortDate,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.Visibility,
                                    contentDescription = strings.viewsLabelDesc,
                                    tint = MintAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = viewsLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.size(8.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MintAccent.copy(alpha = 0.16f)
                    ) {
                        val priceTag = guide.affiliateBanner?.takeIf {
                            bannerAvailable && it.priceUsd > 0.0 && it.actionType != ActionType.REGISTER && it.actionType != ActionType.PAID_TASK
                        }?.let { formatLocalPrice(it.priceUsd, selectedCountry, guide.targetCountry) }
                        Text(
                            text = priceTag?.let { "${strings.guideReadButton} • $it" } ?: strings.guideReadButton,
                            style = MaterialTheme.typography.labelMedium,
                            color = MintAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GuideReaderModal(
    guide: GuideArticle,
    bannerAvailable: Boolean,
    trustedDomains: TrustedDomainsConfig,
    isAdminMode: Boolean,
    language: AppLanguage,
    selectedCountry: TargetCountry,
    strings: AppStrings,
    onClose: () -> Unit,
    onOpenBannerSheet: () -> Unit,
    onShareGuide: (canonicalUrl: String) -> Unit,
    onAdminDelete: () -> Unit,
    onOpenLegalSection: (LegalSection) -> Unit,
    onCopiedNotice: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostingActivity() }
    val canonicalUrl = remember(guide.seoSlug) { buildGuideCanonicalUrl(guide.seoSlug) }
    val paragraphs = remember(guide.content) { splitGuideParagraphs(guide.content) }
    val midInsertIndex = remember(paragraphs) {
        if (paragraphs.size >= 2) (paragraphs.size / 2) - 1 else 0
    }

    // Dynamic SEO page title while guide is open
    DisposableEffect(guide.title, activity) {
        val prevTitle = activity?.title ?: strings.appTitle
        activity?.title = "${guide.title} | SolveReels"
        onDispose {
            activity?.title = prevTitle
        }
    }

    BackHandler(onBack = onClose)

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("guide_reader_modal"),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("guide_reader_close_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeLabel,
                        tint = TextPrimary
                    )
                }
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onShareGuide(canonicalUrl) },
                    modifier = Modifier.testTag("guide_reader_share_icon")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = strings.guideShareButton,
                        tint = MintAccent
                    )
                }
                if (isAdminMode) {
                    IconButton(
                        onClick = onAdminDelete,
                        modifier = Modifier.testTag("guide_reader_admin_delete")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = strings.adminDeleteVideoAction,
                            tint = CoralPrimary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Cover Image
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(SurfaceElevated)
                    ) {
                        AsyncImage(
                            model = guide.coverImageUrl,
                            contentDescription = guide.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Title + Author + Country
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val readerShortDate = remember(guide.createdAtMillis, language) {
                            formatGuideShortDate(guide.createdAtMillis, language)
                        }
                        val readerViewsText = remember(guide.views, strings.viewsCountFormat) {
                            String.format(java.util.Locale.US, strings.viewsCountFormat, formatCompactCount(guide.views))
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceElevated,
                                border = BorderStroke(1.dp, BorderSubtle)
                            ) {
                                Text(
                                    text = "${guide.targetCountry.flag} ${guide.targetCountry.localizedName(language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MintAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("guide_reader_views_badge")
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
                                        text = readerViewsText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = guide.creatorHandle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MintAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (guide.isCreatorVerified) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = MintAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (readerShortDate.isNotBlank()) {
                                Text(
                                    text = "• $readerShortDate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Text(
                            text = guide.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        // SEO Metadata preview card
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceDark,
                            border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = MintAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.guideSeoPreviewLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = canonicalUrl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberHighlight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = guide.seoMetaDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Body paragraphs with mid-article smart banner
                paragraphs.forEachIndexed { index, paragraph ->
                    item(key = "p_$index") {
                        Text(
                            text = paragraph,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary.copy(alpha = 0.94f),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    val banner = guide.affiliateBanner
                    if (banner != null && bannerAvailable && index == midInsertIndex) {
                        item(key = "mid_banner") {
                            GuideInlineSmartBanner(
                                badgeLabel = strings.guideBannerMidBadge,
                                banner = banner,
                                guideCountry = guide.targetCountry,
                                selectedCountry = selectedCountry,
                                trustedDomains = trustedDomains,
                                language = language,
                                strings = strings,
                                tag = "guide_mid_banner_cta",
                                onCopiedNotice = onCopiedNotice,
                                onClick = onOpenBannerSheet
                            )
                        }
                    }
                }

                // End-of-article smart banner
                val endBanner = guide.affiliateBanner
                if (endBanner != null && bannerAvailable) {
                    item(key = "end_banner") {
                        GuideInlineSmartBanner(
                            badgeLabel = strings.guideBannerEndBadge,
                            banner = endBanner,
                            guideCountry = guide.targetCountry,
                            selectedCountry = selectedCountry,
                            trustedDomains = trustedDomains,
                            language = language,
                            strings = strings,
                            tag = "guide_end_banner_cta",
                            onCopiedNotice = onCopiedNotice,
                            onClick = onOpenBannerSheet
                        )
                    }
                }

                // Share article action
                item {
                    OutlinedButton(
                        onClick = { onShareGuide(canonicalUrl) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guide_reader_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = MintAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = strings.guideShareButton,
                            color = MintAccent,
                            fontWeight = FontWeight.Bold
                        )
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
}

@Composable
private fun GuideInlineSmartBanner(
    badgeLabel: String,
    banner: AffiliateBanner,
    guideCountry: TargetCountry,
    selectedCountry: TargetCountry,
    trustedDomains: TrustedDomainsConfig,
    language: AppLanguage,
    strings: AppStrings,
    tag: String,
    onCopiedNotice: (String) -> Unit = {},
    onClick: () -> Unit
) {
    val verificationStatus = banner.resolveVerificationStatus(trustedDomains)
    val accent = if (verificationStatus.isVerified) VerifiedGreen else AmberHighlight

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (verificationStatus.isVerified) VerifiedGreenBg else ExternalGrayBg
                ) {
                    Text(
                        text = strings.badgeFor(verificationStatus),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (verificationStatus.isVerified) VerifiedGreen else TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!banner.productImageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = banner.productImageUri,
                        contentDescription = banner.localizedProductName(language),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = banner.localizedProductName(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = when {
                        banner.actionType == ActionType.PAID_TASK && banner.rewardText.isNotBlank() ->
                            "🎁 ${banner.rewardText}"
                        banner.priceUsd > 0.0 && banner.actionType != ActionType.REGISTER ->
                            formatLocalPrice(banner.priceUsd, selectedCountry, guideCountry)
                        else -> String.format(java.util.Locale.US, strings.bannerClicksFormat, banner.realClicks)
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MintAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (banner.promoCode.isNotBlank()) {
                PromoCodeCopyBox(
                    promoCode = banner.promoCode,
                    strings = strings,
                    onCopiedNotice = onCopiedNotice
                )
            }

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = strings.ctaFor(banner.actionType),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.size(6.dp))
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private tailrec fun Context.findHostingActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostingActivity()
    else -> null
}
