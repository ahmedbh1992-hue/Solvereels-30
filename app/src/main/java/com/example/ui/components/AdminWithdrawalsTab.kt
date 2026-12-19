package com.example.ui.components

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.WithdrawalRequest
import com.example.model.WithdrawalStatus
import com.example.model.formatUsdEarnings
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

@Composable
fun AdminWithdrawalsTabContent(
    withdrawalRequests: List<WithdrawalRequest>,
    ratePer1000ViewsUsd: Double,
    searchQuery: String,
    language: AppLanguage,
    strings: AppStrings,
    onSaveViewsRate: (Double) -> Unit,
    onUploadTransferProofSuspend: suspend (Context, String, (Float) -> Unit) -> Result<String>,
    onConfirmWithdrawalPayoutSuspend: suspend (
        requestId: String,
        creatorUid: String,
        creatorHandle: String,
        amountUsd: Double,
        paymentProofImageUrl: String
    ) -> Result<Unit>,
    onPreviewImage: (String) -> Unit,
    onPayoutConfirmedNotice: () -> Unit,
    onRateInvalidError: (String) -> Unit,
    onCopiedNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val normalizedQuery = searchQuery.trim().lowercase()
    val filteredRequests = remember(withdrawalRequests, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            withdrawalRequests
        } else {
            withdrawalRequests.filter { req ->
                req.creatorHandle.lowercase().contains(normalizedQuery) ||
                    req.fullName.lowercase().contains(normalizedQuery) ||
                    req.accountOrWallet.lowercase().contains(normalizedQuery)
            }
        }
    }

    var rateInput by remember(ratePer1000ViewsUsd) {
        mutableStateOf(String.format(Locale.US, "%.2f", ratePer1000ViewsUsd))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_withdrawals_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // RPM Rate Setting Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceDark,
                border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_views_rate_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = AmberHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.adminViewsRateTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = rateInput,
                            onValueChange = { raw ->
                                rateInput = raw.filter { it.isDigit() || it == '.' || it == ',' }.take(8)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                                .weight(1f)
                                .testTag("admin_rpm_rate_input")
                        )

                        Button(
                            onClick = {
                                val parsed = rateInput.trim().replace(',', '.').toDoubleOrNull()
                                if (parsed == null || parsed < 0.0 || parsed > 100.0) {
                                    onRateInvalidError(strings.adminViewsRateInvalidError)
                                } else {
                                    onSaveViewsRate(parsed)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberHighlight,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_save_rpm_button")
                        ) {
                            Text(
                                text = strings.adminViewsRateSaveButton,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (filteredRequests.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.adminNoWithdrawalsMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = VerifiedGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            items(
                items = filteredRequests,
                key = { it.id }
            ) { request ->
                WithdrawalRequestAdminCard(
                    request = request,
                    language = language,
                    strings = strings,
                    onPreviewImage = onPreviewImage,
                    onUploadTransferProofSuspend = onUploadTransferProofSuspend,
                    onConfirmPayoutSuspend = onConfirmWithdrawalPayoutSuspend,
                    onPayoutConfirmedNotice = onPayoutConfirmedNotice,
                    onCopiedNotice = onCopiedNotice
                )
            }
        }
    }
}

@Composable
private fun WithdrawalRequestAdminCard(
    request: WithdrawalRequest,
    language: AppLanguage,
    strings: AppStrings,
    onPreviewImage: (String) -> Unit,
    onUploadTransferProofSuspend: suspend (Context, String, (Float) -> Unit) -> Result<String>,
    onConfirmPayoutSuspend: suspend (
        requestId: String,
        creatorUid: String,
        creatorHandle: String,
        amountUsd: Double,
        paymentProofImageUrl: String
    ) -> Result<Unit>,
    onPayoutConfirmedNotice: () -> Unit,
    onCopiedNotice: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var proofImageUrl by remember(request.id) { mutableStateOf("") }
    var isUploadingProof by remember(request.id) { mutableStateOf(false) }
    var uploadProgress by remember(request.id) { mutableFloatStateOf(0f) }
    var isConfirming by remember(request.id) { mutableStateOf(false) }
    var actionError by remember(request.id) { mutableStateOf<String?>(null) }

    val proofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isUploadingProof = true
            uploadProgress = 0.05f
            actionError = null
            scope.launch {
                val res = onUploadTransferProofSuspend(context, uri.toString()) { p ->
                    uploadProgress = p
                }
                isUploadingProof = false
                res.onSuccess { url ->
                    proofImageUrl = url
                }.onFailure { err ->
                    actionError = err.localizedMessage ?: "Upload failed"
                }
            }
        }
    }

    val isPending = request.status == WithdrawalStatus.PENDING
    val statusColor = if (isPending) AmberHighlight else VerifiedGreen
    val statusLabel = if (isPending) strings.withdrawalStatusPending else strings.withdrawalStatusPaid

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark,
        border = BorderStroke(
            1.dp,
            if (isPending) AmberHighlight.copy(alpha = 0.6f) else BorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_withdrawal_card_${request.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Creator Handle + Timestamp + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = request.creatorHandle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = request.localizedTimestamp(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Amount + Method Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AmberHighlight.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = AmberHighlight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = formatUsdEarnings(request.amountUsd),
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberHighlight,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CoralPrimary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = request.paymentMethod.localizedLabel(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            // Account / Wallet Details Card + Copy Button
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (request.fullName.isNotBlank()) {
                            Text(
                                text = request.fullName,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = request.accountOrWallet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MintAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(
                        onClick = {
                            val copyPayload = buildString {
                                if (request.fullName.isNotBlank()) {
                                    append(request.fullName)
                                    append(" - ")
                                }
                                append(request.accountOrWallet)
                            }
                            clipboard.setText(AnnotatedString(copyPayload))
                            onCopiedNotice(
                                String.format(Locale.US, strings.copiedToastFormat, request.accountOrWallet)
                            )
                        },
                        modifier = Modifier.testTag("admin_copy_withdraw_details_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = strings.adminCopyDetailsButton,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Creator Attached Account / QR Image
            if (request.attachmentImageUrl.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPreviewImage(request.attachmentImageUrl) }
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = request.attachmentImageUrl,
                            contentDescription = strings.adminAccountAttachmentLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.adminAccountAttachmentLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MintAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (isPending) {
                // Admin Optional Transfer Receipt Upload
                OutlinedButton(
                    onClick = {
                        proofPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isUploadingProof && !isConfirming,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MintAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_attach_proof_${request.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.adminAttachTransferProofButton,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isUploadingProof) {
                    LinearProgressIndicator(
                        progress = { uploadProgress },
                        color = MintAccent,
                        trackColor = SurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                if (proofImageUrl.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsyncImage(
                            model = proofImageUrl,
                            contentDescription = strings.adminTransferProofLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onPreviewImage(proofImageUrl) }
                        )
                        Text(
                            text = strings.attachmentReadyBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!actionError.isNullOrBlank()) {
                    Text(
                        text = actionError.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed
                    )
                }

                Button(
                    onClick = {
                        isConfirming = true
                        actionError = null
                        scope.launch {
                            val res = onConfirmPayoutSuspend(
                                request.id,
                                request.creatorUid,
                                request.creatorHandle,
                                request.amountUsd,
                                proofImageUrl
                            )
                            isConfirming = false
                            res.onSuccess {
                                onPayoutConfirmedNotice()
                            }.onFailure { err ->
                                actionError = err.localizedMessage ?: "Failed to confirm payout"
                            }
                        }
                    },
                    enabled = !isConfirming && !isUploadingProof,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerifiedGreen,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_confirm_payout_${request.id}")
                ) {
                    if (isConfirming) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.adminConfirmPayoutButton,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else if (request.paymentProofImageUrl.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VerifiedGreen.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPreviewImage(request.paymentProofImageUrl) }
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = request.paymentProofImageUrl,
                            contentDescription = strings.adminTransferProofLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Text(
                            text = strings.adminTransferProofLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = VerifiedGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
