package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.localization.actionLabelFor
import com.example.localization.badgeFor
import com.example.model.ActionType
import com.example.model.AppLanguage
import com.example.model.RewardType
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.VerificationStatus
import com.example.model.buildGuideCanonicalUrl
import com.example.model.generateSeoSlug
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

@Composable
fun PostTypeChooserDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSelectReel: () -> Unit,
    onSelectGuide: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceDark,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("post_type_chooser_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.postTypeChooserTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("post_type_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = TextSecondary
                        )
                    }
                }
                Text(
                    text = strings.postTypeChooserSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Surface(
                    onClick = onSelectReel,
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("choose_post_reel_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CoralPrimary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideoLibrary,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.postTypeReelTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.postTypeReelSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Surface(
                    onClick = onSelectGuide,
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("choose_post_guide_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MintAccent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.postTypeGuideTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.postTypeGuideSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateGuideModal(
    language: AppLanguage,
    defaultCountry: TargetCountry,
    trustedDomains: TrustedDomainsConfig,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onPublishSuspend: suspend (
        context: Context,
        title: String,
        content: String,
        coverImageUri: String,
        targetCountry: TargetCountry,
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

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var coverImageUri by remember { mutableStateOf<String?>(null) }
    var targetCountry by remember { mutableStateOf(defaultCountry) }
    var countryDropdownExpanded by remember { mutableStateOf(false) }

    var includeBanner by remember { mutableStateOf(false) }
    var actionType by remember { mutableStateOf(ActionType.REGISTER) }
    var productName by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var affiliateUrl by remember { mutableStateOf("") }
    var productImageUri by remember { mutableStateOf<String?>(null) }
    var rewardText by remember { mutableStateOf("") }
    var rewardType by remember { mutableStateOf(RewardType.DIGITAL_PAYMENT) }
    var advertiserContact by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPublishing by remember { mutableStateOf(false) }
    var uploadStage by remember { mutableIntStateOf(0) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coverImageUri = uri.toString()
            errorMessage = null
        }
    }

    val productImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            productImageUri = uri.toString()
        }
    }

    val isPaidTask = actionType == ActionType.PAID_TASK
    val urlStatus = remember(affiliateUrl, trustedDomains) {
        verifyAffiliateUrl(affiliateUrl, trustedDomains)
    }
    val previewSlug = remember(title) { generateSeoSlug(title) }
    val previewUrl = remember(previewSlug) { buildGuideCanonicalUrl(previewSlug) }

    BackHandler(enabled = !isPublishing, onBack = onDismiss)

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("create_guide_modal"),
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
                    text = strings.createGuideTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { if (!isPublishing) onDismiss() },
                    modifier = Modifier.testTag("create_guide_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = TextSecondary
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
                // Featured Cover Image Picker (Cloudinary via PickVisualMedia)
                Text(
                    text = strings.guideCoverImageLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    onClick = {
                        if (!isPublishing) {
                            coverPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceDark,
                    border = BorderStroke(
                        1.dp,
                        if (coverImageUri != null) MintAccent else BorderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .testTag("guide_cover_picker_button")
                ) {
                    if (coverImageUri != null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = coverImageUri,
                                contentDescription = strings.guideCoverImageLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xAA000000),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .clickable { coverImageUri = null }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.removeProductImage,
                                    tint = Color.White,
                                    modifier = Modifier.padding(6.dp).size(18.dp)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.guideCoverPickPrompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // SEO Title
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(180)
                        errorMessage = null
                    },
                    label = { Text(strings.guideTitleLabel) },
                    placeholder = { Text(strings.guideTitlePlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guide_title_input")
                )

                // Live SEO Slug Preview
                if (title.trim().length >= 3) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceDark,
                        border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = previewUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = MintAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Body paragraphs
                OutlinedTextField(
                    value = content,
                    onValueChange = {
                        content = it.take(12000)
                        errorMessage = null
                    },
                    label = { Text(strings.guideBodyLabel) },
                    placeholder = { Text(strings.guideBodyPlaceholder) },
                    supportingText = {
                        Text(
                            text = strings.guideBodyHelper,
                            color = TextSecondary
                        )
                    },
                    minLines = 7,
                    maxLines = 14,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guide_body_input")
                )

                // Target Country Selector (21 countries + Global)
                Column {
                    Text(
                        text = strings.targetCountryLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Surface(
                            onClick = { countryDropdownExpanded = true },
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceDark,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("guide_country_selector")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${targetCountry.flag} ${targetCountry.localizedName(language)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                        }
                        CountryDropdownPopup(
                            expanded = countryDropdownExpanded,
                            selectedCountry = targetCountry,
                            language = language,
                            strings = strings,
                            onDismiss = { countryDropdownExpanded = false },
                            onSelectCountry = {
                                targetCountry = it
                                countryDropdownExpanded = false
                            },
                            alignment = Alignment.TopStart
                        )
                    }
                }

                // Optional Smart Marketing Banner Section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, if (includeBanner) MintAccent.copy(alpha = 0.45f) else BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.guideBannerSectionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = includeBanner,
                                onCheckedChange = { includeBanner = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MintAccent
                                ),
                                modifier = Modifier.testTag("guide_include_banner_switch")
                            )
                        }

                        if (includeBanner) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ActionType.entries.forEach { option ->
                                    val selected = option == actionType
                                    Surface(
                                        onClick = { actionType = option },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) CoralPrimary.copy(alpha = 0.2f) else SurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) CoralPrimary else BorderSubtle),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${option.emoji} ${strings.actionLabelFor(option)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) CoralPrimary else TextSecondary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = productName,
                                onValueChange = { productName = it.take(150) },
                                label = { Text(if (isPaidTask) strings.paidTaskTitleLabel else strings.productNameLabel) },
                                placeholder = { Text(if (isPaidTask) strings.paidTaskTitlePlaceholder else strings.productNamePlaceholder) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("guide_banner_name_input")
                            )

                            if (isPaidTask) {
                                OutlinedTextField(
                                    value = rewardText,
                                    onValueChange = { rewardText = it.take(300) },
                                    label = { Text(strings.rewardValueLabel) },
                                    placeholder = { Text(strings.rewardValuePlaceholder) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = advertiserContact,
                                    onValueChange = { advertiserContact = it.take(200) },
                                    label = { Text(strings.advertiserContactLabel) },
                                    placeholder = { Text(strings.advertiserContactPlaceholder) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                if (actionType != ActionType.REGISTER) {
                                    OutlinedTextField(
                                        value = priceInput,
                                        onValueChange = { priceInput = it.filter { c -> c.isDigit() || c == '.' }.take(12) },
                                        label = {
                                            Text(
                                                String.format(
                                                    java.util.Locale.US,
                                                    strings.productPriceLabel,
                                                    targetCountry.currencyCode
                                                )
                                            )
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                OutlinedTextField(
                                    value = affiliateUrl,
                                    onValueChange = {
                                        affiliateUrl = it.trim().take(1000)
                                        errorMessage = null
                                    },
                                    label = { Text(strings.affiliateUrlLabel) },
                                    placeholder = { Text(strings.affiliateUrlPlaceholder) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("guide_banner_url_input")
                                )

                                // Live Smart Auto-Verification Link Status
                                if (affiliateUrl.isNotBlank()) {
                                    val isValid = urlStatus.isVerified
                                    val isInvalidProto = urlStatus == VerificationStatus.INVALID_PROTOCOL
                                    val bannerColor = when {
                                        isInvalidProto -> ErrorRed
                                        isValid -> VerifiedGreen
                                        else -> AmberHighlight
                                    }
                                    val statusText = when {
                                        isInvalidProto -> strings.invalidHttpsProtocolError
                                        isValid -> String.format(
                                            java.util.Locale.US,
                                            strings.autoVerifiedLinkSuccessFormat,
                                            strings.badgeFor(urlStatus)
                                        )
                                        else -> strings.unverifiedExternalLinkNotice
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isValid) VerifiedGreenBg else bannerColor.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = bannerColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = statusText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = bannerColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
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
                                    .testTag("guide_promo_code_input")
                            )

                            // Optional Product Image
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        productImagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = MintAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = if (productImageUri != null) strings.receiptAttachedBadge else strings.uploadProductImagePrompt,
                                        color = MintAccent,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                if (productImageUri != null) {
                                    TextButton(
                                        onClick = { productImageUri = null },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(strings.removeProductImage, color = ErrorRed)
                                    }
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isPublishing) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = { uploadProgress.coerceIn(0f, 1f) },
                            color = MintAccent,
                            trackColor = SurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = if (uploadStage <= 1) strings.guideUploadingCoverLabel else strings.guideSavingLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Button(
                    onClick = {
                        when {
                            coverImageUri.isNullOrBlank() -> {
                                errorMessage = strings.guideCoverRequiredError
                            }
                            title.trim().length < 3 || content.trim().length < 10 -> {
                                errorMessage = strings.guideValidationError
                            }
                            includeBanner && !isPaidTask && affiliateUrl.isNotBlank() && !isValidHttpsUrl(affiliateUrl) -> {
                                errorMessage = strings.invalidHttpsProtocolError
                            }
                            else -> {
                                errorMessage = null
                                isPublishing = true
                                scope.launch {
                                    val result = onPublishSuspend(
                                        context,
                                        title,
                                        content,
                                        coverImageUri.orEmpty(),
                                        targetCountry,
                                        includeBanner,
                                        actionType,
                                        productName,
                                        priceInput,
                                        affiliateUrl,
                                        productImageUri,
                                        rewardText,
                                        if (isPaidTask) rewardType else null,
                                        advertiserContact,
                                        promoCode
                                    ) { stage, progress ->
                                        uploadStage = stage
                                        uploadProgress = progress
                                    }
                                    isPublishing = false
                                    result.onSuccess {
                                        onPublishedSuccess()
                                    }.onFailure { err ->
                                        errorMessage = err.localizedMessage ?: "Failed to publish guide"
                                    }
                                }
                            }
                        }
                    },
                    enabled = !isPublishing,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("guide_publish_submit_button")
                ) {
                    Text(
                        text = strings.guidePublishButton,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
