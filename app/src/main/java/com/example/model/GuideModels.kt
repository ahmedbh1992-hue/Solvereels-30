package com.example.model

const val LEGAL_CONTACT_EMAIL = "ham.loumani@gmail.com"
const val SOLVEREELS_GUIDES_BASE_URL = "https://solvereels.app/guides/"

enum class MainFeedTab {
    REELS,
    GUIDES
}

enum class LegalSection {
    PRIVACY_POLICY,
    TERMS_OF_SERVICE,
    AFFILIATE_DISCLAIMER
}

data class GuideArticle(
    val id: String,
    val creatorUid: String = "",
    val creatorHandle: String,
    val creatorDisplayName: String = "",
    val creatorAvatarInitials: String,
    val creatorAvatarUrl: String = "",
    val isCreatorVerified: Boolean = false,
    val title: String,
    val coverImageUrl: String,
    val content: String,
    val seoSlug: String,
    val seoMetaDescription: String,
    val targetCountry: TargetCountry = TargetCountry.ALL,
    val affiliateBanner: AffiliateBanner? = null,
    val sharesCount: Int = 0,
    val views: Int = 0,
    val isPinned: Boolean = false,
    val isUnderReview: Boolean = false,
    val createdAtMillis: Long = 0L
)

fun generateSeoSlug(title: String, fallbackId: String = "guide"): String {
    val normalized = title.trim()
        .lowercase()
        .replace(Regex("[^\\p{L}\\p{N}\\s-]"), "")
        .replace(Regex("[\\s_-]+"), "-")
        .trim('-')
        .take(80)
        .trim('-')
    return if (normalized.length >= 2) {
        normalized
    } else {
        fallbackId.trim().lowercase().replace(Regex("[^a-z0-9-]"), "-").trim('-').ifBlank { "guide" }
            .take(80)
    }
}

fun generateSeoMetaDescription(content: String, maxLen: Int = 155): String {
    val singleLine = content
        .replace(Regex("\\s+"), " ")
        .trim()
    if (singleLine.length <= maxLen) return singleLine
    val truncated = singleLine.take(maxLen - 1)
    val lastSpace = truncated.lastIndexOf(' ')
    val cleanCut = if (lastSpace > maxLen / 2) truncated.take(lastSpace) else truncated
    return "${cleanCut.trimEnd(' ', ',', '.', '،', ';', ':')}…"
}

fun buildGuideCanonicalUrl(slug: String): String {
    val clean = slug.trim().trim('/')
    return "$SOLVEREELS_GUIDES_BASE_URL${clean.ifBlank { "guide" }}"
}

fun splitGuideParagraphs(content: String): List<String> {
    return content
        .split(Regex("\\n{2,}"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .ifEmpty {
            content.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        }
}

fun isGuideBannerAvailableToViewers(
    guide: GuideArticle,
    creatorAccount: CreatorAccount?
): Boolean {
    val banner = guide.affiliateBanner ?: return false
    if (!banner.isEnabledByAdmin) return false
    if (banner.realClicks < banner.freeClicksLimit) return true
    if (creatorAccount?.isVip == true) return true
    return (creatorAccount?.paidClicksBalance ?: 0) > 0
}

fun GuideArticle.toBannerPreviewReelVideo(): ReelVideo {
    return ReelVideo(
        id = id,
        creatorUid = creatorUid,
        creatorHandle = creatorHandle,
        creatorDisplayName = creatorDisplayName,
        creatorAvatarInitials = creatorAvatarInitials,
        creatorAvatarUrl = creatorAvatarUrl,
        isCreatorVerified = isCreatorVerified,
        titleAr = title,
        titleEn = title,
        problemTagAr = "شرح تفصيلي",
        problemTagEn = "Guide",
        category = ReelCategory.HACKS,
        durationSeconds = 15,
        targetCountry = targetCountry,
        likesCount = 0,
        sharesCount = sharesCount,
        commentsCount = 0,
        viewsCount = views,
        accentHex = 0xFF00D1B2L,
        visualRes = null,
        localVideoUri = coverImageUrl,
        affiliateBanner = affiliateBanner,
        comments = emptyList(),
        isPinned = isPinned,
        isUnderReview = isUnderReview,
        reportCount = 0,
        createdAtMillis = createdAtMillis
    )
}

fun formatGuideShortDate(createdAtMillis: Long, language: AppLanguage): String {
    if (createdAtMillis <= 0L) return ""
    val now = System.currentTimeMillis()
    val diffMs = (now - createdAtMillis).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 2L -> if (language == AppLanguage.AR) "الآن" else "Just now"
        minutes < 60L -> if (language == AppLanguage.AR) "منذ $minutes د" else "${minutes}m ago"
        hours < 24L -> if (language == AppLanguage.AR) "منذ $hours س" else "${hours}h ago"
        days < 7L -> if (language == AppLanguage.AR) "منذ $days ي" else "${days}d ago"
        else -> {
            val locale = if (language == AppLanguage.AR) java.util.Locale("ar") else java.util.Locale.US
            java.text.SimpleDateFormat("dd MMM yyyy", locale).format(java.util.Date(createdAtMillis))
        }
    }
}
