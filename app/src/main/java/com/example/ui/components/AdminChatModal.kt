package com.example.ui.components

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.AdminChatMessage
import com.example.model.AdminChatSenderRole
import com.example.model.formatChatTimestamp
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
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AdminDirectChatModal(
    isAdminSender: Boolean,
    peerDisplayName: String,
    peerHandle: String,
    peerAvatarInitials: String,
    peerAvatarUrl: String,
    messages: List<AdminChatMessage>,
    strings: AppStrings,
    onClose: () -> Unit,
    onUploadImageSuspend: suspend (
        context: Context,
        uriString: String,
        onProgress: (Float) -> Unit
    ) -> Result<String>,
    onSendMessageSuspend: suspend (
        text: String,
        imageUrl: String
    ) -> Result<Unit>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var messageText by remember { mutableStateOf("") }
    var uploadedImageUrl by remember { mutableStateOf<String?>(null) }
    var isUploadingImage by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var isSending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            errorMessage = null
            isUploadingImage = true
            uploadProgress = 0.08f
            scope.launch {
                val res = onUploadImageSuspend(context, uri.toString()) { p ->
                    uploadProgress = p.coerceIn(0f, 1f)
                }
                isUploadingImage = false
                res.onSuccess { url ->
                    uploadedImageUrl = url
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

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    BackHandler(enabled = !isSending && !isUploadingImage, onBack = onClose)

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_direct_chat_screen"),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Chat Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("admin_chat_close_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeLabel,
                        tint = TextPrimary
                    )
                }

                // Peer Avatar
                if (isAdminSender && peerAvatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = peerAvatarUrl,
                        contentDescription = peerHandle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isAdminSender) MintAccent.copy(alpha = 0.2f)
                                else AmberHighlight.copy(alpha = 0.2f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAdminSender) {
                            Text(
                                text = peerAvatarInitials.ifBlank { "SR" },
                                style = MaterialTheme.typography.titleSmall,
                                color = MintAccent,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = null,
                                tint = AmberHighlight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAdminSender) {
                            peerDisplayName.ifBlank { peerHandle.ifBlank { strings.adminChatReplyHeaderTitle } }
                        } else {
                            strings.adminChatHeaderTitle
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isAdminSender) {
                            peerHandle.ifBlank { strings.adminChatReplyHeaderTitle }
                        } else {
                            strings.adminChatHeaderSubtitle
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAdminSender) MintAccent else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isAdminSender) AmberHighlight.copy(alpha = 0.16f) else VerifiedGreen.copy(alpha = 0.16f),
                    border = BorderStroke(
                        1.dp,
                        if (isAdminSender) AmberHighlight.copy(alpha = 0.45f) else VerifiedGreen.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (isAdminSender) AmberHighlight else VerifiedGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isAdminSender) strings.adminChatRoleBadgeAdmin else strings.adminChatRoleBadgeAdmin,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isAdminSender) AmberHighlight else VerifiedGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Messages List
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(SurfaceDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = null,
                                tint = AmberHighlight,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        if (!isAdminSender) {
                            Text(
                                text = strings.adminChatEmptyUserTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = if (isAdminSender) strings.adminChatEmptyAdminBody else strings.adminChatEmptyUserBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("admin_chat_messages_list"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = messages, key = { it.id }) { msg ->
                        val isMine = if (isAdminSender) {
                            msg.senderRole == AdminChatSenderRole.ADMIN
                        } else {
                            msg.senderRole == AdminChatSenderRole.USER
                        }
                        ChatMessageBubble(
                            message = msg,
                            isMine = isMine,
                            strings = strings,
                            onImageClick = { url -> previewImageUrl = url }
                        )
                    }
                }
            }

            // Upload progress / Error / Pending attachment preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(visible = isUploadingImage) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.adminChatUploadingImageLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MintAccent
                        )
                        LinearProgressIndicator(
                            progress = { uploadProgress },
                            color = MintAccent,
                            trackColor = SurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed,
                        modifier = Modifier.testTag("admin_chat_error_text")
                    )
                }

                val attachedUrl = uploadedImageUrl
                if (!attachedUrl.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.55f)),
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
                                model = attachedUrl,
                                contentDescription = strings.adminChatImageAttachedLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { previewImageUrl = attachedUrl }
                            )
                            Text(
                                text = strings.adminChatImageAttachedLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = VerifiedGreen,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { uploadedImageUrl = null },
                                modifier = Modifier.testTag("admin_chat_remove_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.closeLabel,
                                    tint = ErrorRed
                                )
                            }
                        }
                    }
                }

                // Composer Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            if (!isUploadingImage && !isSending) {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        },
                        shape = CircleShape,
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("admin_chat_attach_photo_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isUploadingImage) {
                                CircularProgressIndicator(
                                    color = MintAccent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = strings.adminChatAttachPhotoButton,
                                    tint = MintAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = {
                            messageText = it.take(1500)
                            if (errorMessage != null) errorMessage = null
                        },
                        placeholder = {
                            Text(
                                text = strings.adminChatInputPlaceholder,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isAdminSender) AmberHighlight else CoralPrimary,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceElevated,
                            unfocusedContainerColor = SurfaceElevated
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_chat_message_input")
                    )

                    Surface(
                        onClick = {
                            if (isSending || isUploadingImage) return@Surface
                            val cleanText = messageText.trim()
                            val cleanImage = uploadedImageUrl.orEmpty()
                            if (cleanText.isEmpty() && cleanImage.isEmpty()) {
                                errorMessage = strings.adminChatMessageRequiredError
                                return@Surface
                            }
                            isSending = true
                            errorMessage = null
                            scope.launch {
                                val res = onSendMessageSuspend(cleanText, cleanImage)
                                isSending = false
                                res.onSuccess {
                                    messageText = ""
                                    uploadedImageUrl = null
                                }.onFailure { err ->
                                    errorMessage = err.localizedMessage ?: strings.adminChatSendFailedError
                                }
                            }
                        },
                        shape = CircleShape,
                        color = if (isAdminSender) AmberHighlight else CoralPrimary,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("admin_chat_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isSending) {
                                CircularProgressIndicator(
                                    color = if (isAdminSender) Color.Black else Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = strings.adminChatSendButton,
                                    tint = if (isAdminSender) Color.Black else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val zoomUrl = previewImageUrl
    if (!zoomUrl.isNullOrBlank()) {
        Dialog(
            onDismissRequest = { previewImageUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE000000))
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = zoomUrl,
                    contentDescription = strings.adminChatPhotoOnlyPreview,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
                IconButton(
                    onClick = { previewImageUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .testTag("admin_chat_image_zoom_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: AdminChatMessage,
    isMine: Boolean,
    strings: AppStrings,
    onImageClick: (String) -> Unit
) {
    val isFromAdmin = message.senderRole == AdminChatSenderRole.ADMIN
    val bubbleBg = when {
        isMine && isFromAdmin -> AmberHighlight.copy(alpha = 0.22f)
        isMine -> CoralPrimary.copy(alpha = 0.24f)
        isFromAdmin -> VerifiedGreen.copy(alpha = 0.14f)
        else -> SurfaceElevated
    }
    val bubbleBorder = when {
        isMine && isFromAdmin -> AmberHighlight.copy(alpha = 0.55f)
        isMine -> CoralPrimary.copy(alpha = 0.55f)
        isFromAdmin -> VerifiedGreen.copy(alpha = 0.45f)
        else -> BorderSubtle
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            color = bubbleBg,
            border = BorderStroke(1.dp, bubbleBorder),
            modifier = Modifier
                .widthIn(max = 300.dp)
                .testTag("admin_chat_bubble_${message.id}")
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Sender tag
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isFromAdmin) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (isMine) AmberHighlight else VerifiedGreen,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = when {
                            isMine -> strings.adminChatRoleBadgeYou
                            isFromAdmin -> strings.adminChatRoleBadgeAdmin
                            else -> message.senderHandle.ifBlank { "@member" }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isMine && isFromAdmin -> AmberHighlight
                            isMine -> CoralPrimary
                            isFromAdmin -> VerifiedGreen
                            else -> MintAccent
                        },
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = formatChatTimestamp(message.createdAtMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                // Image attachment (clickable to zoom)
                if (message.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = message.imageUrl,
                        contentDescription = strings.adminChatPhotoOnlyPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onImageClick(message.imageUrl) }
                            .testTag("admin_chat_image_${message.id}")
                    )
                }

                if (message.text.isNotBlank()) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
