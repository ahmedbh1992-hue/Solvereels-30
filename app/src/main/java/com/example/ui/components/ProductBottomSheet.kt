package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.localization.badgeFor
import com.example.localization.ctaFor
import com.example.model.ActionType
import com.example.model.AppLanguage
import com.example.model.ReelVideo
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.VerificationStatus
import com.example.model.buildAdvertiserContactActionUrl
import com.example.model.calculateSmartRating
import com.example.model.formatLocalPrice
import com.example.model.isRewardsTaskTag
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.ExternalGray
import com.example.ui.theme.ExternalGrayBg
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductBottomSheet(
    video: ReelVideo,
    selectedCountry: TargetCountry,
    language: AppLanguage,
    strings: AppStrings,
    hasAlreadyClicked: Boolean,
    onDismiss: () -> Unit,
    onOpenInAppBrowser: () -> Unit,
    onContactAdvertiser: () -> Unit = {},
    onCopiedContactNotice: (String) -> Unit = {},
    trustedDomains: TrustedDomainsConfig = TrustedDomainsConfig()
) {
    val banner = video.affiliateBanner ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val isPaidTask = banner.actionType == ActionType.PAID_TASK
    val resolvedStatus = banner.resolveVerificationStatus(trustedDomains)
    val isVerifiedCpaOffer = resolvedStatus == VerificationStatus.VERIFIED_CPA_OFFER ||
        isRewardsTaskTag(video.problemTagAr) ||
        isRewardsTaskTag(video.problemTagEn)
    val isVerified = resolvedStatus.isVerified || isVerifiedCpaOffer

    val priceLabel = if (isPaidTask) {
        banner.rewardType?.localizedLabel(language) ?: strings.paidTaskBadgeLabel
    } else if (banner.actionType == ActionType.REGISTER) {
        strings.freeLabel
    } else if (banner.priceUsd <= 0.0 && banner.actionType == ActionType.DOWNLOAD) {
        strings.freeLabel
    } else {
        formatLocalPrice(
            priceUsd = banner.priceUsd,
            selectedCountry = selectedCountry,
            videoCountry = video.targetCountry
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Product Header Row (Image + Title + Verification + Price)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = when (banner.actionType) {
                                    ActionType.BUY -> listOf(
                                        CoralPrimary.copy(alpha = 0.28f),
                                        SurfaceElevated
                                    )
                                    ActionType.REGISTER -> listOf(
                                        MintAccent.copy(alpha = 0.28f),
                                        SurfaceElevated
                                    )
                                    ActionType.DOWNLOAD -> listOf(
                                        Color(0xFF38BDF8).copy(alpha = 0.28f),
                                        SurfaceElevated
                                    )
                                    ActionType.PAID_TASK -> listOf(
                                        AmberHighlight.copy(alpha = 0.30f),
                                        SurfaceElevated
                                    )
                                }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val placeholderIcon = when (banner.actionType) {
                        ActionType.BUY -> Icons.Rounded.ShoppingCart
                        ActionType.REGISTER -> Icons.Rounded.EditNote
                        ActionType.DOWNLOAD -> Icons.Rounded.Download
                        ActionType.PAID_TASK -> Icons.Rounded.Paid
                    }
                    val placeholderTint = when (banner.actionType) {
                        ActionType.BUY -> CoralPrimary
                        ActionType.REGISTER -> MintAccent
                        ActionType.DOWNLOAD -> Color(0xFF38BDF8)
                        ActionType.PAID_TASK -> AmberHighlight
                    }

                    // Stylish fallback/placeholder behind AsyncImage or when no image is provided
                    Icon(
                        imageVector = placeholderIcon,
                        contentDescription = null,
                        tint = placeholderTint,
                        modifier = Modifier.size(42.dp)
                    )

                    if (banner.productImageRes != null) {
                        Image(
                            painter = painterResource(id = banner.productImageRes),
                            contentDescription = banner.localizedProductName(language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    } else if (!banner.productImageUri.isNullOrBlank()) {
                        AsyncImage(
                            model = banner.productImageUri,
                            contentDescription = banner.localizedProductName(language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Verification, CPA Trust, or Paid Task Badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isVerifiedCpaOffer -> VerifiedGreenBg
                            isPaidTask -> AmberHighlight.copy(alpha = 0.16f)
                            isVerified -> VerifiedGreenBg
                            else -> ExternalGrayBg
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isVerifiedCpaOffer -> AmberHighlight.copy(alpha = 0.65f)
                                isPaidTask -> AmberHighlight.copy(alpha = 0.55f)
                                isVerified -> VerifiedGreen.copy(alpha = 0.45f)
                                else -> ExternalGray.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = if (isVerifiedCpaOffer) {
                            Modifier.testTag("sheet_cpa_verified_badge")
                        } else {
                            Modifier
                        }
                    ) {
                        Text(
                            text = when {
                                isVerifiedCpaOffer -> strings.verifiedCpaBadgeLabel
                                isPaidTask -> strings.paidTaskBadgeLabel
                                else -> strings.badgeFor(resolvedStatus)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                isVerifiedCpaOffer -> VerifiedGreen
                                isPaidTask -> AmberHighlight
                                isVerified -> VerifiedGreen
                                else -> ExternalGray
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Text(
                        text = banner.localizedProductName(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Price, "Free" badge, or Reward Type badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPaidTask) AmberHighlight.copy(alpha = 0.14f) else MintAccent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = priceLabel,
                            style = if (isPaidTask) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                            color = if (isPaidTask) AmberHighlight else MintAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (isPaidTask) {
                // Dedicated Gold Paid Task Reward & Advertiser Contact Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF221908),
                    border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paid_task_reward_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.rewardValueLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "💰 ${banner.rewardText}",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberHighlight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("paid_task_reward_text")
                        )
                        if (banner.advertiserContact.isNotBlank()) {
                            HorizontalDivider(color = AmberHighlight.copy(alpha = 0.25f))
                            Text(
                                text = "${strings.advertiserContactLabel}: ${banner.advertiserContact}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                modifier = Modifier.testTag("paid_task_contact_label")
                            )
                        }
                    }
                }
            }

            // Problem-solution description
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = banner.localizedDescription(language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(14.dp)
                )
            }

            // Real Clicks Counter + Dynamic Smart Star Rating Row
            val smartRating = calculateSmartRating(banner.realClicks)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoralPrimary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                strings.realClicksFormat,
                                banner.realClicks
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("real_clicks_counter")
                        )
                    }

                    // Dynamic Star Rating Pill beside Real Clicks
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberHighlight.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("smart_star_rating")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            repeat(5) { index ->
                                val isFilled = index < smartRating.filledStars
                                Icon(
                                    imageVector = if (isFilled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = null,
                                    tint = if (isFilled) AmberHighlight else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = smartRating.formattedScore,
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberHighlight,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("smart_star_score")
                            )
                        }
                    }
                }

                if (hasAlreadyClicked) {
                    Text(
                        text = strings.clickCountedNotice,
                        style = MaterialTheme.typography.labelMedium,
                        color = VerifiedGreen
                    )
                }
            }

            // Urgency Badge when product has 200+ real clicks
            if (banner.realClicks >= 200) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberHighlight.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("urgency_trending_badge")
                ) {
                    Text(
                        text = strings.urgencyTrendingBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberHighlight,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Optional Promo Code dashed copy box
            if (banner.promoCode.isNotBlank()) {
                PromoCodeCopyBox(
                    promoCode = banner.promoCode,
                    strings = strings,
                    onCopiedNotice = onCopiedContactNotice
                )
            }

            // Primary CTA Button
            Button(
                onClick = {
                    if (isPaidTask) {
                        onContactAdvertiser()
                        val contactUrl = buildAdvertiserContactActionUrl(banner.advertiserContact)
                        val launched = if (contactUrl != null) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(contactUrl)))
                            }.isSuccess
                        } else {
                            false
                        }
                        if (!launched && banner.advertiserContact.isNotBlank()) {
                            clipboardManager.setText(AnnotatedString(banner.advertiserContact))
                            onCopiedContactNotice(
                                String.format(
                                    java.util.Locale.US,
                                    strings.advertiserContactFallbackCopied,
                                    banner.advertiserContact
                                )
                            )
                        }
                    } else {
                        onOpenInAppBrowser()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPaidTask) AmberHighlight else CoralPrimary,
                    contentColor = if (isPaidTask) Color.Black else Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("product_cta_button")
            ) {
                Icon(
                    imageVector = when (banner.actionType) {
                        ActionType.BUY -> Icons.Rounded.ShoppingCart
                        ActionType.REGISTER -> Icons.Rounded.EditNote
                        ActionType.DOWNLOAD -> Icons.Rounded.Download
                        ActionType.PAID_TASK -> Icons.Rounded.Paid
                    },
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.ctaFor(banner.actionType),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            HorizontalDivider(color = BorderSubtle)

            // Affiliate Disclaimer
            Text(
                text = strings.affiliateDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun PromoCodeCopyBox(
    promoCode: String,
    strings: AppStrings,
    onCopiedNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cleanCode = promoCode.trim()
    if (cleanCode.isEmpty()) return

    val clipboardManager = LocalClipboardManager.current
    val dashColor = AmberHighlight.copy(alpha = 0.85f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AmberHighlight.copy(alpha = 0.08f))
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                    )
                )
            }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("promo_code_box")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = strings.promoCodeBoxTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberHighlight,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = cleanCode,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(cleanCode))
                    onCopiedNotice(strings.promoCodeCopiedToast)
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberHighlight,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("promo_code_copy_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = strings.promoCodeCopyButton,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.promoCodeCopyButton,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

