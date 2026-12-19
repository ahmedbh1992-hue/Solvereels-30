package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.model.extractCleanHost
import com.example.model.formatLocalPrice
import com.example.model.resolveSmartAmazonUrl
import com.example.model.verifyAffiliateUrl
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
import kotlinx.coroutines.delay

@Composable
fun InAppBrowserSheet(
    video: ReelVideo,
    selectedCountry: TargetCountry,
    language: AppLanguage,
    strings: AppStrings,
    trustedDomains: TrustedDomainsConfig = TrustedDomainsConfig(),
    onClose: () -> Unit
) {
    val banner = video.affiliateBanner ?: return
    val context = LocalContext.current
    val resolvedUrl = remember(banner.url, selectedCountry) {
        resolveSmartAmazonUrl(banner.url, selectedCountry)
    }
    val resolvedStatus = remember(resolvedUrl, trustedDomains) {
        verifyAffiliateUrl(resolvedUrl, trustedDomains)
    }
    val storeHost = remember(resolvedUrl) { extractCleanHost(resolvedUrl) }
    val isVerified = resolvedStatus.isVerified || banner.isManuallyVerifiedStore

    var loadProgress by remember(video.id) { mutableFloatStateOf(0.15f) }
    var isLoaded by remember(video.id) { mutableStateOf(false) }

    BackHandler(onBack = onClose)

    LaunchedEffect(video.id) {
        loadProgress = 0.25f
        delay(180)
        loadProgress = 0.68f
        delay(220)
        loadProgress = 1.0f
        delay(120)
        isLoaded = true
    }

    val priceLabel = if (banner.actionType == ActionType.REGISTER ||
        (banner.priceUsd <= 0.0 && banner.actionType == ActionType.DOWNLOAD)
    ) {
        strings.freeLabel
    } else {
        formatLocalPrice(
            priceUsd = banner.priceUsd,
            selectedCountry = selectedCountry,
            videoCountry = video.targetCountry
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("in_app_browser_overlay"),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Browser Toolbar (URL + Verification Badge + Close X)
            Surface(
                color = SurfaceDark,
                tonalElevation = 4.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("in_app_browser_close")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.closeLabel,
                                tint = TextPrimary
                            )
                        }

                        // Address Bar Pill
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isVerified) Icons.Rounded.Lock else Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = if (isVerified) VerifiedGreen else ExternalGray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = resolvedUrl,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Store Host + Verification Status Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isVerified) VerifiedGreenBg else ExternalGrayBg
                        ) {
                            Text(
                                text = "$storeHost • ${strings.badgeFor(resolvedStatus)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isVerified) VerifiedGreen else ExternalGray,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("in_app_browser_store_badge")
                            )
                        }
                    }

                    if (!isLoaded) {
                        LinearProgressIndicator(
                            progress = { loadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = MintAccent,
                            trackColor = SurfaceElevated
                        )
                    }
                }
            }

            // Browser Content Area
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (!isLoaded) {
                    Text(
                        text = strings.inAppBrowserLoading,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // Connection Security Header
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isVerified) VerifiedGreenBg.copy(alpha = 0.6f) else SurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (isVerified) VerifiedGreen.copy(alpha = 0.45f) else BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isVerified) Icons.Rounded.VerifiedUser else Icons.Rounded.Public,
                            contentDescription = null,
                            tint = if (isVerified) VerifiedGreen else ExternalGray,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isVerified) strings.secureConnection else strings.externalConnection,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = storeHost,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MintAccent.copy(alpha = 0.14f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }

                // Simulated Store / Offer Landing Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            val placeholderIcon = when (banner.actionType) {
                                ActionType.BUY -> Icons.Rounded.ShoppingCart
                                ActionType.REGISTER -> Icons.Rounded.EditNote
                                ActionType.DOWNLOAD -> Icons.Rounded.Download
                                ActionType.PAID_TASK -> Icons.Rounded.Paid
                            }
                            Icon(
                                imageVector = placeholderIcon,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier.size(56.dp)
                            )
                            if (banner.productImageRes != null) {
                                Image(
                                    painter = painterResource(id = banner.productImageRes),
                                    contentDescription = banner.localizedProductName(language),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (!banner.productImageUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = banner.productImageUri,
                                    contentDescription = banner.localizedProductName(language),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Text(
                            text = banner.localizedProductName(language),
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = banner.localizedDescription(language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MintAccent.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = priceLabel,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MintAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Text(
                                text = String.format(
                                    java.util.Locale.US,
                                    strings.realClicksFormat,
                                    banner.realClicks
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = CoralPrimary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = strings.simulatedDestinationTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = strings.simulatedDestinationBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Button(
                            onClick = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(resolvedUrl))
                                    context.startActivity(intent)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoralPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInBrowser,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${strings.ctaFor(banner.actionType)} — ${strings.openExternalBrowser}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = onClose,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = strings.closeLabel,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
