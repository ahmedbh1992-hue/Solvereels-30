package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AdminChatSenderRole {
    USER,
    ADMIN
}

data class AdminChatThread(
    val userId: String,
    val userHandle: String,
    val userDisplayName: String,
    val userAvatarInitials: String,
    val userAvatarUrl: String = "",
    val lastMessageText: String = "",
    val lastMessageHasImage: Boolean = false,
    val lastSenderUid: String = "",
    val lastSenderRole: AdminChatSenderRole = AdminChatSenderRole.USER,
    val lastMessageAtMillis: Long = 0L,
    val unreadByAdmin: Int = 0,
    val unreadByUser: Int = 0
)

data class AdminChatMessage(
    val id: String,
    val chatUserId: String,
    val senderUid: String,
    val senderRole: AdminChatSenderRole,
    val senderHandle: String,
    val text: String = "",
    val imageUrl: String = "",
    val createdAtMillis: Long = 0L
)

fun buildChatPreviewText(text: String, hasImage: Boolean, isArabic: Boolean): String {
    val clean = text.trim()
    if (clean.isNotEmpty()) {
        return clean.take(120)
    }
    if (hasImage) {
        return if (isArabic) "📷 صورة" else "📷 Photo"
    }
    return ""
}

fun formatChatTimestamp(epochMillis: Long): String {
    if (epochMillis <= 0L) return ""
    val now = System.currentTimeMillis()
    val diffHours = (now - epochMillis) / 3_600_000L
    val pattern = if (diffHours in 0..23) "HH:mm" else "dd/MM HH:mm"
    return SimpleDateFormat(pattern, Locale.US).format(Date(epochMillis))
}
