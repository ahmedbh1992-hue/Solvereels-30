package com.example.ui.components

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.auth.GoogleSignInButton
import com.example.localization.AppStrings
import com.example.localization.actionLabelFor
import com.example.localization.badgeFor
import com.example.model.ActionType
import com.example.model.AppLanguage
import com.example.model.DailyUploadQuota
import com.example.model.RewardType
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.VerificationStatus
import com.example.model.isAmazonUrl
import com.example.model.isAutoVerifiedCpaOffer
import com.example.model.isValidHttpsUrl
import com.example.model.verifyAffiliateUrl
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ExternalGray
import com.example.ui.theme.ExternalGrayBg
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import kotlinx.coroutines.launch

@Composable
fun GoogleSignInModal(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onOpenTerms: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var authError by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC07090E))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("google_sign_in_modal"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceDark,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(CoralPrimary, MintAccent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_auth_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = TextSecondary
                        )
                    }
                }

                Text(
                    text = strings.authModalTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = strings.authModalSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                AnimatedVisibility(visible = !authError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                GoogleSignInButton(
                    label = strings.signInWithGoogleButton,
                    onAuthSuccess = {
                        authError = null
                        onAuthSuccess()
                    },
                    onAuthError = { err ->
                        authError = err
                    }
                )

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("continue_guest_button")
                ) {
                    Text(
                        text = strings.continueBrowsingGuestButton,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                TextButton(
                    onClick = onOpenTerms,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auth_modal_terms_button")
                ) {
                    Text(
                        text = strings.termsAndPrivacyLink,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    strings: AppStrings,
    onToggleLanguage: () -> Unit,
    onOpenTerms: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var authError by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("auth_screen"),
        color = ObsidianBg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF13192A),
                            ObsidianBg,
                            Color(0xFF0B0E16)
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(24.dp),
                color = SurfaceGlass,
                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("auth_language_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = strings.switchLangLabel,
                        tint = MintAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.switchLangLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CoralPrimary, MintAccent))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = strings.appTitle,
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = strings.authWelcomeTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = strings.authWelcomeSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                AnimatedVisibility(visible = !authError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                GoogleSignInButton(
                    label = strings.signInWithGoogleButton,
                    onAuthSuccess = {
                        authError = null
                        onAuthSuccess()
                    },
                    onAuthError = { err ->
                        authError = err
                    }
                )

                TextButton(
                    onClick = onOpenTerms,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auth_terms_button")
                ) {
                    Text(
                        text = strings.termsAndPrivacyLink,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatePostModal(
    language: AppLanguage,
    defaultCountry: TargetCountry,
    dailyQuota: DailyUploadQuota,
    trustedDomains: TrustedDomainsConfig = TrustedDomainsConfig(),
    strings: AppStrings,
    onDismiss: () -> Unit,
    onUpgradeToVip: () -> Unit,
    onPublishSuspend: suspend (
        context: Context,
        title: String,
        onVideoText: String,
        tag: String,
        durationSeconds: Int,
        targetCountry: TargetCountry,
        localVideoUri: String,
        includeBanner: Boolean,
        actionType: ActionType,
        productName: String,
        priceInput: String,
        affiliateUrl: String,
        productImageUri: String?,
        rewardText: String,
        rewardType: RewardType?,
        advertiserContact: String,
        promoCode: String,
        onStageAndProgress: (stageIndex: Int, progress: Float) -> Unit
    ) -> Result<Unit>,
    onPublishedSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var detectedDurationSec by remember { mutableIntStateOf(15) }
    var title by remember { mutableStateOf("") }
    var onVideoText by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var targetCountry by remember { mutableStateOf(defaultCountry) }
    var countryPickerExpanded by remember { mutableStateOf(false) }

    var includeBanner by remember { mutableStateOf(false) }
    var actionType by remember { mutableStateOf(ActionType.BUY) }
    var selectedProductImageUri by remember { mutableStateOf<Uri?>(null) }
    var showImageUrlField by remember { mutableStateOf(false) }
    var productImageUrl by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var affiliateUrl by remember { mutableStateOf("") }
    var rewardText by remember { mutableStateOf("") }
    var selectedRewardType by remember { mutableStateOf(RewardType.MOBILE_TOPUP) }
    var advertiserContact by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }

    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var uploadStageIndex by remember { mutableIntStateOf(0) }
    var uploadErrorMessage by remember { mutableStateOf<String?>(null) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedVideoUri = uri
                detectedDurationSec = extractVideoDurationSeconds(context, uri)
                uploadErrorMessage = null
            }
        }
    )

    val productImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedProductImageUri = uri
                productImageUrl = ""
                showImageUrlField = false
            }
        }
    )

    val effectiveProductImageUri = selectedProductImageUri?.toString()
        ?: productImageUrl.trim().takeIf { it.isNotBlank() }

    val hasPickedVideo = selectedVideoUri != null
    val isDurationValid = detectedDurationSec in 1..30
    val liveUrlStatus = verifyAffiliateUrl(affiliateUrl, trustedDomains)
    val isCpaDetected = isAutoVerifiedCpaOffer(
        url = affiliateUrl,
        actionType = actionType,
        tag = tag,
        customDomains = trustedDomains
    )
    val effectiveLiveStatus = when {
        actionType == ActionType.PAID_TASK -> VerificationStatus.VERIFIED_CPA_OFFER
        liveUrlStatus == VerificationStatus.INVALID_PROTOCOL -> VerificationStatus.INVALID_PROTOCOL
        liveUrlStatus.isVerified -> liveUrlStatus
        isCpaDetected -> VerificationStatus.VERIFIED_CPA_OFFER
        else -> liveUrlStatus
    }
    val isBannerValid = !includeBanner || if (actionType == ActionType.PAID_TASK) {
        productName.isNotBlank() && rewardText.isNotBlank() && advertiserContact.isNotBlank()
    } else {
        productName.isNotBlank() && isValidHttpsUrl(affiliateUrl)
    }
    val canPublish = !dailyQuota.isExhausted &&
        hasPickedVideo &&
        isDurationValid &&
        title.isNotBlank() &&
        isBannerValid &&
        !isUploading

    BackHandler(enabled = !isUploading, onBack = onDismiss)

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("create_post_modal"),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Modal Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onDismiss,
                    enabled = !isUploading,
                    modifier = Modifier.testTag("create_post_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = TextPrimary
                    )
                }

                Text(
                    text = strings.createPostTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(48.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Daily Upload Limit Counter Badge
                val quotaText = if (dailyQuota.isUnlimited) {
                    strings.dailyUploadUnlimitedAdminLabel
                } else {
                    String.format(
                        java.util.Locale.US,
                        strings.dailyUploadRemainingFormat,
                        dailyQuota.remainingToday,
                        dailyQuota.maxDailyPosts
                    )
                }
                val quotaAccent = when {
                    dailyQuota.isUnlimited -> AmberHighlight
                    dailyQuota.isExhausted -> ErrorRed
                    dailyQuota.isVip -> AmberHighlight
                    else -> MintAccent
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = quotaAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, quotaAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_upload_quota_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = quotaAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = quotaText,
                            style = MaterialTheme.typography.labelLarge,
                            color = quotaAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Daily Limit Exhausted Alert + VIP Upgrade Option
                if (dailyQuota.isExhausted) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ErrorRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_upload_limit_alert")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (dailyQuota.isVip) {
                                    strings.dailyUploadLimitReachedVipAlert
                                } else {
                                    strings.dailyUploadLimitReachedStandardAlert
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!dailyQuota.isVip) {
                                Button(
                                    onClick = onUpgradeToVip,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AmberHighlight,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("daily_limit_upgrade_vip_button")
                                ) {
                                    Text(
                                        text = strings.upgradeToVipButton,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Video Upload Card with Prominent 30s Bilingual Hint
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceDark,
                    border = BorderStroke(
                        1.dp,
                        if (isDurationValid) MintAccent.copy(alpha = 0.45f) else ErrorRed
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Prominent Guidance Banner
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmberHighlight.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.videoUploadBanner,
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberHighlight,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .testTag("upload_guidance_banner")
                            )
                        }

                        // Zero-permission Photo Picker button
                        OutlinedButton(
                            onClick = {
                                videoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pick_video_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideoLibrary,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.pickVideoFromGallery,
                                color = MintAccent,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        // Duration & picked video check result
                        if (!hasPickedVideo) {
                            Text(
                                text = strings.videoRequiredNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberHighlight,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDurationValid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (isDurationValid) VerifiedGreen else ErrorRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isDurationValid) {
                                        String.format(java.util.Locale.US, strings.durationValidFormat, detectedDurationSec)
                                    } else {
                                        strings.durationTooLongError
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDurationValid) VerifiedGreen else ErrorRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = null,
                                    tint = MintAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.cloudinaryNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Video Title / Caption & Optional On-Video Highlight Text
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(200) },
                    label = { Text(strings.titleLabel) },
                    placeholder = { Text(strings.titlePlaceholder, color = TextSecondary) },
                    minLines = 2,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_title_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = onVideoText,
                        onValueChange = { onVideoText = it.take(80) },
                        label = { Text(strings.onVideoTextLabel) },
                        placeholder = { Text(strings.onVideoTextPlaceholder, color = TextSecondary) },
                        supportingText = {
                            Text(
                                text = "${strings.onVideoTextHelper} (${onVideoText.length}/80)",
                                color = TextSecondary
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AmberHighlight,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_overlay_text_input")
                    )

                    AnimatedVisibility(visible = onVideoText.isNotBlank()) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xB8090B10),
                                border = BorderStroke(
                                    1.2.dp,
                                    Brush.horizontalGradient(
                                        listOf(
                                            MintAccent.copy(alpha = 0.7f),
                                            CoralPrimary.copy(alpha = 0.7f)
                                        )
                                    )
                                )
                            ) {
                                Text(
                                    text = onVideoText.trim(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text(strings.tagLabel) },
                    placeholder = { Text(strings.tagPlaceholder, color = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_tag_input")
                )

                // Target Country Searchable Scrollable Dropdown
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.targetCountryLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { countryPickerExpanded = true },
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceDark,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_post_country_selector")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = targetCountry.flag,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (targetCountry == TargetCountry.ALL) {
                                            "${strings.allGlobalLabel} (${targetCountry.currencyCode})"
                                        } else {
                                            "${targetCountry.localizedName(language)} (${targetCountry.currencyCode})"
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = strings.targetCountryLabel,
                                    tint = TextSecondary
                                )
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            CountryDropdownPopup(
                                expanded = countryPickerExpanded,
                                selectedCountry = targetCountry,
                                language = language,
                                strings = strings,
                                onDismiss = { countryPickerExpanded = false },
                                onSelectCountry = { targetCountry = it },
                                alignment = Alignment.TopStart,
                                menuWidth = 310.dp
                            )
                        }
                    }
                }

                // Optional Smart Affiliate Banner Toggle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.addAffiliateToggle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = includeBanner,
                                onCheckedChange = { includeBanner = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = CoralPrimary
                                ),
                                modifier = Modifier.testTag("affiliate_banner_toggle")
                            )
                        }

                        AnimatedVisibility(visible = includeBanner) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Action Type Selector (4 actions including Paid Task)
                                Text(
                                    text = strings.actionTypeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    ActionType.entries.forEach { type ->
                                        val isSelected = actionType == type
                                        val isPaidTask = type == ActionType.PAID_TASK
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { actionType = type },
                                            label = {
                                                Text("${type.emoji} ${strings.actionLabelFor(type)}")
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = if (isPaidTask) {
                                                    AmberHighlight.copy(alpha = 0.24f)
                                                } else {
                                                    CoralPrimary.copy(alpha = 0.24f)
                                                },
                                                selectedLabelColor = if (isPaidTask) AmberHighlight else CoralPrimary
                                            ),
                                            modifier = Modifier.testTag("action_type_chip_${type.name}")
                                        )
                                    }
                                }

                                // Product or Offer Image Section (Upload or Direct URL + Live Preview)
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = strings.productImageLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextSecondary,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                        TextButton(
                                            onClick = { showImageUrlField = !showImageUrlField },
                                            modifier = Modifier.testTag("toggle_product_image_url_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Link,
                                                contentDescription = null,
                                                tint = MintAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = strings.orPasteImageUrl,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MintAccent
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = {
                                            productImagePickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = SurfaceElevated,
                                        border = BorderStroke(
                                            1.dp,
                                            if (effectiveProductImageUri != null) MintAccent.copy(alpha = 0.6f)
                                            else BorderSubtle
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(124.dp)
                                            .testTag("product_image_upload_box")
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (effectiveProductImageUri != null) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                                    contentDescription = null,
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                                AsyncImage(
                                                    model = effectiveProductImageUri,
                                                    contentDescription = strings.productImageLabel,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .testTag("product_image_live_preview")
                                                )
                                                Surface(
                                                    shape = CircleShape,
                                                    color = ObsidianBg.copy(alpha = 0.78f),
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(6.dp)
                                                ) {
                                                    IconButton(
                                                        onClick = {
                                                            selectedProductImageUri = null
                                                            productImageUrl = ""
                                                        },
                                                        modifier = Modifier.testTag("clear_product_image_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = strings.removeProductImage,
                                                            tint = TextPrimary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            } else {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.padding(12.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                                        contentDescription = strings.uploadProductImagePrompt,
                                                        tint = CoralPrimary,
                                                        modifier = Modifier.size(30.dp)
                                                    )
                                                    Text(
                                                        text = strings.uploadProductImagePrompt,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = TextPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    AnimatedVisibility(visible = showImageUrlField) {
                                        OutlinedTextField(
                                            value = productImageUrl,
                                            onValueChange = {
                                                productImageUrl = it
                                                if (it.isNotBlank()) {
                                                    selectedProductImageUri = null
                                                }
                                            },
                                            label = { Text(strings.orPasteImageUrl) },
                                            placeholder = {
                                                Text(strings.productImageUrlPlaceholder, color = TextSecondary)
                                            },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MintAccent,
                                                unfocusedBorderColor = BorderSubtle,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("product_image_url_input")
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = productName,
                                    onValueChange = { productName = it },
                                    label = {
                                        Text(
                                            if (actionType == ActionType.PAID_TASK) {
                                                strings.paidTaskTitleLabel
                                            } else {
                                                strings.productNameLabel
                                            }
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            if (actionType == ActionType.PAID_TASK) {
                                                strings.paidTaskTitlePlaceholder
                                            } else {
                                                strings.productNamePlaceholder
                                            },
                                            color = TextSecondary
                                        )
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = if (actionType == ActionType.PAID_TASK) AmberHighlight else CoralPrimary,
                                        unfocusedBorderColor = BorderSubtle,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("product_name_input")
                                )

                                if (actionType == ActionType.PAID_TASK) {
                                    // Free-text reward input (no default amount)
                                    OutlinedTextField(
                                        value = rewardText,
                                        onValueChange = { rewardText = it },
                                        label = { Text(strings.rewardValueLabel) },
                                        placeholder = { Text(strings.rewardValuePlaceholder, color = TextSecondary) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = AmberHighlight,
                                            unfocusedBorderColor = BorderSubtle,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("paid_task_reward_input")
                                    )

                                    // Reward Type category selector
                                    Text(
                                        text = strings.rewardTypeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextSecondary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        RewardType.entries.forEach { rType ->
                                            FilterChip(
                                                selected = selectedRewardType == rType,
                                                onClick = { selectedRewardType = rType },
                                                label = { Text(rType.localizedLabel(language)) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AmberHighlight.copy(alpha = 0.24f),
                                                    selectedLabelColor = AmberHighlight
                                                ),
                                                modifier = Modifier.testTag("reward_type_chip_${rType.name}")
                                            )
                                        }
                                    }

                                    // Advertiser contact input
                                    OutlinedTextField(
                                        value = advertiserContact,
                                        onValueChange = { advertiserContact = it },
                                        label = { Text(strings.advertiserContactLabel) },
                                        placeholder = { Text(strings.advertiserContactPlaceholder, color = TextSecondary) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = AmberHighlight,
                                            unfocusedBorderColor = BorderSubtle,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("paid_task_contact_input")
                                    )

                                    if (isCpaDetected) {
                                        CpaAutoVerifiedNoticeCard(
                                            strings = strings,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else {
                                    if (actionType != ActionType.REGISTER) {
                                        OutlinedTextField(
                                            value = priceInput,
                                            onValueChange = { priceInput = it },
                                            label = {
                                                Text(
                                                    String.format(
                                                        java.util.Locale.US,
                                                        strings.productPriceLabel,
                                                        targetCountry.currencyCode
                                                    )
                                                )
                                            },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = CoralPrimary,
                                                unfocusedBorderColor = BorderSubtle,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("product_price_input")
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MintAccent.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "${strings.actionRegister}: ${strings.freeLabel}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MintAccent,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = affiliateUrl,
                                        onValueChange = { affiliateUrl = it },
                                        label = { Text(strings.affiliateUrlLabel) },
                                        placeholder = { Text(strings.affiliateUrlPlaceholder, color = TextSecondary) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CoralPrimary,
                                            unfocusedBorderColor = BorderSubtle,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("affiliate_url_input")
                                    )

                                    // Live Smart Auto-Verification Engine feedback while typing/pasting
                                    if (affiliateUrl.isNotBlank()) {
                                        when {
                                            effectiveLiveStatus == VerificationStatus.INVALID_PROTOCOL -> {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = ErrorRed.copy(alpha = 0.14f),
                                                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.7f)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("invalid_protocol_error")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.ErrorOutline,
                                                            contentDescription = null,
                                                            tint = ErrorRed,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = strings.invalidHttpsProtocolError,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = ErrorRed,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                            effectiveLiveStatus.isVerified -> {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = VerifiedGreenBg,
                                                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.65f)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("auto_verified_notice")
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.CheckCircle,
                                                                contentDescription = null,
                                                                tint = VerifiedGreen,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Text(
                                                                text = String.format(
                                                                    java.util.Locale.US,
                                                                    strings.autoVerifiedLinkSuccessFormat,
                                                                    strings.badgeFor(effectiveLiveStatus)
                                                                ),
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = VerifiedGreen,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                        if (effectiveLiveStatus == VerificationStatus.VERIFIED_CPA_OFFER) {
                                                            Text(
                                                                text = strings.verifiedCpaBadgeLabel,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = AmberHighlight,
                                                                fontWeight = FontWeight.SemiBold,
                                                                modifier = Modifier.testTag("live_url_badge")
                                                            )
                                                        } else {
                                                            Surface(
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = SurfaceDark.copy(alpha = 0.65f),
                                                                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.45f))
                                                            ) {
                                                                Text(
                                                                    text = strings.badgeFor(effectiveLiveStatus),
                                                                    style = MaterialTheme.typography.labelMedium,
                                                                    color = VerifiedGreen,
                                                                    fontWeight = FontWeight.Bold,
                                                                    modifier = Modifier
                                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                                        .testTag("live_url_badge")
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            else -> {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = ExternalGrayBg,
                                                    border = BorderStroke(1.dp, ExternalGray.copy(alpha = 0.45f)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("unverified_external_notice")
                                                ) {
                                                    Text(
                                                        text = strings.unverifiedExternalLinkNotice,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = ExternalGray,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier = Modifier
                                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                                            .testTag("live_url_badge")
                                                    )
                                                }
                                            }
                                        }

                                        if (effectiveLiveStatus != VerificationStatus.INVALID_PROTOCOL &&
                                            targetCountry == TargetCountry.ALL &&
                                            isAmazonUrl(affiliateUrl)
                                        ) {
                                            Text(
                                                text = strings.amazonGeoRedirectHint,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MintAccent,
                                                modifier = Modifier.testTag("amazon_global_redirect_hint")
                                            )
                                        }
                                    } else if (isCpaDetected) {
                                        CpaAutoVerifiedNoticeCard(
                                            strings = strings,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = promoCode,
                                    onValueChange = { promoCode = it.take(40) },
                                    label = { Text(strings.promoCodeLabel) },
                                    placeholder = { Text(strings.promoCodePlaceholder) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AmberHighlight,
                                        unfocusedBorderColor = BorderSubtle,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedContainerColor = SurfaceElevated,
                                        unfocusedContainerColor = SurfaceElevated
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("promo_code_input")
                                )
                            }
                        }
                    }
                }

                if (isUploading) {
                    val stageLabel = when (uploadStageIndex) {
                        0 -> strings.uploadStepVideoLabel
                        1 -> strings.uploadStepImageLabel
                        else -> strings.uploadStepSavingLabel
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stageLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MintAccent
                        )
                        LinearProgressIndicator(
                            progress = { uploadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MintAccent,
                            trackColor = SurfaceElevated
                        )
                    }
                }

                AnimatedVisibility(visible = !uploadErrorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ErrorRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uploadErrorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val videoUriString = selectedVideoUri?.toString() ?: return@Button
                        isUploading = true
                        uploadProgress = 0.05f
                        uploadStageIndex = 0
                        uploadErrorMessage = null
                        scope.launch {
                            val result = onPublishSuspend(
                                context,
                                title,
                                onVideoText,
                                tag,
                                detectedDurationSec,
                                targetCountry,
                                videoUriString,
                                includeBanner,
                                actionType,
                                productName,
                                priceInput,
                                affiliateUrl,
                                effectiveProductImageUri,
                                rewardText,
                                if (actionType == ActionType.PAID_TASK) selectedRewardType else null,
                                advertiserContact,
                                promoCode
                            ) { stage, progress ->
                                uploadStageIndex = stage
                                uploadProgress = progress
                            }
                            isUploading = false
                            result.onSuccess {
                                onPublishedSuccess()
                            }.onFailure { err ->
                                uploadErrorMessage = String.format(
                                    java.util.Locale.US,
                                    strings.cloudinaryUploadFailedFormat,
                                    err.localizedMessage ?: "Error"
                                )
                            }
                        }
                    },
                    enabled = canPublish,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = SurfaceElevated,
                        disabledContentColor = TextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("publish_reel_button")
                ) {
                    Text(
                        text = strings.publishButton,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CpaAutoVerifiedNoticeCard(
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = VerifiedGreenBg,
        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.65f)),
        modifier = modifier.testTag("cpa_detected_notice")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = VerifiedGreen,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.cpaOfferDetectedMessage,
                    style = MaterialTheme.typography.labelLarge,
                    color = VerifiedGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SurfaceDark.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.65f)),
                modifier = Modifier.testTag("cpa_detected_badge_preview")
            ) {
                Text(
                    text = strings.verifiedCpaBadgeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private val CoralContainerCompat = Color(0xFF3E1621)

private fun extractVideoDurationSeconds(context: Context, uri: Uri): Int {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 15_000L
        ((durationMs + 500L) / 1000L).toInt().coerceAtLeast(1)
    } catch (_: Exception) {
        15
    } finally {
        runCatching { retriever.release() }
    }
}
