package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.AppStrings
import com.example.localization.actionLabelFor
import com.example.localization.badgeFor
import com.example.model.ActionType
import com.example.model.AppLanguage
import com.example.model.GuideArticle
import com.example.model.ReelCategory
import com.example.model.ReelVideo
import com.example.model.RewardType
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.VerificationStatus
import com.example.model.isValidHttpsUrl
import com.example.model.verifyAffiliateUrl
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
import com.example.ui.theme.VerifiedGreenBg
import kotlinx.coroutines.launch

sealed class EditablePostTarget {
    data class Reel(val reel: ReelVideo) : EditablePostTarget()
    data class Guide(val guide: GuideArticle) : EditablePostTarget()
}

@Composable
fun PostOptionsMenuButton(
    strings: AppStrings,
    testTagPrefix: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier
                .size(48.dp)
                .testTag("${testTagPrefix}_options_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = strings.postOptionsMenuDesc,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SurfaceElevated
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = strings.editPostMenuLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = MintAccent,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    onEdit()
                },
                modifier = Modifier.testTag("${testTagPrefix}_edit_option")
            )
            DropdownMenuItem(
                text = {
                    Text(
                        text = strings.deletePostMenuLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorRed,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    onDelete()
                },
                modifier = Modifier.testTag("${testTagPrefix}_delete_option")
            )
        }
    }
}

@Composable
fun DeletePostConfirmDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = strings.deletePostConfirmTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = strings.deletePostConfirmBody,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_delete_post_button")
            ) {
                Text(
                    text = strings.deletePostConfirmButton,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("cancel_delete_post_button")
            ) {
                Text(
                    text = strings.deletePostCancelButton,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
fun EditPostModal(
    target: EditablePostTarget,
    language: AppLanguage,
    trustedDomains: TrustedDomainsConfig,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSaveReel: suspend (
        reel: ReelVideo,
        title: String,
        onVideoText: String,
        category: ReelCategory,
        targetCountry: TargetCountry,
        enableBanner: Boolean,
        actionType: ActionType,
        productName: String,
        priceUsd: Double,
        rewardText: String,
        rewardType: RewardType,
        promoCode: String,
        bannerUrl: String
    ) -> Result<Unit>,
    onSaveGuide: suspend (
        guide: GuideArticle,
        title: String,
        content: String,
        targetCountry: TargetCountry,
        enableBanner: Boolean,
        actionType: ActionType,
        productName: String,
        priceUsd: Double,
        rewardText: String,
        rewardType: RewardType,
        promoCode: String,
        bannerUrl: String
    ) -> Result<Unit>,
    onSavedToast: (String) -> Unit
) {
    val existingBanner = when (target) {
        is EditablePostTarget.Reel -> target.reel.affiliateBanner
        is EditablePostTarget.Guide -> target.guide.affiliateBanner
    }
    val hasExistingBanner = existingBanner != null

    var title by remember(target) {
        mutableStateOf(
            when (target) {
                is EditablePostTarget.Reel -> target.reel.localizedTitle(language)
                is EditablePostTarget.Guide -> target.guide.title
            }
        )
    }
    var onVideoText by remember(target) {
        mutableStateOf(
            when (target) {
                is EditablePostTarget.Reel -> target.reel.onVideoText
                is EditablePostTarget.Guide -> ""
            }
        )
    }
    var guideContent by remember(target) {
        mutableStateOf(
            when (target) {
                is EditablePostTarget.Reel -> ""
                is EditablePostTarget.Guide -> target.guide.content
            }
        )
    }
    var selectedCategory by remember(target) {
        mutableStateOf(
            when (target) {
                is EditablePostTarget.Reel -> target.reel.category.let {
                    if (it == ReelCategory.ALL) ReelCategory.HACKS else it
                }
                is EditablePostTarget.Guide -> ReelCategory.HACKS
            }
        )
    }
    var selectedCountry by remember(target) {
        mutableStateOf(
            when (target) {
                is EditablePostTarget.Reel -> target.reel.targetCountry
                is EditablePostTarget.Guide -> target.guide.targetCountry
            }
        )
    }
    var countryMenuExpanded by remember { mutableStateOf(false) }

    var enableBanner by remember(target) { mutableStateOf(hasExistingBanner) }
    var actionType by remember(target) { mutableStateOf(existingBanner?.actionType ?: ActionType.BUY) }
    var productName by remember(target) { mutableStateOf(existingBanner?.localizedProductName(language).orEmpty()) }
    var priceText by remember(target) {
        mutableStateOf(
            existingBanner?.priceUsd?.takeIf { it > 0.0 }?.toString().orEmpty()
        )
    }
    var rewardText by remember(target) { mutableStateOf(existingBanner?.rewardText.orEmpty()) }
    var rewardType by remember(target) { mutableStateOf(existingBanner?.rewardType ?: RewardType.MOBILE_TOPUP) }
    var promoCode by remember(target) { mutableStateOf(existingBanner?.promoCode.orEmpty()) }
    var bannerUrl by remember(target) { mutableStateOf(existingBanner?.url.orEmpty()) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val liveUrlStatus = remember(bannerUrl, trustedDomains) {
        verifyAffiliateUrl(bannerUrl, trustedDomains)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MintAccent,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = MintAccent,
        unfocusedLabelColor = TextSecondary,
        cursorColor = MintAccent,
        focusedContainerColor = SurfaceElevated,
        unfocusedContainerColor = SurfaceElevated
    )

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("edit_post_modal"),
            color = ObsidianBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceDark)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (target is EditablePostTarget.Reel) {
                            strings.editReelModalTitle
                        } else {
                            strings.editGuideModalTitle
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 6.dp)
                    )
                    IconButton(
                        onClick = { if (!isSaving) onDismiss() },
                        modifier = Modifier.testTag("edit_post_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = TextPrimary
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Title
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it.take(if (target is EditablePostTarget.Reel) 200 else 180)
                            errorMessage = null
                        },
                        label = { Text(strings.editPostTitleLabel) },
                        singleLine = target is EditablePostTarget.Reel,
                        maxLines = if (target is EditablePostTarget.Reel) 2 else 3,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_post_title_input")
                    )

                    if (target is EditablePostTarget.Reel) {
                        // On-Video Highlight Text
                        OutlinedTextField(
                            value = onVideoText,
                            onValueChange = { onVideoText = it.take(120) },
                            label = { Text(strings.editReelOnVideoTextLabel) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_reel_on_video_text_input")
                        )

                        // Category Selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.editPostCategoryLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ReelCategory.entries.filter { it != ReelCategory.ALL }) { cat ->
                                    val selected = cat == selectedCategory
                                    Surface(
                                        onClick = { selectedCategory = cat },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) MintAccent.copy(alpha = 0.22f) else SurfaceElevated,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MintAccent else BorderSubtle
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = cat.localizedLabel(language),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MintAccent else TextPrimary,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Guide Body Content
                        OutlinedTextField(
                            value = guideContent,
                            onValueChange = {
                                guideContent = it.take(12000)
                                errorMessage = null
                            },
                            label = { Text(strings.editGuideBodyLabel) },
                            minLines = 6,
                            maxLines = 14,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_guide_body_input")
                        )
                    }

                    // Target Country Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.selectCountryTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box {
                            Surface(
                                onClick = { countryMenuExpanded = true },
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceElevated,
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("edit_post_country_selector")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${selectedCountry.flag} ${selectedCountry.localizedName(language)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                }
                            }
                            CountryDropdownPopup(
                                expanded = countryMenuExpanded,
                                selectedCountry = selectedCountry,
                                language = language,
                                strings = strings,
                                onDismiss = { countryMenuExpanded = false },
                                onSelectCountry = {
                                    selectedCountry = it
                                    countryMenuExpanded = false
                                }
                            )
                        }
                    }

                    HorizontalDivider(color = BorderSubtle)

                    // Marketing Banner Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (hasExistingBanner) {
                                strings.editPostBannerSectionTitle
                            } else {
                                strings.editPostAddBannerToggle
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = AmberHighlight,
                            fontWeight = FontWeight.Bold
                        )
                        if (!hasExistingBanner) {
                            Switch(
                                checked = enableBanner,
                                onCheckedChange = { enableBanner = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = MintAccent
                                )
                            )
                        }
                    }

                    if (existingBanner != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MintAccent.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = String.format(
                                    java.util.Locale.US,
                                    strings.editPostPreservedClicksFormat,
                                    existingBanner.realClicks
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MintAccent,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (enableBanner) {
                        // Action Type Chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ActionType.entries) { type ->
                                val selected = type == actionType
                                Surface(
                                    onClick = { actionType = type },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) AmberHighlight.copy(alpha = 0.2f) else SurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) AmberHighlight else BorderSubtle
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "${type.emoji} ${strings.actionLabelFor(type)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) AmberHighlight else TextPrimary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        // Banner Title / Product Name
                        OutlinedTextField(
                            value = productName,
                            onValueChange = { productName = it.take(150) },
                            label = { Text(strings.productNameLabel) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_banner_product_name_input")
                        )

                        // Price USD or Paid Task Reward fields
                        if (actionType == ActionType.PAID_TASK) {
                            OutlinedTextField(
                                value = rewardText,
                                onValueChange = { rewardText = it.take(300) },
                                label = { Text(strings.paidTaskTitleLabel) },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("edit_banner_reward_input")
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(RewardType.entries) { rt ->
                                    val selected = rt == rewardType
                                    Surface(
                                        onClick = { rewardType = rt },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) AmberHighlight.copy(alpha = 0.22f) else SurfaceElevated,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) AmberHighlight else BorderSubtle
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = rt.localizedLabel(language),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) AmberHighlight else TextPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        } else if (actionType != ActionType.REGISTER) {
                            OutlinedTextField(
                                value = priceText,
                                onValueChange = { input ->
                                    priceText = input.filter { ch -> ch.isDigit() || ch == '.' }.take(12)
                                },
                                label = { Text(strings.productPriceLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("edit_banner_price_input")
                            )
                        }

                        // Promo Code (Optional)
                        OutlinedTextField(
                            value = promoCode,
                            onValueChange = { promoCode = it.take(40) },
                            label = { Text(strings.promoCodeLabel) },
                            placeholder = { Text(strings.promoCodePlaceholder) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_banner_promo_code_input")
                        )

                        // External URL + Live Smart Auto-Verification Badge
                        OutlinedTextField(
                            value = bannerUrl,
                            onValueChange = {
                                bannerUrl = it.take(1000)
                                errorMessage = null
                            },
                            label = { Text(strings.affiliateUrlLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_banner_url_input")
                        )

                        if (bannerUrl.isNotBlank()) {
                            val isVerified = liveUrlStatus.isVerified
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isVerified) VerifiedGreenBg else SurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isVerified) VerifiedGreen.copy(alpha = 0.7f) else BorderSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("edit_banner_url_verification_pill")
                            ) {
                                Text(
                                    text = if (isVerified) {
                                        "✅ ${strings.badgeFor(liveUrlStatus)}"
                                    } else if (liveUrlStatus == VerificationStatus.INVALID_PROTOCOL) {
                                        strings.editPostInvalidBannerUrlError
                                    } else {
                                        strings.externalLinkBadge
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isVerified) VerifiedGreen else TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = ErrorRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Save Button
                    Button(
                        enabled = !isSaving,
                        onClick = {
                            val trimmedTitle = title.trim()
                            val trimmedBody = guideContent.trim()
                            val trimmedUrl = bannerUrl.trim()
                            when {
                                trimmedTitle.length < 3 -> {
                                    errorMessage = strings.editPostInvalidTitleError
                                }
                                target is EditablePostTarget.Guide && trimmedBody.length < 10 -> {
                                    errorMessage = strings.editPostInvalidGuideBodyError
                                }
                                enableBanner && !isValidHttpsUrl(trimmedUrl) -> {
                                    errorMessage = strings.editPostInvalidBannerUrlError
                                }
                                else -> {
                                    isSaving = true
                                    errorMessage = null
                                    val parsedPrice = priceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                                    scope.launch {
                                        val result = when (target) {
                                            is EditablePostTarget.Reel -> onSaveReel(
                                                target.reel,
                                                trimmedTitle,
                                                onVideoText,
                                                selectedCategory,
                                                selectedCountry,
                                                enableBanner,
                                                actionType,
                                                productName,
                                                parsedPrice,
                                                rewardText,
                                                rewardType,
                                                promoCode,
                                                trimmedUrl
                                            )
                                            is EditablePostTarget.Guide -> onSaveGuide(
                                                target.guide,
                                                trimmedTitle,
                                                trimmedBody,
                                                selectedCountry,
                                                enableBanner,
                                                actionType,
                                                productName,
                                                parsedPrice,
                                                rewardText,
                                                rewardType,
                                                promoCode,
                                                trimmedUrl
                                            )
                                        }
                                        isSaving = false
                                        result.onSuccess {
                                            onSavedToast(strings.editPostSavedToast)
                                            onDismiss()
                                        }.onFailure {
                                            errorMessage = strings.editPostFailedToast
                                        }
                                    }
                                }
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
                            .testTag("edit_post_save_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.editPostSavingLabel, fontWeight = FontWeight.Bold)
                        } else {
                            Text(strings.editPostSaveButton, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
