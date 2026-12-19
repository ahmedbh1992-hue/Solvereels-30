package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.AdminChatSenderRole
import com.example.model.AdminChatThread
import com.example.model.AppLanguage
import com.example.model.CreatorAccount
import com.example.model.ManagedUserAccount
import com.example.model.buildChatPreviewText
import com.example.model.formatChatTimestamp
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class StartableMemberEntry(
    val uid: String,
    val handle: String,
    val displayName: String,
    val avatarInitials: String,
    val avatarUrl: String
)

@Composable
fun AdminChatsInboxTabContent(
    chatThreads: List<AdminChatThread>,
    creatorAccountsByUid: Map<String, CreatorAccount>,
    managedUsers: List<ManagedUserAccount>,
    searchQuery: String,
    language: AppLanguage,
    strings: AppStrings,
    onOpenChat: (targetUserId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = language == AppLanguage.AR
    val normalizedQuery = searchQuery.trim().lowercase().removePrefix("@")

    val sortedThreads = remember(chatThreads) {
        chatThreads.sortedByDescending { it.lastMessageAtMillis }
    }

    val filteredThreads = remember(sortedThreads, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            sortedThreads
        } else {
            sortedThreads.filter { thread ->
                thread.userHandle.lowercase().removePrefix("@").contains(normalizedQuery) ||
                    thread.userDisplayName.lowercase().contains(normalizedQuery) ||
                    thread.lastMessageText.lowercase().contains(normalizedQuery)
            }
        }
    }

    val existingThreadUids = remember(chatThreads) {
        chatThreads.map { it.userId }.toSet()
    }

    val startableMembers = remember(creatorAccountsByUid, managedUsers, existingThreadUids, normalizedQuery) {
        val byUid = linkedMapOf<String, StartableMemberEntry>()
        creatorAccountsByUid.values.forEach { creator ->
            if (creator.uid.isNotBlank() && creator.uid !in existingThreadUids) {
                byUid[creator.uid] = StartableMemberEntry(
                    uid = creator.uid,
                    handle = creator.handle,
                    displayName = creator.displayName.ifBlank { creator.handle },
                    avatarInitials = creator.avatarInitials.ifBlank { "SR" },
                    avatarUrl = creator.avatarUrl
                )
            }
        }
        managedUsers.forEach { user ->
            if (user.uid.isNotBlank() && user.uid !in existingThreadUids && user.uid !in byUid) {
                val label = user.handle.ifBlank { user.email }
                byUid[user.uid] = StartableMemberEntry(
                    uid = user.uid,
                    handle = user.handle.ifBlank { "@member" },
                    displayName = user.displayName.ifBlank { label },
                    avatarInitials = label.removePrefix("@").take(2).uppercase().ifBlank { "SR" },
                    avatarUrl = user.avatarUrl
                )
            }
        }
        val list = byUid.values.toList()
        if (normalizedQuery.isEmpty()) {
            list.take(15)
        } else {
            list.filter { entry ->
                entry.handle.lowercase().removePrefix("@").contains(normalizedQuery) ||
                    entry.displayName.lowercase().contains(normalizedQuery)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_chats_inbox_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = strings.adminChatsActiveSection,
                style = MaterialTheme.typography.titleSmall,
                color = AmberHighlight,
                fontWeight = FontWeight.Bold
            )
        }

        if (filteredThreads.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = strings.adminChatsEmptyInbox,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(items = filteredThreads, key = { it.userId }) { thread ->
                val creatorFallback = creatorAccountsByUid[thread.userId]
                val preview = buildChatPreviewText(
                    text = thread.lastMessageText,
                    hasImage = thread.lastMessageHasImage,
                    isArabic = isArabic
                ).ifBlank { if (thread.lastMessageHasImage) strings.adminChatPhotoOnlyPreview else "" }

                Surface(
                    onClick = { onOpenChat(thread.userId) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (thread.unreadByAdmin > 0) SurfaceElevated else SurfaceDark,
                    border = BorderStroke(
                        width = if (thread.unreadByAdmin > 0) 1.5.dp else 1.dp,
                        color = if (thread.unreadByAdmin > 0) CoralPrimary.copy(alpha = 0.7f) else BorderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_chat_thread_card_${thread.userId}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val avatarUrl = thread.userAvatarUrl.ifBlank { creatorFallback?.avatarUrl.orEmpty() }
                        if (avatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = thread.userHandle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MintAccent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = thread.userAvatarInitials.ifBlank { "SR" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MintAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = thread.userHandle.ifBlank { thread.userDisplayName },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatChatTimestamp(thread.lastMessageAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (thread.lastMessageHasImage) {
                                    Icon(
                                        imageVector = Icons.Rounded.Image,
                                        contentDescription = null,
                                        tint = MintAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                val prefix = if (thread.lastSenderRole == AdminChatSenderRole.ADMIN) {
                                    "${strings.adminChatRoleBadgeYou}: "
                                } else ""
                                Text(
                                    text = "$prefix$preview",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (thread.unreadByAdmin > 0) TextPrimary else TextSecondary,
                                    fontWeight = if (thread.unreadByAdmin > 0) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (thread.unreadByAdmin > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = CoralPrimary,
                                        modifier = Modifier.testTag("admin_chat_unread_badge_${thread.userId}")
                                    ) {
                                        Text(
                                            text = thread.unreadByAdmin.toString(),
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
            }
        }

        if (startableMembers.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.adminChatsStartNewSection,
                    style = MaterialTheme.typography.titleSmall,
                    color = MintAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            items(items = startableMembers, key = { "member_${it.uid}" }) { member ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_chat_start_member_${member.uid}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (member.avatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = member.avatarUrl,
                                contentDescription = member.handle,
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
                                    .background(SurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = member.avatarInitials,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MintAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.handle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (member.displayName.isNotBlank() && member.displayName != member.handle) {
                                Text(
                                    text = member.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Button(
                            onClick = { onOpenChat(member.uid) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MintAccent,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_chat_message_member_button_${member.uid}")
                        ) {
                            Text(
                                text = strings.adminChatsStartButton,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
