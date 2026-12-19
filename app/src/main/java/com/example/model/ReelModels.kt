package com.example.model

import androidx.annotation.DrawableRes

enum class AppLanguage(val code: String) {
    AR("AR"),
    EN("EN")
}

enum class TargetCountry(
    val code: String,
    val flag: String,
    val nameAr: String,
    val nameEn: String,
    val currencyCode: String,
    val usdRate: Double,
    val decimalPlaces: Int,
    val amazonDomain: String?
) {
    ALL("ALL", "🌍", "عالمي", "Global", "USD", 1.0, 2, null),
    MA("MA", "🇲🇦", "المغرب", "Morocco", "MAD", 10.0, 0, null),
    SA("SA", "🇸🇦", "السعودية", "Saudi Arabia", "SAR", 3.75, 0, "amazon.sa"),
    AE("AE", "🇦🇪", "الإمارات", "UAE", "AED", 3.67, 0, "amazon.ae"),
    EG("EG", "🇪🇬", "مصر", "Egypt", "EGP", 49.5, 0, "amazon.eg"),
    QA("QA", "🇶🇦", "قطر", "Qatar", "QAR", 3.64, 0, null),
    KW("KW", "🇰🇼", "الكويت", "Kuwait", "KWD", 0.31, 2, null),
    BH("BH", "🇧🇭", "البحرين", "Bahrain", "BHD", 0.38, 2, null),
    OM("OM", "🇴🇲", "سلطنة عمان", "Oman", "OMR", 0.38, 2, null),
    JO("JO", "🇯🇴", "الأردن", "Jordan", "JOD", 0.71, 2, null),
    IQ("IQ", "🇮🇶", "العراق", "Iraq", "IQD", 1310.0, 0, null),
    DZ("DZ", "🇩🇿", "الجزائر", "Algeria", "DZD", 134.0, 0, null),
    TN("TN", "🇹🇳", "تونس", "Tunisia", "TND", 3.12, 2, null),
    US("US", "🇺🇸", "أمريكا", "USA", "USD", 1.0, 2, "amazon.com"),
    CA("CA", "🇨🇦", "كندا", "Canada", "CAD", 1.39, 2, "amazon.ca"),
    GB("GB", "🇬🇧", "بريطانيا", "UK", "GBP", 0.79, 2, "amazon.co.uk"),
    FR("FR", "🇫🇷", "فرنسا", "France", "EUR", 0.92, 2, "amazon.fr"),
    DE("DE", "🇩🇪", "ألمانيا", "Germany", "EUR", 0.92, 2, "amazon.de"),
    ES("ES", "🇪🇸", "إسبانيا", "Spain", "EUR", 0.92, 2, "amazon.es"),
    IT("IT", "🇮🇹", "إيطاليا", "Italy", "EUR", 0.92, 2, "amazon.it"),
    TR("TR", "🇹🇷", "تركيا", "Turkey", "TRY", 34.5, 0, "amazon.com.tr"),
    AU("AU", "🇦🇺", "أستراليا", "Australia", "AUD", 1.54, 2, "amazon.com.au"),
    NL("NL", "🇳🇱", "هولندا", "Netherlands", "EUR", 0.92, 2, "amazon.nl"),
    CH("CH", "🇨🇭", "سويسرا", "Switzerland", "CHF", 0.88, 2, null),
    SE("SE", "🇸🇪", "السويد", "Sweden", "SEK", 10.7, 2, "amazon.se");

    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.AR) nameAr else nameEn
}

enum class ActionType(val emoji: String) {
    BUY("🛒"),
    REGISTER("📝"),
    DOWNLOAD("📥"),
    PAID_TASK("💰")
}

enum class RewardType(
    val labelAr: String,
    val labelEn: String
) {
    MOBILE_TOPUP(
        labelAr = "📱 تعبئة رصيد/إنترنت",
        labelEn = "📱 Mobile / Internet Top-up"
    ),
    GAME_RECHARGE(
        labelAr = "🎮 شحن ألعاب Free Fire/PUBG",
        labelEn = "🎮 Game Top-up (Free Fire/PUBG)"
    ),
    BANK_TRANSFER(
        labelAr = "🏦 تحويل بنكي/CIH",
        labelEn = "🏦 Bank Transfer / CIH"
    ),
    DIGITAL_PAYMENT(
        labelAr = "🪙 دفع رقمي PayPal/Binance",
        labelEn = "🪙 Digital Payment (PayPal/Binance)"
    );

    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.AR) labelAr else labelEn
}

enum class VerificationStatus {
    VERIFIED_STORE,
    VERIFIED_CPA_OFFER,
    VERIFIED_APP,
    VERIFIED_SITE,
    EXTERNAL_LINK,
    INVALID_PROTOCOL;

    val isVerified: Boolean
        get() = this == VERIFIED_STORE ||
            this == VERIFIED_CPA_OFFER ||
            this == VERIFIED_APP ||
            this == VERIFIED_SITE
}

data class TrustedDomainsConfig(
    val storeDomains: List<String> = emptyList(),
    val cpaOfferDomains: List<String> = emptyList(),
    val officialAppDomains: List<String> = emptyList(),
    val verifiedSiteDomains: List<String> = emptyList()
) {
    val totalCustomCount: Int
        get() = storeDomains.size + cpaOfferDomains.size + officialAppDomains.size + verifiedSiteDomains.size

    fun domainsFor(status: VerificationStatus): List<String> = when (status) {
        VerificationStatus.VERIFIED_STORE -> storeDomains
        VerificationStatus.VERIFIED_CPA_OFFER -> cpaOfferDomains
        VerificationStatus.VERIFIED_APP -> officialAppDomains
        VerificationStatus.VERIFIED_SITE -> verifiedSiteDomains
        VerificationStatus.EXTERNAL_LINK, VerificationStatus.INVALID_PROTOCOL -> emptyList()
    }

    fun withDomainAdded(domain: String, status: VerificationStatus): TrustedDomainsConfig {
        val clean = normalizeTrustedDomainInput(domain)
        if (clean.isEmpty()) return this
        val withoutDuplicate = withDomainRemovedEverywhere(clean)
        return when (status) {
            VerificationStatus.VERIFIED_STORE -> withoutDuplicate.copy(storeDomains = (withoutDuplicate.storeDomains + clean).distinct().take(200))
            VerificationStatus.VERIFIED_CPA_OFFER -> withoutDuplicate.copy(cpaOfferDomains = (withoutDuplicate.cpaOfferDomains + clean).distinct().take(200))
            VerificationStatus.VERIFIED_APP -> withoutDuplicate.copy(officialAppDomains = (withoutDuplicate.officialAppDomains + clean).distinct().take(200))
            VerificationStatus.VERIFIED_SITE -> withoutDuplicate.copy(verifiedSiteDomains = (withoutDuplicate.verifiedSiteDomains + clean).distinct().take(200))
            VerificationStatus.EXTERNAL_LINK, VerificationStatus.INVALID_PROTOCOL -> this
        }
    }

    fun withDomainRemoved(domain: String, status: VerificationStatus): TrustedDomainsConfig {
        val clean = normalizeTrustedDomainInput(domain)
        return when (status) {
            VerificationStatus.VERIFIED_STORE -> copy(storeDomains = storeDomains.filterNot { it == clean })
            VerificationStatus.VERIFIED_CPA_OFFER -> copy(cpaOfferDomains = cpaOfferDomains.filterNot { it == clean })
            VerificationStatus.VERIFIED_APP -> copy(officialAppDomains = officialAppDomains.filterNot { it == clean })
            VerificationStatus.VERIFIED_SITE -> copy(verifiedSiteDomains = verifiedSiteDomains.filterNot { it == clean })
            VerificationStatus.EXTERNAL_LINK, VerificationStatus.INVALID_PROTOCOL -> this
        }
    }

    private fun withDomainRemovedEverywhere(cleanDomain: String): TrustedDomainsConfig = copy(
        storeDomains = storeDomains.filterNot { it == cleanDomain },
        cpaOfferDomains = cpaOfferDomains.filterNot { it == cleanDomain },
        officialAppDomains = officialAppDomains.filterNot { it == cleanDomain },
        verifiedSiteDomains = verifiedSiteDomains.filterNot { it == cleanDomain }
    )
}

data class AffiliateBanner(
    val actionType: ActionType,
    val productNameAr: String,
    val productNameEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val priceUsd: Double,
    val url: String,
    val realClicks: Int,
    @DrawableRes val productImageRes: Int? = null,
    val productImageUri: String? = null,
    val freeClicksLimit: Int = 25,
    val isManuallyVerifiedStore: Boolean = false,
    val isEnabledByAdmin: Boolean = true,
    val rewardText: String = "",
    val rewardType: RewardType? = null,
    val advertiserContact: String = "",
    val promoCode: String = ""
) {
    val isVerifiedCpaOffer: Boolean
        get() = actionType == ActionType.PAID_TASK || isCpaOfferUrl(url)

    val verificationStatus: VerificationStatus
        get() = resolveVerificationStatus()

    fun resolveVerificationStatus(
        customDomains: TrustedDomainsConfig = TrustedDomainsConfig()
    ): VerificationStatus = when {
        isManuallyVerifiedStore -> VerificationStatus.VERIFIED_STORE
        actionType == ActionType.PAID_TASK -> VerificationStatus.VERIFIED_CPA_OFFER
        else -> verifyAffiliateUrl(url, customDomains)
    }

    fun isVerifiedCpaOfferWith(customDomains: TrustedDomainsConfig): Boolean =
        actionType == ActionType.PAID_TASK ||
            verifyAffiliateUrl(url, customDomains) == VerificationStatus.VERIFIED_CPA_OFFER

    fun localizedProductName(language: AppLanguage): String =
        if (language == AppLanguage.AR) productNameAr else productNameEn

    fun localizedDescription(language: AppLanguage): String =
        if (language == AppLanguage.AR) descriptionAr else descriptionEn
}

data class ReelComment(
    val id: String,
    val authorUid: String = "",
    val authorName: String,
    val authorInitials: String,
    val authorAvatarUrl: String = "",
    val textAr: String,
    val textEn: String,
    val timestampAr: String,
    val timestampEn: String,
    val createdAtMillis: Long,
    val likesCount: Int,
    val isLiked: Boolean = false
) {
    fun localizedText(language: AppLanguage): String =
        if (language == AppLanguage.AR) textAr else textEn

    fun localizedTimestamp(language: AppLanguage): String =
        if (language == AppLanguage.AR) timestampAr else timestampEn
}

enum class CommentSort {
    NEWEST,
    TOP
}

sealed class CommentValidationResult {
    data class Valid(val cleanText: String) : CommentValidationResult()
    data object BlockedLink : CommentValidationResult()
    data object BlockedProfanity : CommentValidationResult()
    data object Empty : CommentValidationResult()
}

enum class ReelCategory(
    val labelAr: String,
    val labelEn: String
) {
    ALL("الكل", "All"),
    HOME("🏠 المنزل", "🏠 Home"),
    TECH("📱 تقنية", "📱 Tech"),
    CARS("🚗 سيارات", "🚗 Cars"),
    HACKS("🛠️ حيل ذكية", "🛠️ Hacks");

    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.AR) labelAr else labelEn
}

fun inferCategoryFromTag(rawTag: String): ReelCategory {
    val normalized = rawTag.trim().lowercase()
    return when {
        normalized.contains("منزل") || normalized.contains("بيت") || normalized.contains("مطبخ") ||
            normalized.contains("home") || normalized.contains("kitchen") || normalized.contains("clean") -> ReelCategory.HOME
        normalized.contains("سيار") || normalized.contains("تنقل") || normalized.contains("سفر") ||
            normalized.contains("car") || normalized.contains("auto") || normalized.contains("drive") -> ReelCategory.CARS
        normalized.contains("تقني") || normalized.contains("مكتب") || normalized.contains("تطبيق") ||
            normalized.contains("هاتف") || normalized.contains("tech") || normalized.contains("app") ||
            normalized.contains("desk") || normalized.contains("productivity") -> ReelCategory.TECH
        else -> ReelCategory.HACKS
    }
}

data class ReelVideo(
    val id: String,
    val creatorUid: String = "",
    val creatorHandle: String,
    val creatorDisplayName: String = "",
    val creatorAvatarInitials: String,
    val creatorAvatarUrl: String = "",
    val isCreatorVerified: Boolean,
    val titleAr: String,
    val titleEn: String,
    val onVideoText: String = "",
    val problemTagAr: String,
    val problemTagEn: String,
    val category: ReelCategory = ReelCategory.HACKS,
    val durationSeconds: Int,
    val targetCountry: TargetCountry,
    val likesCount: Int,
    val sharesCount: Int,
    val commentsCount: Int = 0,
    val viewsCount: Int = 0,
    val accentHex: Long,
    @DrawableRes val visualRes: Int? = null,
    val localVideoUri: String? = null,
    val affiliateBanner: AffiliateBanner? = null,
    val comments: List<ReelComment> = emptyList(),
    val isPinned: Boolean = false,
    val isUnderReview: Boolean = false,
    val reportCount: Int = 0,
    val createdAtMillis: Long = 0L
) {
    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.AR) titleAr else titleEn

    fun localizedTag(language: AppLanguage): String =
        if (language == AppLanguage.AR) problemTagAr else problemTagEn
}

data class UserSession(
    val isLoggedIn: Boolean = false,
    val uid: String = "",
    val email: String = "",
    val handle: String = "",
    val displayName: String = "",
    val avatarUrl: String = ""
)

data class ManagedUserAccount(
    val uid: String,
    val email: String,
    val handle: String,
    val displayName: String,
    val avatarUrl: String = "",
    val isAdmin: Boolean = false,
    val isSuperAdmin: Boolean = false
)

data class CreatorAccount(
    val uid: String = "",
    val handle: String,
    val displayName: String = "",
    val avatarInitials: String = "",
    val avatarUrl: String = "",
    val paidClicksBalance: Int = 0,
    val viewsEarnings: Double = 0.0,
    val totalViews: Long = 0L,
    val followersCount: Int = 0,
    val isVip: Boolean = false,
    val isBanned: Boolean = false,
    val isVerified: Boolean = false
)

enum class ReelsFeedTab {
    FOR_YOU,
    FOLLOWING
}

fun rankReelsForFeed(
    videos: List<ReelVideo>,
    feedTab: ReelsFeedTab,
    selectedCountry: TargetCountry,
    selectedCategory: ReelCategory,
    followedCreatorUids: Set<String> = emptySet()
): List<ReelVideo> {
    return videos
        .filter { video ->
            val countryMatch = selectedCountry == TargetCountry.ALL ||
                video.targetCountry == selectedCountry ||
                video.targetCountry == TargetCountry.ALL
            val categoryMatch = selectedCategory == ReelCategory.ALL ||
                video.category == selectedCategory
            val followMatch = feedTab == ReelsFeedTab.FOR_YOU ||
                (video.creatorUid.isNotBlank() && followedCreatorUids.contains(video.creatorUid))
            !video.isUnderReview && countryMatch && categoryMatch && followMatch
        }
        .sortedWith(
            if (feedTab == ReelsFeedTab.FOR_YOU) {
                compareByDescending<ReelVideo> { it.isPinned }
                    .thenByDescending { it.likesCount }
                    .thenByDescending { it.viewsCount }
                    .thenByDescending { it.createdAtMillis }
            } else {
                compareByDescending<ReelVideo> { it.isPinned }
                    .thenByDescending { it.createdAtMillis }
            }
        )
}

fun normalizeCreatorHandle(rawHandle: String, fallback: String = "@creator"): String {
    val cleaned = rawHandle
        .trim()
        .removePrefix("@")
        .replace(Regex("\\s+"), "_")
        .replace("@", "")
        .lowercase(java.util.Locale.US)
        .take(48)
    return if (cleaned.length >= 2) "@$cleaned" else fallback
}

fun deriveAvatarInitials(displayName: String, handle: String): String {
    val fromName = displayName
        .trim()
        .filter { it.isLetterOrDigit() }
        .take(2)
        .uppercase(java.util.Locale.US)
    if (fromName.isNotEmpty()) return fromName
    val fromHandle = handle
        .trim()
        .removePrefix("@")
        .filter { it.isLetterOrDigit() }
        .take(2)
        .uppercase(java.util.Locale.US)
    return fromHandle.ifEmpty { "SR" }
}

data class CreditPackage(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val clicksAdded: Int,
    val grantsVip: Boolean = false,
    val priceMad: Int,
    val priceUsd: Int,
    val isPopular: Boolean = false
) {
    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.AR) titleAr else titleEn

    fun localizedSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.AR) subtitleAr else subtitleEn
}

val DEFAULT_CREDIT_PACKAGES = listOf(
    CreditPackage(
        id = "pack_200",
        titleAr = "باقة 200 نقرة",
        titleEn = "200 Clicks Pack",
        subtitleAr = "مثالية لإطلاق منتجك الأول",
        subtitleEn = "Ideal for launching your first product",
        clicksAdded = 200,
        grantsVip = false,
        priceMad = 20,
        priceUsd = 2
    ),
    CreditPackage(
        id = "pack_1000",
        titleAr = "باقة 1000 نقرة",
        titleEn = "1,000 Clicks Pack",
        subtitleAr = "الأكثر توفيراً للنمو المستمر",
        subtitleEn = "Best value for growing creators",
        clicksAdded = 1000,
        grantsVip = false,
        priceMad = 80,
        priceUsd = 8,
        isPopular = true
    ),
    CreditPackage(
        id = "pack_vip",
        titleAr = "باقة شهر مفتوح VIP",
        titleEn = "VIP Unlimited Month",
        subtitleAr = "نقرات غير محدودة لجميع فيديوهاتك",
        subtitleEn = "Unlimited clicks across all your reels",
        clicksAdded = 0,
        grantsVip = true,
        priceMad = 150,
        priceUsd = 15
    )
)

fun isFreeQuotaExhausted(
    video: ReelVideo,
    creatorAccount: CreatorAccount?
): Boolean {
    val banner = video.affiliateBanner ?: return false
    val hasPaidCoverage = creatorAccount != null && (creatorAccount.isVip || creatorAccount.paidClicksBalance > 0)
    return !hasPaidCoverage && banner.realClicks >= banner.freeClicksLimit
}

fun isBannerAvailableToViewers(
    video: ReelVideo,
    creatorAccount: CreatorAccount?
): Boolean {
    val banner = video.affiliateBanner ?: return false
    if (!banner.isEnabledByAdmin) return false
    return !isFreeQuotaExhausted(video, creatorAccount)
}

const val OFFICIAL_SUPPORT_EMAIL = "ham.loumani@gmail.com"
const val ADMIN_EMAIL = "ham.loumani@gmail.com"
const val SOLVEREELS_MEDIAFIRE_URL = "https://www.mediafire.com/folder/iwh5a978k2trt/SolveReels"

const val CLOUDINARY_CLOUD_NAME = "cp6ha2oq"
const val CLOUDINARY_UPLOAD_PRESET = "solvereels_preset"

fun isSuperAdminEmail(email: String?, isEmailVerified: Boolean): Boolean =
    isEmailVerified && email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true

fun isAdminEmail(email: String?, isEmailVerified: Boolean): Boolean =
    isSuperAdminEmail(email, isEmailVerified)

fun optimizeCloudinaryVideoUrl(url: String): String {
    val trimmed = url.trim()
    if (trimmed.isEmpty()) return trimmed
    if (trimmed.contains("/video/upload/q_auto,f_auto/")) return trimmed
    return if (trimmed.contains("/video/upload/")) {
        trimmed.replaceFirst("/video/upload/", "/video/upload/q_auto,f_auto/")
    } else {
        trimmed
    }
}

data class PaymentTransferMethod(
    val id: String,
    val regionTagAr: String,
    val regionTagEn: String,
    val providerName: String,
    val accountDetails: String
) {
    fun localizedRegionTag(language: AppLanguage): String =
        if (language == AppLanguage.AR) regionTagAr else regionTagEn
}

val DEFAULT_TRANSFER_METHODS = listOf(
    PaymentTransferMethod(
        id = "cih_bank",
        regionTagAr = "🇲🇦 المغرب",
        regionTagEn = "🇲🇦 Morocco",
        providerName = "CIH Bank (RIB)",
        accountDetails = "230 780 4412908211002300 45"
    ),
    PaymentTransferMethod(
        id = "cash_plus",
        regionTagAr = "🇲🇦 المغرب",
        regionTagEn = "🇲🇦 Morocco",
        providerName = "Cash Plus",
        accountDetails = "SolveReels • Ref: SR-MA-8841"
    ),
    PaymentTransferMethod(
        id = "paypal",
        regionTagAr = "🌍 دولي",
        regionTagEn = "🌍 International",
        providerName = "PayPal",
        accountDetails = OFFICIAL_SUPPORT_EMAIL
    ),
    PaymentTransferMethod(
        id = "usdt_trc20",
        regionTagAr = "🌍 دولي",
        regionTagEn = "🌍 International",
        providerName = "USDT (TRC20)",
        accountDetails = "TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE"
    )
)

fun buildGmailPaymentMailtoUri(
    handle: String,
    pkg: CreditPackage,
    language: AppLanguage
): String {
    val safeHandle = handle.ifBlank { "@creator" }
    val subject = if (language == AppLanguage.AR) {
        "طلب تفعيل باقة SolveReels - ${pkg.titleAr} ($safeHandle)"
    } else {
        "SolveReels Package Activation - ${pkg.titleEn} ($safeHandle)"
    }
    val body = if (language == AppLanguage.AR) {
        "مرحباً فريق SolveReels،\n\nأرغب في تفعيل الباقة التالية:\n• اسم الحساب: $safeHandle\n• الباقة المختارة: ${pkg.titleAr} (${pkg.priceMad} MAD / $${pkg.priceUsd})\n\nمرفق وصل التحويل / الدفع للتفعيل.\nشكراً لكم."
    } else {
        "Hello SolveReels Team,\n\nI would like to activate the following package:\n• Creator Handle: $safeHandle\n• Selected Package: ${pkg.titleEn} (${pkg.priceMad} MAD / $${pkg.priceUsd})\n\nPlease find the payment receipt attached.\nThank you."
    }
    val encodedSubject = java.net.URLEncoder.encode(subject, "UTF-8").replace("+", "%20")
    val encodedBody = java.net.URLEncoder.encode(body, "UTF-8").replace("+", "%20")
    return "mailto:$OFFICIAL_SUPPORT_EMAIL?subject=$encodedSubject&body=$encodedBody"
}

data class CreatorNotification(
    val id: String,
    val recipientUid: String = "",
    val recipientHandle: String,
    val messageAr: String,
    val messageEn: String,
    val timestampAr: String,
    val timestampEn: String,
    val isRead: Boolean = false,
    val createdAtMillis: Long = 0L
) {
    fun localizedMessage(language: AppLanguage): String =
        if (language == AppLanguage.AR) messageAr else messageEn

    fun localizedTimestamp(language: AppLanguage): String =
        if (language == AppLanguage.AR) timestampAr else timestampEn
}

fun createCreditActivationNotification(
    handle: String,
    amountAdded: Int,
    isVipActivated: Boolean = false,
    recipientUid: String = "",
    id: String = "notif_${System.currentTimeMillis()}_${handle.hashCode()}"
): CreatorNotification {
    val messageAr = if (isVipActivated) {
        "🎉 تم تفعيل باقتك بنجاح! تمت إضافة VIP (نقرات مفتوحة) إلى رصيدك وعادت روابطك للعمل الآن."
    } else {
        "🎉 تم تفعيل باقتك بنجاح! تمت إضافة $amountAdded نقرة إلى رصيدك وعادت روابطك للعمل الآن."
    }
    val messageEn = if (isVipActivated) {
        "🎉 Package Activated! VIP Unlimited clicks have been added to your balance and your links are live now."
    } else {
        "🎉 Package Activated! $amountAdded clicks have been added to your balance and your links are live now."
    }
    return CreatorNotification(
        id = id,
        recipientUid = recipientUid,
        recipientHandle = handle,
        messageAr = messageAr,
        messageEn = messageEn,
        timestampAr = "الآن",
        timestampEn = "Just now",
        isRead = false
    )
}

fun createAdminReplyNotification(
    handle: String,
    replyText: String,
    recipientUid: String = "",
    id: String = "notif_${System.currentTimeMillis()}_${handle.hashCode()}"
): CreatorNotification {
    val cleanReply = replyText.trim().take(900)
    return CreatorNotification(
        id = id,
        recipientUid = recipientUid,
        recipientHandle = handle,
        messageAr = "📩 رد الإدارة: $cleanReply",
        messageEn = "📩 Admin Reply: $cleanReply",
        timestampAr = "الآن",
        timestampEn = "Just now",
        isRead = false
    )
}

enum class SupportRequestStatus {
    PENDING,
    REPLIED,
    FULFILLED
}

data class SupportRequest(
    val id: String,
    val creatorUid: String,
    val creatorHandle: String,
    val packageId: String,
    val packageTitleAr: String,
    val packageTitleEn: String,
    val packagePriceLabel: String,
    val message: String,
    val receiptImageUrl: String = "",
    val status: SupportRequestStatus = SupportRequestStatus.PENDING,
    val adminReply: String = "",
    val timestampAr: String = "الآن",
    val timestampEn: String = "Just now",
    val createdAtMillis: Long = 0L
) {
    fun localizedPackageTitle(language: AppLanguage): String =
        if (language == AppLanguage.AR) packageTitleAr else packageTitleEn

    fun localizedTimestamp(language: AppLanguage): String =
        if (language == AppLanguage.AR) timestampAr else timestampEn
}

const val DEFAULT_RATE_PER_1000_VIEWS_USD = 1.00
const val MIN_WITHDRAWAL_USD = 1.00
const val VIEW_QUALIFYING_MILLIS = 5_000L

fun calculateEarningsPerView(ratePer1000ViewsUsd: Double): Double =
    roundUsdEarnings(ratePer1000ViewsUsd.coerceIn(0.0, 100.0) / 1000.0)

fun roundUsdEarnings(amount: Double): Double =
    kotlin.math.round(amount.coerceAtLeast(0.0) * 10_000.0) / 10_000.0

fun formatUsdEarnings(amount: Double): String =
    String.format(java.util.Locale.US, "$%.3f", amount.coerceAtLeast(0.0))

enum class WithdrawalMethod(
    val titleAr: String,
    val titleEn: String,
    val flagEmoji: String
) {
    MOROCCO_CIH_CASHPLUS(
        titleAr = "🇲🇦 المغرب (الدرهم المغربي - CIH / Cash Plus)",
        titleEn = "🇲🇦 Morocco (MAD - CIH / Cash Plus)",
        flagEmoji = "🇲🇦"
    ),
    GLOBAL_USDT_BINANCE(
        titleAr = "🌍 باقي الدول (USDT - TRC20 / Binance Pay)",
        titleEn = "🌍 Global (USDT - TRC20 / Binance Pay)",
        flagEmoji = "🌍"
    );

    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.AR) titleAr else titleEn
}

enum class WithdrawalStatus {
    PENDING,
    PAID
}

data class WithdrawalRequest(
    val id: String,
    val creatorUid: String,
    val creatorHandle: String,
    val amountUsd: Double,
    val paymentMethod: WithdrawalMethod,
    val fullName: String = "",
    val accountOrWallet: String,
    val attachmentImageUrl: String = "",
    val paymentProofImageUrl: String = "",
    val status: WithdrawalStatus = WithdrawalStatus.PENDING,
    val timestampAr: String = "الآن",
    val timestampEn: String = "Just now",
    val createdAtMillis: Long = 0L
) {
    fun localizedTimestamp(language: AppLanguage): String =
        if (language == AppLanguage.AR) timestampAr else timestampEn
}

fun createWithdrawalPaidNotification(
    handle: String,
    amountUsd: Double,
    recipientUid: String = "",
    id: String = "notif_${System.currentTimeMillis()}"
): CreatorNotification {
    val formattedAmount = formatUsdEarnings(amountUsd)
    return CreatorNotification(
        id = id,
        recipientUid = recipientUid,
        recipientHandle = handle,
        messageAr = "✅ تم إرسال أرباحك بمبلغ $formattedAmount بنجاح! يمكنك مراجعة وصل التحويل في محفظتك.",
        messageEn = "✅ Your payout of $formattedAmount has been sent! Check your wallet for the transfer receipt.",
        timestampAr = "الآن",
        timestampEn = "Just now",
        isRead = false
    )
}

const val AUTO_HIDE_REPORT_THRESHOLD = 5

enum class ReportReason(
    val labelAr: String,
    val labelEn: String
) {
    INAPPROPRIATE_CONTENT(
        labelAr = "🚫 محتوى غير لائق أو مخالف",
        labelEn = "🚫 Inappropriate content"
    ),
    BROKEN_OR_SCAM_LINK(
        labelAr = "🔗 رابط احتيالي أو لا يعمل",
        labelEn = "🔗 Broken or scam link"
    ),
    IRRELEVANT_NOT_LIFE_HACK(
        labelAr = "⏳ فيديو لا يحل مشكلة يومية",
        labelEn = "⏳ Irrelevant / Not a life hack"
    );

    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.AR) labelAr else labelEn
}

data class VideoReport(
    val id: String,
    val videoId: String,
    val reporterUid: String = "",
    val reporterKey: String,
    val reason: ReportReason,
    val createdAtMillis: Long = System.currentTimeMillis()
)

sealed class ReportSubmissionResult {
    data class Accepted(
        val report: VideoReport,
        val distinctReportCount: Int,
        val shouldAutoHide: Boolean
    ) : ReportSubmissionResult()

    data object AlreadyReported : ReportSubmissionResult()
}

fun buildUserReportKey(videoId: String, reporterKey: String): String =
    "${videoId}::${reporterKey.trim().lowercase()}"

fun evaluateVideoReportSubmission(
    existingReports: List<VideoReport>,
    persistedUserReportKeys: Set<String>,
    videoId: String,
    reporterKey: String,
    reason: ReportReason
): ReportSubmissionResult {
    val normalizedReporter = reporterKey.trim().lowercase().ifEmpty { "guest_device" }
    val compositeKey = buildUserReportKey(videoId, normalizedReporter)
    val alreadyReported = persistedUserReportKeys.contains(compositeKey) ||
        existingReports.any {
            it.videoId == videoId && it.reporterKey.equals(normalizedReporter, ignoreCase = true)
        }
    if (alreadyReported) {
        return ReportSubmissionResult.AlreadyReported
    }

    val newReport = VideoReport(
        id = "rep_${System.currentTimeMillis()}_${normalizedReporter.hashCode()}",
        videoId = videoId,
        reporterKey = normalizedReporter,
        reason = reason
    )
    val updatedVideoReports = existingReports.filter { it.videoId == videoId } + newReport
    val distinctCount = updatedVideoReports.map { it.reporterKey.lowercase() }.distinct().size
    return ReportSubmissionResult.Accepted(
        report = newReport,
        distinctReportCount = distinctCount,
        shouldAutoHide = distinctCount >= AUTO_HIDE_REPORT_THRESHOLD
    )
}

const val DAILY_UPLOAD_LIMIT_STANDARD = 3
const val DAILY_UPLOAD_LIMIT_VIP = 10
const val TWENTY_FOUR_HOURS_MILLIS = 24L * 60L * 60L * 1000L

data class DailyUploadQuota(
    val isUnlimited: Boolean,
    val isVip: Boolean,
    val maxDailyPosts: Int,
    val usedToday: Int,
    val remainingToday: Int
) {
    val isExhausted: Boolean
        get() = !isUnlimited && remainingToday <= 0
}

fun buildUploadTimestampEntry(
    handle: String,
    timestampMillis: Long,
    uniqueSuffix: String = java.util.UUID.randomUUID().toString().take(8)
): String = "${handle.trim().lowercase()}|$timestampMillis|$uniqueSuffix"

fun calculateDailyUploadQuota(
    handle: String,
    isVip: Boolean,
    isAdminMode: Boolean,
    recordedEntries: Set<String>,
    nowMillis: Long = System.currentTimeMillis()
): DailyUploadQuota {
    if (isAdminMode) {
        return DailyUploadQuota(
            isUnlimited = true,
            isVip = isVip,
            maxDailyPosts = Int.MAX_VALUE,
            usedToday = 0,
            remainingToday = Int.MAX_VALUE
        )
    }
    val maxLimit = if (isVip) DAILY_UPLOAD_LIMIT_VIP else DAILY_UPLOAD_LIMIT_STANDARD
    val normalizedPrefix = "${handle.trim().lowercase()}|"
    val cutoff = nowMillis - TWENTY_FOUR_HOURS_MILLIS
    val used = recordedEntries.count { entry ->
        if (!entry.startsWith(normalizedPrefix)) {
            false
        } else {
            val ts = entry.removePrefix(normalizedPrefix).substringBefore("|").toLongOrNull() ?: 0L
            ts > cutoff
        }
    }
    val remaining = (maxLimit - used).coerceAtLeast(0)
    return DailyUploadQuota(
        isUnlimited = false,
        isVip = isVip,
        maxDailyPosts = maxLimit,
        usedToday = used,
        remainingToday = remaining
    )
}

fun buildAdvertiserContactActionUrl(rawContact: String): String? {
    val trimmed = rawContact.trim()
    if (trimmed.isEmpty()) return null

    val lower = trimmed.lowercase()
    return when {
        lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("mailto:") -> trimmed
        lower.startsWith("t.me/") || lower.startsWith("telegram.me/") ||
            lower.startsWith("wa.me/") || lower.startsWith("instagram.com/") ||
            lower.startsWith("www.instagram.com/") -> "https://$trimmed"
        lower.startsWith("ig:") || lower.startsWith("insta:") -> {
            val handle = trimmed.substringAfter(":").trim().removePrefix("@")
            if (handle.isNotEmpty()) "https://instagram.com/$handle" else null
        }
        lower.startsWith("tg:") || lower.startsWith("telegram:") -> {
            val handle = trimmed.substringAfter(":").trim().removePrefix("@")
            if (handle.isNotEmpty()) "https://t.me/$handle" else null
        }
        trimmed.contains("@") && trimmed.contains(".") && !trimmed.startsWith("@") && !trimmed.contains(" ") ->
            "mailto:$trimmed"
        trimmed.startsWith("+") || trimmed.replace(" ", "").replace("-", "").let {
            it.length >= 8 && it.all { ch -> ch.isDigit() }
        } -> {
            val digits = trimmed.filter { it.isDigit() }
            if (digits.length >= 8) "https://wa.me/$digits" else null
        }
        trimmed.startsWith("@") -> {
            val clean = trimmed.removePrefix("@").trim()
            if (clean.isNotEmpty() && !clean.contains(" ")) "https://t.me/$clean" else null
        }
        !trimmed.contains(" ") -> "https://t.me/$trimmed"
        else -> null
    }
}

val BUILT_IN_STORE_DOMAINS = listOf(
    "amazon",
    "amzn.to",
    "aliexpress",
    "jumia",
    "temu",
    "shein",
    "ebay",
    "noon",
    "youcan.shop",
    "myshopify.com"
)

val BUILT_IN_CPA_OFFER_DOMAINS = listOf(
    "cpagrip",
    "gripfile",
    "filestrue",
    "dwnlds",
    "verifysuper",
    "unlockedfiles",
    "ogads",
    "adbluemedia",
    "cpabuild",
    "filelodge.net"
)

val BUILT_IN_APP_DOMAINS = listOf(
    "play.google.com",
    "apps.apple.com"
)

val BUILT_IN_SITE_DOMAINS = listOf(
    "youtube.com",
    "youtu.be",
    "wa.me",
    "t.me",
    "fiverr.com",
    "binance.com"
)

val CPA_GRIP_DOMAINS = BUILT_IN_CPA_OFFER_DOMAINS

fun normalizeTrustedDomainInput(raw: String): String {
    val cleaned = raw.trim()
        .lowercase(java.util.Locale.US)
        .removePrefix("https://")
        .removePrefix("http://")
        .substringBefore("/")
        .substringBefore("?")
        .substringBefore("#")
        .substringBefore(":")
        .removePrefix("www.")
        .trim('.')
    if (cleaned.isEmpty() || cleaned.contains(" ") || cleaned.length > 100) return ""
    return if (Regex("^[a-z0-9][a-z0-9.-]*[a-z0-9]$").matches(cleaned)) cleaned else ""
}

fun isValidHttpsUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (!trimmed.startsWith("https://", ignoreCase = true)) return false
    if (trimmed.contains(" ") || trimmed.length <= 10) return false
    val host = extractCleanHost(trimmed)
    return host.contains(".") && !host.startsWith(".") && !host.endsWith(".")
}

private fun matchesDomainRule(host: String, rawRule: String): Boolean {
    val rule = rawRule.trim().lowercase(java.util.Locale.US).removePrefix("www.").trim('.')
    if (host.isEmpty() || rule.isEmpty()) return false
    return if (rule.contains(".")) {
        host == rule || host.endsWith(".$rule")
    } else {
        val labels = host.split(".")
        labels.size >= 2 && labels.dropLast(1).any { it == rule }
    }
}

fun isCpaOfferUrl(
    rawUrl: String,
    customDomains: TrustedDomainsConfig = TrustedDomainsConfig()
): Boolean {
    if (!isValidHttpsUrl(rawUrl)) return false
    val host = extractCleanHost(rawUrl)
    return (BUILT_IN_CPA_OFFER_DOMAINS + customDomains.cpaOfferDomains)
        .any { rule -> matchesDomainRule(host, rule) }
}

fun isRewardsTaskTag(rawTag: String): Boolean {
    val normalized = rawTag.trim().lowercase(java.util.Locale.US)
    if (normalized.isEmpty()) return false
    return normalized.contains("مهام") ||
        normalized.contains("مكاف") ||
        normalized.contains("cpa") ||
        normalized.contains("reward") ||
        normalized.contains("task")
}

fun isAutoVerifiedCpaOffer(
    url: String,
    actionType: ActionType,
    tag: String = "",
    customDomains: TrustedDomainsConfig = TrustedDomainsConfig()
): Boolean = isCpaOfferUrl(url, customDomains) || actionType == ActionType.PAID_TASK || isRewardsTaskTag(tag)

fun verifyAffiliateUrl(
    rawUrl: String,
    customDomains: TrustedDomainsConfig = TrustedDomainsConfig()
): VerificationStatus {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return VerificationStatus.EXTERNAL_LINK
    if (!isValidHttpsUrl(trimmed)) return VerificationStatus.INVALID_PROTOCOL

    val host = extractCleanHost(trimmed)
    return when {
        (BUILT_IN_STORE_DOMAINS + customDomains.storeDomains).any { matchesDomainRule(host, it) } ->
            VerificationStatus.VERIFIED_STORE
        (BUILT_IN_CPA_OFFER_DOMAINS + customDomains.cpaOfferDomains).any { matchesDomainRule(host, it) } ->
            VerificationStatus.VERIFIED_CPA_OFFER
        (BUILT_IN_APP_DOMAINS + customDomains.officialAppDomains).any { matchesDomainRule(host, it) } ->
            VerificationStatus.VERIFIED_APP
        (BUILT_IN_SITE_DOMAINS + customDomains.verifiedSiteDomains).any { matchesDomainRule(host, it) } ->
            VerificationStatus.VERIFIED_SITE
        else -> VerificationStatus.EXTERNAL_LINK
    }
}

fun formatLocalPrice(
    priceUsd: Double,
    selectedCountry: TargetCountry,
    videoCountry: TargetCountry
): String {
    val displayCountry = if (selectedCountry != TargetCountry.ALL) {
        selectedCountry
    } else if (videoCountry != TargetCountry.ALL) {
        videoCountry
    } else {
        TargetCountry.US
    }
    val converted = priceUsd * displayCountry.usdRate
    return if (displayCountry.decimalPlaces == 2) {
        String.format(java.util.Locale.US, "%.2f %s", converted, displayCountry.currencyCode)
    } else {
        val rounded = kotlin.math.round(converted).toInt()
        "$rounded ${displayCountry.currencyCode}"
    }
}

fun isAmazonUrl(rawUrl: String): Boolean {
    val host = extractCleanHost(rawUrl)
    return host == "amazon.com" ||
        host.endsWith(".amazon.com") ||
        host == "amzn.to" ||
        host.contains("amazon.")
}

fun isRedirectableAmazonLink(rawUrl: String): Boolean {
    val host = extractCleanHost(rawUrl)
    return host == "amazon.com" ||
        host == "www.amazon.com" ||
        host == "amzn.to" ||
        host == "www.amzn.to"
}

fun resolveSmartAmazonUrl(rawUrl: String, selectedCountry: TargetCountry): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return trimmed

    val normalized = if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        trimmed
    } else {
        "https://$trimmed"
    }

    if (!isRedirectableAmazonLink(normalized)) {
        return normalized
    }

    val targetDomain = selectedCountry.amazonDomain ?: "amazon.com"

    val schemeEnd = normalized.indexOf("://")
    val schemePrefix = if (schemeEnd != -1) normalized.substring(0, schemeEnd + 3) else "https://"
    val afterScheme = if (schemeEnd != -1) normalized.substring(schemeEnd + 3) else normalized

    val pathOrQueryIndex = afterScheme.indexOfAny(charArrayOf('/', '?', '#'))
    val suffix = if (pathOrQueryIndex != -1) afterScheme.substring(pathOrQueryIndex) else ""

    return "$schemePrefix$targetDomain$suffix"
}

fun extractCleanHost(rawUrl: String): String {
    return rawUrl.trim()
        .lowercase()
        .removePrefix("https://")
        .removePrefix("http://")
        .substringBefore("/")
        .substringBefore("?")
        .substringBefore("#")
        .removePrefix("www.")
}

fun formatBannerStoreName(
    rawUrl: String,
    selectedCountry: TargetCountry,
    fallbackExternalLabel: String,
    customDomains: TrustedDomainsConfig = TrustedDomainsConfig()
): String {
    val resolved = resolveSmartAmazonUrl(rawUrl, selectedCountry)
    val status = verifyAffiliateUrl(resolved, customDomains)
    if (!status.isVerified) {
        return fallbackExternalLabel
    }
    val host = extractCleanHost(resolved)
    return host.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.US) else it.toString() }
}

data class SmartStarRating(
    val score: Double,
    val filledStars: Int
) {
    val formattedScore: String
        get() = String.format(java.util.Locale.US, "%.1f", score)
}

fun calculateSmartRating(realClicks: Int): SmartStarRating {
    return when {
        realClicks < 50 -> SmartStarRating(score = 3.8, filledStars = 3)
        realClicks < 200 -> SmartStarRating(score = 4.4, filledStars = 4)
        realClicks < 500 -> SmartStarRating(score = 4.8, filledStars = 5)
        else -> SmartStarRating(score = 4.9, filledStars = 5)
    }
}

private val COMMENT_LINK_REGEX = Regex(
    pattern = """(https?://\S*|\bhttps?\b|www\.\S*|\bwww\b|\b(bit\.ly|amzn\.to|tinyurl\.com|goo\.gl|youtu\.be|t\.co)\b(/\S*)?|\b[a-z0-9-]+\.(com|ma|net|org|io|sa|ae|fr|de|es|it|uk|ca|eg|tr|co|me|tv|app|xyz|info|biz)\b(/\S*)?)""",
    options = setOf(RegexOption.IGNORE_CASE)
)

private val PROFANITY_WORDS = setOf(
    // English offensive / spam words
    "fuck", "shit", "bitch", "asshole", "bastard", "idiot", "stupid", "moron", "scam", "trash", "loser",
    // Arabic offensive / abusive words (normalized)
    "غبي", "احمق", "تافه", "حقير", "سافل", "منحط", "كلب", "حمار", "لعنه", "يلعن", "نصاب", "كذاب", "وقح", "زباله"
)

fun validateCommentText(rawText: String): CommentValidationResult {
    val trimmed = rawText.trim()
    if (trimmed.isEmpty()) return CommentValidationResult.Empty

    val lower = trimmed.lowercase()
    if (lower.contains("http://") ||
        lower.contains("https://") ||
        lower.contains("www.") ||
        COMMENT_LINK_REGEX.containsMatchIn(lower)
    ) {
        return CommentValidationResult.BlockedLink
    }

    val normalized = normalizeForProfanityCheck(lower)
    val tokens = normalized.split(Regex("""[\s\p{Punct}]+""")).filter { it.isNotBlank() }
    if (tokens.any { token -> PROFANITY_WORDS.any { bad -> token == bad || token.contains(bad) } }) {
        return CommentValidationResult.BlockedProfanity
    }

    return CommentValidationResult.Valid(trimmed)
}

private fun normalizeForProfanityCheck(input: String): String {
    return input
        .replace(Regex("""[\u064B-\u065F\u0670]"""), "")
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
}
