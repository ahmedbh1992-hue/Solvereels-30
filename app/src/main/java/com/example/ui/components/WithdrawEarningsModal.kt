package com.example.ui.components

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyBitcoin
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.MIN_WITHDRAWAL_USD
import com.example.model.WithdrawalMethod
import com.example.model.formatUsdEarnings
import com.example.model.roundUsdEarnings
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawEarningsModal(
    availableBalanceUsd: Double,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onUploadAttachmentImageSuspend: suspend (
        context: Context,
        uriString: String,
        onProgress: (Float) -> Unit
    ) -> Result<String>,
    onSubmitWithdrawSuspend: suspend (
        amountUsd: Double,
        paymentMethod: WithdrawalMethod,
        fullName: String,
        accountOrWallet: String,
        attachmentImageUrl: String
    ) -> Result<String>,
    onWithdrawSuccess: (String) -> Unit,
    unreadAdminChatCount: Int = 0,
    onOpenAdminChat: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var amountInput by remember(availableBalanceUsd) {
        mutableStateOf(
            if (availableBalanceUsd >= MIN_WITHDRAWAL_USD) {
                String.format(Locale.US, "%.3f", roundUsdEarnings(availableBalanceUsd))
            } else {
                ""
            }
        )
    }
    var selectedMethod by remember { mutableStateOf(WithdrawalMethod.MOROCCO_CIH_CASHPLUS) }
    var fullNameInput by remember { mutableStateOf("") }
    var accountOrWalletInput by remember { mutableStateOf("") }
    var uploadedAttachmentUrl by remember { mutableStateOf<String?>(null) }
    var isUploadingImage by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isUploadingImage = true
            uploadProgress = 0.05f
            errorMessage = null
            scope.launch {
                val res = onUploadAttachmentImageSuspend(context, uri.toString()) { p ->
                    uploadProgress = p
                }
                isUploadingImage = false
                res.onSuccess { url ->
                    uploadedAttachmentUrl = url
                }.onFailure { err ->
                    errorMessage = String.format(
                        Locale.US,
                        strings.cloudinaryUploadFailedFormat,
                        err.localizedMessage ?: "Error"
                    )
                }
            }
        }
    }

    BackHandler(enabled = !isSubmitting && !isUploadingImage, onBack = onDismiss)

    ModalBottomSheet(
        onDismissRequest = {
            if (!isSubmitting && !isUploadingImage) onDismiss()
        },
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("withdraw_earnings_modal"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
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
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = AmberHighlight,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = strings.withdrawModalTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting && !isUploadingImage,
                    modifier = Modifier.testTag("withdraw_modal_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = TextSecondary
                    )
                }
            }

            // Available Balance Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AmberHighlight.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = String.format(
                        Locale.US,
                        strings.withdrawAvailableLabelFormat,
                        formatUsdEarnings(availableBalanceUsd)
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberHighlight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            // Amount Input
            OutlinedTextField(
                value = amountInput,
                onValueChange = { raw ->
                    amountInput = raw.filter { it.isDigit() || it == '.' || it == ',' }.take(10)
                    errorMessage = null
                },
                label = { Text(strings.withdrawAmountLabel, color = TextSecondary) },
                placeholder = { Text(strings.withdrawAmountHint, color = TextSecondary) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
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
                    .testTag("withdraw_amount_input")
            )

            // Payment Method Selection
            Text(
                text = strings.withdrawMethodTitle,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            WithdrawalMethodCard(
                title = WithdrawalMethod.MOROCCO_CIH_CASHPLUS.localizedLabel(language),
                icon = Icons.Rounded.AccountBalance,
                selected = selectedMethod == WithdrawalMethod.MOROCCO_CIH_CASHPLUS,
                accentColor = MintAccent,
                testTag = "withdraw_method_morocco",
                onClick = {
                    selectedMethod = WithdrawalMethod.MOROCCO_CIH_CASHPLUS
                    errorMessage = null
                }
            )

            WithdrawalMethodCard(
                title = WithdrawalMethod.GLOBAL_USDT_BINANCE.localizedLabel(language),
                icon = Icons.Rounded.CurrencyBitcoin,
                selected = selectedMethod == WithdrawalMethod.GLOBAL_USDT_BINANCE,
                accentColor = AmberHighlight,
                testTag = "withdraw_method_global",
                onClick = {
                    selectedMethod = WithdrawalMethod.GLOBAL_USDT_BINANCE
                    errorMessage = null
                }
            )

            // Payout Fields
            if (selectedMethod == WithdrawalMethod.MOROCCO_CIH_CASHPLUS) {
                OutlinedTextField(
                    value = fullNameInput,
                    onValueChange = {
                        fullNameInput = it.take(120)
                        errorMessage = null
                    },
                    label = { Text(strings.withdrawFullNameLabel, color = TextSecondary) },
                    singleLine = true,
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
                        .testTag("withdraw_full_name_input")
                )
            }

            OutlinedTextField(
                value = accountOrWalletInput,
                onValueChange = {
                    accountOrWalletInput = it.take(240)
                    errorMessage = null
                },
                label = {
                    Text(
                        text = if (selectedMethod == WithdrawalMethod.MOROCCO_CIH_CASHPLUS) {
                            strings.withdrawMoroccoAccountLabel
                        } else {
                            strings.withdrawGlobalWalletLabel
                        },
                        color = TextSecondary
                    )
                },
                singleLine = true,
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
                    .testTag("withdraw_account_input")
            )

            // Optional QR / Account Info Image -> Cloudinary Upload
            OutlinedButton(
                onClick = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !isUploadingImage && !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MintAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("withdraw_attach_qr_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.attachAccountQrButton,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isUploadingImage) {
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
                        text = strings.uploadingAttachmentLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MintAccent
                    )
                }
            }

            if (!uploadedAttachmentUrl.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = uploadedAttachmentUrl,
                            contentDescription = strings.adminAccountAttachmentLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black)
                        )
                        Text(
                            text = strings.attachmentReadyBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = VerifiedGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { uploadedAttachmentUrl = null },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = strings.removeAttachmentButton,
                                style = MaterialTheme.typography.labelSmall,
                                color = ErrorRed
                            )
                        }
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

            Button(
                onClick = {
                    val parsed = amountInput.trim().replace(',', '.').toDoubleOrNull()
                        ?.let { roundUsdEarnings(it) }
                    if (parsed == null || parsed < MIN_WITHDRAWAL_USD || parsed > availableBalanceUsd + 0.0001) {
                        errorMessage = strings.withdrawValidationAmountError
                        return@Button
                    }
                    val cleanName = fullNameInput.trim()
                    val cleanAccount = accountOrWalletInput.trim()
                    val hasRequiredFields = if (selectedMethod == WithdrawalMethod.MOROCCO_CIH_CASHPLUS) {
                        cleanName.isNotEmpty() && cleanAccount.isNotEmpty()
                    } else {
                        cleanAccount.isNotEmpty()
                    }
                    if (!hasRequiredFields) {
                        errorMessage = strings.withdrawValidationFieldsError
                        return@Button
                    }
                    val safeAmount = minOf(parsed, roundUsdEarnings(availableBalanceUsd))
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        val res = onSubmitWithdrawSuspend(
                            safeAmount,
                            selectedMethod,
                            if (selectedMethod == WithdrawalMethod.MOROCCO_CIH_CASHPLUS) cleanName else "",
                            cleanAccount,
                            uploadedAttachmentUrl.orEmpty()
                        )
                        isSubmitting = false
                        res.onSuccess {
                            onWithdrawSuccess(strings.withdrawRequestSuccessNotice)
                        }.onFailure { err ->
                            errorMessage = err.localizedMessage ?: "Failed to submit withdrawal"
                        }
                    }
                },
                enabled = !isSubmitting && !isUploadingImage,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_withdraw_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.submittingWithdrawLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = strings.submitWithdrawButton,
                        style = MaterialTheme.typography.labelLarge,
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
                    .testTag("withdraw_chat_with_admin_button")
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
        }
    }
}

@Composable
private fun WithdrawalMethodCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accentColor.copy(alpha = 0.14f) else SurfaceElevated,
        border = BorderStroke(1.5.dp, if (selected) accentColor else BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) TextPrimary else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
