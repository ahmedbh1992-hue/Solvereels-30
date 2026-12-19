package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.CreatorAccount
import com.example.model.CreditPackage
import com.example.model.DEFAULT_CREDIT_PACKAGES
import com.example.model.OFFICIAL_SUPPORT_EMAIL
import com.example.model.buildGmailPaymentMailtoUri
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackagesModal(
    isLoggedIn: Boolean,
    userHandle: String,
    creatorAccount: CreatorAccount?,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onRequestSignIn: () -> Unit,
    onUploadReceiptSuspend: suspend (
        context: Context,
        uriString: String,
        onProgress: (Float) -> Unit
    ) -> Result<String>,
    onSubmitSupportRequestSuspend: suspend (
        selectedPackage: CreditPackage,
        message: String,
        receiptImageUrl: String
    ) -> Result<String>,
    onRequestSentSuccess: (String) -> Unit,
    onCopiedNotice: (String) -> Unit,
    onEmailFallback: () -> Unit,
    unreadAdminChatCount: Int = 0,
    onOpenAdminChat: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedPackage by remember { mutableStateOf(DEFAULT_CREDIT_PACKAGES[1]) }
    var messageText by remember { mutableStateOf("") }
    var uploadedReceiptUrl by remember { mutableStateOf<String?>(null) }
    var isUploadingReceipt by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var isSubmittingRequest by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val receiptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            errorMessage = null
            isUploadingReceipt = true
            uploadProgress = 0.08f
            scope.launch {
                val uploadResult = onUploadReceiptSuspend(context, uri.toString()) { progress ->
                    uploadProgress = progress.coerceIn(0f, 1f)
                }
                isUploadingReceipt = false
                uploadResult
                    .onSuccess { url ->
                        uploadedReceiptUrl = url
                    }
                    .onFailure { err ->
                        errorMessage = String.format(
                            java.util.Locale.US,
                            strings.cloudinaryUploadFailedFormat,
                            err.localizedMessage ?: "Error"
                        )
                    }
            }
        }
    }

    fun copyEmail() {
        clipboardManager.setText(AnnotatedString(OFFICIAL_SUPPORT_EMAIL))
        onCopiedNotice(String.format(java.util.Locale.US, strings.copiedToastFormat, OFFICIAL_SUPPORT_EMAIL))
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmittingRequest && !isUploadingReceipt) onDismiss() },
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .testTag("packages_modal"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = AmberHighlight,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = strings.packagesModalTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    enabled = !isSubmittingRequest && !isUploadingReceipt,
                    modifier = Modifier.testTag("packages_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = TextSecondary
                    )
                }
            }

            Text(
                text = strings.packagesModalSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            // Current Balance Pill
            val balanceText = if (creatorAccount?.isVip == true) {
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
                Text(
                    text = balanceText,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (creatorAccount?.isVip == true) AmberHighlight else MintAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            // Credit Packages List
            DEFAULT_CREDIT_PACKAGES.forEach { pkg ->
                PackageOptionCard(
                    pkg = pkg,
                    isSelected = selectedPackage.id == pkg.id,
                    language = language,
                    popularBadge = strings.popularPackBadge,
                    onSelect = { selectedPackage = pkg }
                )
            }

            HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 2.dp))

            // In-App Direct Admin Support & Receipt Upload Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = null,
                    tint = MintAccent,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = strings.supportRequestSectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = strings.supportRequestSectionSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            // Selected package & @username pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MintAccent.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${selectedPackage.localizedTitle(language)} • ${selectedPackage.priceMad} MAD / $${selectedPackage.priceUsd}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isLoggedIn && userHandle.isNotBlank()) {
                        Text(
                            text = userHandle,
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberHighlight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Message input for Admin
            OutlinedTextField(
                value = messageText,
                onValueChange = {
                    messageText = it.take(1000)
                    errorMessage = null
                },
                placeholder = {
                    Text(strings.supportRequestMessagePlaceholder, color = TextSecondary)
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintAccent,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_request_message_input")
            )

            // Attach Photo (Payment Receipt) -> Direct Cloudinary Upload
            OutlinedButton(
                onClick = {
                    if (!isLoggedIn) {
                        onRequestSignIn()
                    } else {
                        receiptPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                },
                enabled = !isUploadingReceipt && !isSubmittingRequest,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MintAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("attach_receipt_photo_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.attachReceiptPhotoButton,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isUploadingReceipt) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { uploadProgress },
                        color = MintAccent,
                        trackColor = SurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Text(
                        text = strings.uploadingReceiptProgressLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MintAccent
                    )
                }
            }

            if (!uploadedReceiptUrl.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("uploaded_receipt_preview_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = uploadedReceiptUrl,
                            contentDescription = strings.receiptImagePreviewTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black)
                        )
                        Text(
                            text = strings.receiptAttachedBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = VerifiedGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { uploadedReceiptUrl = null },
                            enabled = !isSubmittingRequest,
                            modifier = Modifier.testTag("remove_receipt_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.removeReceiptButton,
                                tint = ErrorRed
                            )
                        }
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRed
                )
            }

            // Primary In-App Submit Request to Firestore support_requests
            Button(
                onClick = {
                    if (!isLoggedIn) {
                        onRequestSignIn()
                        return@Button
                    }
                    val trimmedMsg = messageText.trim()
                    val receiptUrl = uploadedReceiptUrl.orEmpty().trim()
                    if (trimmedMsg.isEmpty() && receiptUrl.length < 8) {
                        errorMessage = strings.supportRequestValidationError
                        return@Button
                    }
                    errorMessage = null
                    isSubmittingRequest = true
                    scope.launch {
                        val result = onSubmitSupportRequestSuspend(
                            selectedPackage,
                            trimmedMsg,
                            receiptUrl
                        )
                        isSubmittingRequest = false
                        result
                            .onSuccess {
                                messageText = ""
                                uploadedReceiptUrl = null
                                onRequestSentSuccess(strings.supportRequestSentSuccess)
                                onDismiss()
                            }
                            .onFailure { err ->
                                errorMessage = err.localizedMessage ?: "Failed to submit request"
                            }
                    }
                },
                enabled = !isUploadingReceipt && !isSubmittingRequest,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_support_request_button")
            ) {
                if (isSubmittingRequest) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.submittingRequestProgressLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.submitSupportRequestButton,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenAdminChat()
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, AmberHighlight.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = AmberHighlight.copy(alpha = 0.12f),
                    contentColor = AmberHighlight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("packages_chat_with_admin_button")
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
                        color = CoralPrimary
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

            HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 2.dp))

            // Secondary Option: Gmail Contact (ham.loumani@gmail.com)
            Text(
                text = strings.secondaryGmailOptionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("official_email_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = OFFICIAL_SUPPORT_EMAIL,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { copyEmail() },
                        modifier = Modifier.testTag("copy_official_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "${strings.copyLabel} $OFFICIAL_SUPPORT_EMAIL",
                            tint = MintAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val mailtoUri = buildGmailPaymentMailtoUri(
                        handle = userHandle,
                        pkg = selectedPackage,
                        language = language
                    )
                    val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse(mailtoUri))
                    val launched = runCatching {
                        context.startActivity(emailIntent)
                    }.isSuccess
                    if (!launched) {
                        onEmailFallback()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("gmail_pay_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Email,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.sendReceiptViaGmailButton,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PackageOptionCard(
    pkg: CreditPackage,
    isSelected: Boolean,
    language: AppLanguage,
    popularBadge: String,
    onSelect: () -> Unit
) {
    val accent = if (pkg.grantsVip) AmberHighlight else if (pkg.isPopular) CoralPrimary else MintAccent
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) accent.copy(alpha = 0.14f) else SurfaceElevated,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accent else BorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("package_card_${pkg.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = pkg.localizedTitle(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (pkg.isPopular) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CoralPrimary.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = popularBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = pkg.localizedSubtitle(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "${pkg.priceMad} MAD / $${pkg.priceUsd}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
