package com.example.localization

import androidx.compose.runtime.Immutable
import com.example.model.ActionType
import com.example.model.AppLanguage
import com.example.model.VerificationStatus

@Immutable
interface AppStrings {
    val appTitle: String
    val switchLangLabel: String
    val selectCountryTitle: String
    val searchCountryPlaceholder: String
    val noCountriesFound: String
    val allGlobalLabel: String
    val verifiedStoreBadge: String
    val externalLinkBadge: String
    val bannerVerifiedShort: String
    val bannerExternalShort: String
    val bannerExternalStoreLabel: String
    val bannerClicksFormat: String
    val freeLabel: String
    val realClicksFormat: String
    val clickCountedNotice: String
    val orderNowCta: String
    val registerNowCta: String
    val downloadAppCta: String
    val affiliateDisclaimer: String
    val tapToViewOffer: String
    val shareChooserTitle: String
    val shareMessageTemplate: String
    val guestBadge: String
    val createPostButton: String
    val noVideosForCountry: String
    val showAllCountries: String
    val pausedLabel: String
    val inAppBrowserLoading: String
    val openExternalBrowser: String
    val secureConnection: String
    val externalConnection: String
    val simulatedDestinationTitle: String
    val simulatedDestinationBody: String
    val closeLabel: String
    val loginTitle: String
    val loginSubtitle: String
    val handlePlaceholder: String
    val continueAsCreator: String
    val quickDemoLogin: String
    val createPostTitle: String
    val videoUploadBanner: String
    val pickVideoFromGallery: String
    val orSimulateClip: String
    val simValidClip: String
    val simTooLongClip: String
    val durationTooLongError: String
    val durationValidFormat: String
    val cloudinaryNotice: String
    val titleLabel: String
    val titlePlaceholder: String
    val tagLabel: String
    val tagPlaceholder: String
    val targetCountryLabel: String
    val addAffiliateToggle: String
    val actionTypeLabel: String
    val actionBuy: String
    val actionRegister: String
    val actionDownload: String
    val productImageLabel: String
    val uploadProductImagePrompt: String
    val orPasteImageUrl: String
    val productImageUrlPlaceholder: String
    val removeProductImage: String
    val productNameLabel: String
    val productNamePlaceholder: String
    val productPriceLabel: String
    val affiliateUrlLabel: String
    val affiliateUrlPlaceholder: String
    val liveUrlCheckLabel: String
    val amazonGeoRedirectHint: String
    val publishButton: String
    val uploadingCloudinary: String
    val publishedSuccess: String
    val signOutLabel: String
    val signedInAs: String
    val likesLabel: String
    val commentsLabel: String
    val shareLabel: String
    val muteToggleLabel: String
    val commentsSheetTitle: String
    val sortNewest: String
    val sortTop: String
    val writeCommentPlaceholder: String
    val sendCommentLabel: String
    val loginToCommentPrompt: String
    val signInToCommentButton: String
    val commentLinkBlockedError: String
    val commentProfanityBlockedError: String
    val justNowLabel: String
    val noCommentsYet: String
    val saveLabel: String
    val savedShortLabel: String
    val savedToastAdded: String
    val savedToastRemoved: String
    val profileTitle: String
    val savedTabLabel: String
    val myReelsTabLabel: String
    val noSavedReelsTitle: String
    val noSavedReelsBody: String
    val noMyReelsTitle: String
    val noMyReelsBody: String
    val browseReelsButton: String
    val removeSavedLabel: String
    val signInFromProfileButton: String
    val resetFiltersLabel: String
    val noVideosForFilter: String
    val urgencyTrendingBadge: String
    val searchButtonLabel: String
    val searchInputPlaceholder: String
    val searchTabVideos: String
    val searchTabCreators: String
    val searchEmptyVideos: String
    val searchEmptyCreators: String
    val creatorReelsCountFormat: String
    val viewCreatorProfileButton: String
    val freeQuotaExhaustedAlert: String
    val freeQuotaProgressFormat: String
    val topUpCreditsButton: String
    val creatorBalanceVipLabel: String
    val creatorBalanceClicksFormat: String
    val packagesModalTitle: String
    val packagesModalSubtitle: String
    val popularPackBadge: String
    val sendReceiptViaGmailButton: String
    val gmailFallbackNotice: String
    val transferDetailsSectionTitle: String
    val transferDetailsSectionSubtitle: String
    val officialSupportEmailLabel: String
    val copyLabel: String
    val copiedToastFormat: String
    val notificationsTitle: String
    val noNotificationsYet: String
    val notificationsSignInPrompt: String
    val markAllReadButton: String
    val adminModeToggleLabel: String
    val adminModeActiveBadge: String
    val adminShieldLabel: String
    val adminQuickControlsTitle: String
    val adminBannerDisableAction: String
    val adminBannerEnableAction: String
    val adminGrantVerifiedAction: String
    val adminRevokeVerifiedAction: String
    val adminPinVideoAction: String
    val adminUnpinVideoAction: String
    val adminDeleteVideoAction: String
    val adminBanCreatorAction: String
    val adminOpenCreditsPanelAction: String
    val adminCreditsPanelTitle: String
    val adminSearchCreatorPlaceholder: String
    val adminAdd200Button: String
    val adminAdd1000Button: String
    val adminActivateVipButton: String
    val adminUnbanCreatorButton: String
    val creatorBannedBadge: String
    val creatorBannedPublishError: String
    val pinnedBadgeLabel: String
    val bannerPausedByAdminNotice: String
    val adminActionDoneNotice: String
    val adminPinDialogTitle: String
    val adminPinDialogSubtitle: String
    val adminPinPlaceholder: String
    val adminPinUnlockButton: String
    val adminPinWrongError: String
    val exitAdminModeButton: String
    val adminModeExitedNotice: String
    val adminTabLimitReachedFormat: String
    val adminTabCreatorsFormat: String
    val adminNoExhaustedVideos: String
    val adminRechargeReactivateButton: String
    val adminBannerReactivatedNotice: String
    val reportShortLabel: String
    val reportModalTitle: String
    val reportModalSubtitle: String
    val submitReportButton: String
    val reportThankYouNotice: String
    val reportAlreadySubmittedNotice: String
    val adminTabReportsFormat: String
    val adminNoReportsMessage: String
    val adminAutoHiddenReviewBadge: String
    val adminReportsCountFormat: String
    val adminReportDeleteVideoButton: String
    val adminReportBanUserButton: String
    val adminReportDismissRestoreButton: String
    val adminReportRestoredNotice: String
    val adminReportBannedDeletedNotice: String
    val dailyUploadRemainingFormat: String
    val dailyUploadUnlimitedAdminLabel: String
    val dailyUploadLimitReachedStandardAlert: String
    val dailyUploadLimitReachedVipAlert: String
    val upgradeToVipButton: String
    val actionPaidTask: String
    val paidTaskCta: String
    val paidTaskTitleLabel: String
    val paidTaskTitlePlaceholder: String
    val rewardValueLabel: String
    val rewardValuePlaceholder: String
    val rewardTypeLabel: String
    val advertiserContactLabel: String
    val advertiserContactPlaceholder: String
    val paidTaskBadgeLabel: String
    val advertiserContactFallbackCopied: String
    val termsAndPrivacyLink: String
    val termsAndPrivacyTitle: String
    val termsCreatorResponsibilityTitle: String
    val termsCreatorResponsibilityBody: String
    val termsExternalDisclaimerTitle: String
    val termsExternalDisclaimerBody: String
    val termsPackagesPolicyTitle: String
    val termsPackagesPolicyBody: String
    val authWelcomeTitle: String
    val authWelcomeSubtitle: String
    val signInWithGoogleButton: String
    val loadingLiveFeedLabel: String
    val emptyLiveFeedMessage: String
    val postFirstReelLabel: String
    val videoRequiredNotice: String
    val uploadStepVideoLabel: String
    val uploadStepImageLabel: String
    val uploadStepSavingLabel: String
    val cloudinaryUploadFailedFormat: String
    val authModalTitle: String
    val authModalSubtitle: String
    val continueBrowsingGuestButton: String
    val editProfileButton: String
    val editProfileTitle: String
    val changeAvatarButton: String
    val displayNameLabel: String
    val displayNamePlaceholder: String
    val usernameHandleLabel: String
    val usernameHandlePlaceholder: String
    val saveProfileButton: String
    val savingProfileProgressLabel: String
    val uploadingAvatarProgressLabel: String
    val profileUpdatedSuccess: String
    val invalidProfileInputError: String
    val onVideoTextLabel: String
    val onVideoTextPlaceholder: String
    val onVideoTextHelper: String
    val supportRequestSectionTitle: String
    val supportRequestSectionSubtitle: String
    val supportRequestMessagePlaceholder: String
    val attachReceiptPhotoButton: String
    val uploadingReceiptProgressLabel: String
    val receiptAttachedBadge: String
    val removeReceiptButton: String
    val submitSupportRequestButton: String
    val submittingRequestProgressLabel: String
    val supportRequestSentSuccess: String
    val supportRequestValidationError: String
    val secondaryGmailOptionLabel: String
    val adminTabTopupRequestsFormat: String
    val adminNoSupportRequests: String
    val adminCustomCreditsPlaceholder: String
    val adminApplyCustomCreditsButton: String
    val adminSendTextReplyButton: String
    val adminReplyPlaceholder: String
    val adminSendReplyConfirmButton: String
    val adminReplySentNotice: String
    val adminLatestReplyLabel: String
    val supportStatusPending: String
    val supportStatusReplied: String
    val supportStatusFulfilled: String
    val receiptImagePreviewTitle: String
    val adminTabAdminsFormat: String
    val adminAdminsSectionTitle: String
    val adminSearchUsersPlaceholder: String
    val adminActiveAdminsHeader: String
    val adminAllMembersHeader: String
    val adminSuperAdminBadge: String
    val adminSubAdminBadge: String
    val adminMakeAdminButton: String
    val adminRevokeAdminButton: String
    val adminPromotedNoticeFormat: String
    val adminRevokedNoticeFormat: String
    val adminNoMembersMatch: String
    val viewsEarningsCardTitle: String
    val totalViewsStatLabel: String
    val currentBalanceStatLabel: String
    val ratePer1000HintFormat: String
    val withdrawEarningsButton: String
    val withdrawMinimumHint: String
    val myWithdrawalsHeader: String
    val withdrawalStatusPending: String
    val withdrawalStatusPaid: String
    val viewPaymentProofButton: String
    val withdrawModalTitle: String
    val withdrawAvailableLabelFormat: String
    val withdrawAmountLabel: String
    val withdrawAmountHint: String
    val withdrawMethodTitle: String
    val withdrawFullNameLabel: String
    val withdrawMoroccoAccountLabel: String
    val withdrawGlobalWalletLabel: String
    val attachAccountQrButton: String
    val uploadingAttachmentLabel: String
    val attachmentReadyBadge: String
    val removeAttachmentButton: String
    val submitWithdrawButton: String
    val submittingWithdrawLabel: String
    val withdrawValidationAmountError: String
    val withdrawValidationFieldsError: String
    val withdrawRequestSuccessNotice: String
    val adminTabWithdrawalsFormat: String
    val adminSearchWithdrawalPlaceholder: String
    val adminViewsRateTitle: String
    val adminViewsRateSaveButton: String
    val adminViewsRateSavedNotice: String
    val adminViewsRateInvalidError: String
    val adminNoWithdrawalsMessage: String
    val adminConfirmPayoutButton: String
    val adminAttachTransferProofButton: String
    val adminPayoutConfirmedNotice: String
    val adminAccountAttachmentLabel: String
    val adminTransferProofLabel: String
    val adminCopyDetailsButton: String
    val shareAppIconDesc: String
    val shareAppButtonLabel: String
    val shareAppChooserTitle: String
    val shareAppMessageTemplate: String
    val appLinkCopiedToast: String
    val cpaOfferDetectedMessage: String
    val verifiedCpaBadgeLabel: String
    val verifiedCpaOfferBadge: String
    val verifiedAppBadge: String
    val verifiedSiteBadge: String
    val autoVerifiedLinkSuccessFormat: String
    val unverifiedExternalLinkNotice: String
    val invalidHttpsProtocolError: String
    val adminTabDomainsFormat: String
    val adminDomainsTitle: String
    val adminDomainsSubtitle: String
    val adminDomainInputPlaceholder: String
    val adminDomainAddButton: String
    val adminDomainInvalidError: String
    val adminDomainAddedNoticeFormat: String
    val adminDomainRemovedNotice: String
    val adminDomainCustomListTitle: String
    val adminDomainBuiltInListTitle: String
    val adminDomainEmptyCustomMessage: String
    // SEO Guides & Articles
    val guidesTabLabel: String
    val reelsTabLabel: String
    val postTypeChooserTitle: String
    val postTypeChooserSubtitle: String
    val postTypeReelTitle: String
    val postTypeReelSubtitle: String
    val postTypeGuideTitle: String
    val postTypeGuideSubtitle: String
    val createGuideTitle: String
    val guideCoverImageLabel: String
    val guideCoverPickPrompt: String
    val guideCoverRequiredError: String
    val guideTitleLabel: String
    val guideTitlePlaceholder: String
    val guideBodyLabel: String
    val guideBodyPlaceholder: String
    val guideBodyHelper: String
    val guideValidationError: String
    val guidePublishButton: String
    val guideUploadingCoverLabel: String
    val guideSavingLabel: String
    val guidePublishedSuccess: String
    val guideBannerSectionTitle: String
    val guideBannerMidBadge: String
    val guideBannerEndBadge: String
    val guideReadButton: String
    val guideShareButton: String
    val guideShareChooserTitle: String
    val guideShareMessageTemplate: String
    val guideSeoPreviewLabel: String
    val guidesEmptyTitle: String
    val guidesEmptyBody: String
    val guidesPostFirstButton: String
    val searchTabGuides: String
    val searchEmptyGuides: String
    val guideDeleteConfirmNotice: String
    // Official Legal Pages
    val legalPrivacyLink: String
    val legalTermsLink: String
    val legalDisclaimerLink: String
    val legalOfficialEmailLabel: String
    val legalPlatformSubtitle: String
    val legalPrivacyTitle: String
    val legalPrivacyIntro: String
    val legalPrivacyCookiesTitle: String
    val legalPrivacyCookiesBody: String
    val legalPrivacyDataTitle: String
    val legalPrivacyDataBody: String
    val legalPrivacyRightsTitle: String
    val legalPrivacyRightsBody: String
    val legalTermsTitle: String
    val legalTermsProhibitedTitle: String
    val legalTermsProhibitedBody: String
    val legalTermsModerationTitle: String
    val legalTermsModerationBody: String
    val legalTermsCreatorsTitle: String
    val legalTermsCreatorsBody: String
    val legalDisclaimerTitle: String
    val legalDisclaimerAffiliateTitle: String
    val legalDisclaimerAffiliateBody: String
    val legalDisclaimerThirdPartyTitle: String
    val legalDisclaimerThirdPartyBody: String
    val legalDisclaimerAdsTitle: String
    val legalDisclaimerAdsBody: String
    // Promo Code
    val promoCodeLabel: String
    val promoCodePlaceholder: String
    val promoCodeBoxTitle: String
    val promoCodeCopyButton: String
    val promoCodeCopiedToast: String
    val chatWithAdminButton: String
    val adminChatHeaderTitle: String
    val adminChatHeaderSubtitle: String
    val adminChatReplyHeaderTitle: String
    val adminChatInputPlaceholder: String
    val adminChatAttachPhotoButton: String
    val adminChatUploadingImageLabel: String
    val adminChatSendButton: String
    val adminChatEmptyUserTitle: String
    val adminChatEmptyUserBody: String
    val adminChatEmptyAdminBody: String
    val adminChatRoleBadgeAdmin: String
    val adminChatRoleBadgeYou: String
    val adminChatPhotoOnlyPreview: String
    val adminChatImageAttachedLabel: String
    val adminChatSendFailedError: String
    val adminChatMessageRequiredError: String
    val adminTabChatsFormat: String
    val adminSearchChatMemberPlaceholder: String
    val adminChatsEmptyInbox: String
    val adminChatsStartNewSection: String
    val adminChatsActiveSection: String
    val adminChatsStartButton: String
    val shareProfileButtonLabel: String
    val shareProfileMessageTemplate: String
    val shareProfileChooserTitle: String
    val shareProfileCopiedToast: String
    val profileGuidesSectionTitle: String
    val followButtonLabel: String
    val followingButtonLabel: String
    val followersStatLabel: String
    val feedTabForYou: String
    val feedTabFollowing: String
    val followingEmptySignInTitle: String
    val followingEmptyNoneTitle: String
    val followingExploreButton: String
    val followedToastFormat: String
    val unfollowedToastFormat: String
    val followActionFailedToast: String
    val postOptionsMenuDesc: String
    val editPostMenuLabel: String
    val deletePostMenuLabel: String
    val editReelModalTitle: String
    val editGuideModalTitle: String
    val editPostTitleLabel: String
    val editReelOnVideoTextLabel: String
    val editGuideBodyLabel: String
    val editPostBannerSectionTitle: String
    val editPostAddBannerToggle: String
    val editPostPreservedClicksFormat: String
    val editPostSaveButton: String
    val editPostSavingLabel: String
    val editPostSavedToast: String
    val editPostFailedToast: String
    val editPostInvalidTitleError: String
    val editPostInvalidGuideBodyError: String
    val editPostInvalidBannerUrlError: String
    val deletePostConfirmTitle: String
    val deletePostConfirmBody: String
    val deletePostConfirmButton: String
    val deletePostCancelButton: String
    val deletePostSuccessToast: String
    val deletePostFailedToast: String
    val editPostCategoryLabel: String
    val viewsCountFormat: String
    val viewsLabelDesc: String
}

private object ArabicStrings : AppStrings {
    override val appTitle = "SolveReels"
    override val switchLangLabel = "EN"
    override val selectCountryTitle = "استهداف الدولة"
    override val searchCountryPlaceholder = "ابحث عن دولة أو عملة..."
    override val noCountriesFound = "لا توجد دولة مطابقة"
    override val allGlobalLabel = "الكل / عالمي"
    override val verifiedStoreBadge = "🛍️ متجر موثق"
    override val externalLinkBadge = "رابط خارجي ↗"
    override val bannerVerifiedShort = "موثق ✓"
    override val bannerExternalShort = "خارجي ↗"
    override val bannerExternalStoreLabel = "رابط خارجي"
    override val bannerClicksFormat = "🔥 %d نقرة"
    override val freeLabel = "مجاني"
    override val realClicksFormat = "🔥 %d نقرة حقيقية"
    override val clickCountedNotice = "✓ تم احتساب نقرتك الحقيقية"
    override val orderNowCta = "اطلب المنتج الآن"
    override val registerNowCta = "سجل الآن"
    override val downloadAppCta = "حمل التطبيق"
    override val affiliateDisclaimer = "قد يحصل الناشر على عمولة من الروابط المرفقة دون تكلفة إضافية عليك"
    override val tapToViewOffer = "اضغط لعرض الحل والرابط"
    override val shareChooserTitle = "مشاركة فيديو الحل"
    override val shareMessageTemplate = "شاهد هذا الحل السريع على SolveReels: %s"
    override val guestBadge = "تصفح كزائر"
    override val createPostButton = "نشر حل"
    override val noVideosForCountry = "لا توجد فيديوهات مخصصة لهذه الدولة حالياً"
    override val showAllCountries = "عرض الفيديوهات العالمية"
    override val pausedLabel = "متوقف مؤقتاً"
    override val inAppBrowserLoading = "جاري فتح الرابط بأمان..."
    override val openExternalBrowser = "فتح في المتصفح الخارجي"
    override val secureConnection = "اتصال آمن وموثق"
    override val externalConnection = "صفحة خارجية"
    override val simulatedDestinationTitle = "معاينة صفحة العرض داخل التطبيق"
    override val simulatedDestinationBody = "تم فتح الرابط بنجاح داخل المتصفح الداخلي واحتساب نقرة حقيقية واحدة لهذا الحساب."
    override val closeLabel = "إغلاق"
    override val loginTitle = "تسجيل دخول سريع للناشرين"
    override val loginSubtitle = "تصفح الفيديوهات مفتوح للجميع كزائر. سجل دخولك في ثوانٍ لمشاركة حلولك اليومية."
    override val handlePlaceholder = "اسم المستخدم (مثال: @ahmed_hacks)"
    override val continueAsCreator = "دخول وفتح استوديو النشر"
    override val quickDemoLogin = "دخول سريع بحساب @tariq_solves"
    override val createPostTitle = "نشر فيديو حل جديد"
    override val videoUploadBanner = "💡 ارفع فيديو يحل مشكلة يومية في 30 ثانية أو أقل"
    override val pickVideoFromGallery = "اختيار فيديو من الجهاز"
    override val orSimulateClip = "أو جرّب محاكاة التحقق:"
    override val simValidClip = "فيديو 18 ثانية ✓"
    override val simTooLongClip = "فيديو 45 ثانية ✕"
    override val durationTooLongError = "مدة الفيديو تتجاوز الحد الأقصى (30 ثانية). يرجى اختيار مقطع أقصر."
    override val durationValidFormat = "✓ مقطع صالح (%d ثانية / الحد الأقصى 30 ث)"
    override val cloudinaryNotice = "☁️ يُضغط الفيديو ويُخزن عبر Cloudinary تلقائياً بجودة عالية"
    override val titleLabel = "عنوان الفيديو / وصف الحل *"
    override val titlePlaceholder = "مثال: تنظيم أسلاك المكتب في 10 ثوانٍ بطريقة ذكية"
    override val tagLabel = "تصنيف المشكلة"
    override val tagPlaceholder = "مثال: حلول تقنية"
    override val targetCountryLabel = "دولة الاستهداف"
    override val addAffiliateToggle = "إضافة بانر تسويقي؟ (اختياري)"
    override val actionTypeLabel = "نوع الإجراء"
    override val actionBuy = "شراء"
    override val actionRegister = "تسجيل"
    override val actionDownload = "تحميل"
    override val productImageLabel = "صورة المنتج أو العرض"
    override val uploadProductImagePrompt = "اضغط لرفع صورة المنتج من جهازك"
    override val orPasteImageUrl = "أو ضع رابط صورة (Image URL)"
    override val productImageUrlPlaceholder = "https://example.com/product.jpg"
    override val removeProductImage = "حذف الصورة"
    override val productNameLabel = "اسم المنتج أو العرض"
    override val productNamePlaceholder = "مثال: منظم أسلاك مغناطيسي"
    override val productPriceLabel = "السعر (%s)"
    override val affiliateUrlLabel = "رابط التسويق بالعمولة"
    override val affiliateUrlPlaceholder = "https://amazon.com/dp/..."
    override val liveUrlCheckLabel = "فحص الرابط المباشر:"
    override val amazonGeoRedirectHint = "💡 سيتم توجيه الزوار تلقائياً لمتجر أمازون الخاص بدولتهم."
    override val publishButton = "نشر الفيديو الآن"
    override val uploadingCloudinary = "جاري الضغط والرفع عبر Cloudinary..."
    override val publishedSuccess = "تم نشر الفيديو وإضافته للقائمة!"
    override val signOutLabel = "تسجيل الخروج"
    override val signedInAs = "مسجل كـ %s"
    override val likesLabel = "إعجاب"
    override val commentsLabel = "تعليقات"
    override val shareLabel = "مشاركة"
    override val muteToggleLabel = "كتم أو تشغيل الصوت"
    override val commentsSheetTitle = "التعليقات"
    override val sortNewest = "الأحدث"
    override val sortTop = "الأبرز"
    override val writeCommentPlaceholder = "أضف تعليقاً مفيداً..."
    override val sendCommentLabel = "إرسال"
    override val loginToCommentPrompt = "سجل دخولك في ثوانٍ لتتمكن من إضافة تعليق"
    override val signInToCommentButton = "تسجيل الدخول للتعليق"
    override val commentLinkBlockedError = "⚠️ عذراً، يُمنع نشر الروابط في التعليقات لحماية حقوق الناشرين."
    override val commentProfanityBlockedError = "⚠️ يرجى الالتزام بتعليق محترم ومفيد."
    override val justNowLabel = "الآن"
    override val noCommentsYet = "لا توجد تعليقات بعد. كن أول من يعلق!"
    override val saveLabel = "حفظ"
    override val savedShortLabel = "محفوظ"
    override val savedToastAdded = "تم حفظ الفيديو في المفضلة"
    override val savedToastRemoved = "تمت إزالة الفيديو من المحفوظات"
    override val profileTitle = "الملف الشخصي"
    override val savedTabLabel = "المحفوظات"
    override val myReelsTabLabel = "منشوراتي"
    override val noSavedReelsTitle = "لا توجد فيديوهات محفوظة بعد"
    override val noSavedReelsBody = "اضغط على أيقونة الحفظ 🔖 بجانب أي فيديو لتعود إليه وتشتري لاحقاً."
    override val noMyReelsTitle = "لم تنشر أي حلول بعد"
    override val noMyReelsBody = "شارك أول فيديو حل سريع في 30 ثانية أو أقل."
    override val browseReelsButton = "تصفح الفيديوهات"
    override val removeSavedLabel = "إزالة من المحفوظات"
    override val signInFromProfileButton = "تسجيل الدخول"
    override val resetFiltersLabel = "عرض كل الفيديوهات"
    override val noVideosForFilter = "لا توجد فيديوهات مطابقة لهذا التصنيف أو الدولة"
    override val urgencyTrendingBadge = "⚡ رائج الآن • يلقى إقبالاً كبيراً في دولتك"
    override val searchButtonLabel = "بحث"
    override val searchInputPlaceholder = "ابحث عن فيديو، منتج، تصنيف أو @مستخدم..."
    override val searchTabVideos = "الفيديوهات / المنتجات"
    override val searchTabCreators = "المستخدمين / الناشرين"
    override val searchEmptyVideos = "لا توجد فيديوهات أو منتجات مطابقة للبحث"
    override val searchEmptyCreators = "لا يوجد ناشرون مطابقون للبحث"
    override val creatorReelsCountFormat = "%d فيديو"
    override val viewCreatorProfileButton = "دخول للملف"
    override val freeQuotaExhaustedAlert = "🔴 انتهى الرصيد المجاني (25/25 نقرة) - البانر متوقف حالياً"
    override val freeQuotaProgressFormat = "الرصيد المجاني: %d / %d نقرة"
    override val topUpCreditsButton = "اشحن رصيد النقرات"
    override val creatorBalanceVipLabel = "👑 عضو VIP (نقرات مفتوحة)"
    override val creatorBalanceClicksFormat = "⚡ رصيد النقرات المدفوع: %d نقرة"
    override val packagesModalTitle = "باقات شحن النقرات"
    override val packagesModalSubtitle = "اختر الباقة المناسبة لمتابعة عرض روابطك التسويقية وتحقيق الأرباح"
    override val popularPackBadge = "الأكثر طلباً"
    override val sendReceiptViaGmailButton = "✉️ أرسل وصل الدفع عبر Gmail"
    override val gmailFallbackNotice = "تعذر فتح تطبيق البريد؛ انسخ البريد الإلكتروني وأرسل الوصل يدوياً"
    override val transferDetailsSectionTitle = "بيانات التحويل والدفع"
    override val transferDetailsSectionSubtitle = "حوّل مبلغ الباقة إلى أحد الحسابات التالية ثم أرسل الوصل عبر Gmail:"
    override val officialSupportEmailLabel = "بريد التفعيل الرسمي (Gmail)"
    override val copyLabel = "نسخ"
    override val copiedToastFormat = "✓ تم نسخ %s"
    override val notificationsTitle = "الإشعارات"
    override val noNotificationsYet = "لا توجد إشعارات شحن أو تفعيل حالياً"
    override val notificationsSignInPrompt = "سجل دخولك كناشر لاستلام إشعارات شحن الباقات وتفعيل الروابط"
    override val markAllReadButton = "تحديد الكل كمقروء"
    override val adminModeToggleLabel = "وضع المدير (تجريبي)"
    override val adminModeActiveBadge = "🛡️ وضع المدير مفعل"
    override val adminShieldLabel = "أدوات المدير"
    override val adminQuickControlsTitle = "تحكم المدير السريع"
    override val adminBannerDisableAction = "إيقاف البانر التسويقي فوراً"
    override val adminBannerEnableAction = "تشغيل البانر التسويقي"
    override val adminGrantVerifiedAction = "منح شارة \"متجر موثق ✓\" يدوياً"
    override val adminRevokeVerifiedAction = "إلغاء شارة التوثيق اليدوي"
    override val adminPinVideoAction = "تثبيت الفيديو في المقدمة (Pin)"
    override val adminUnpinVideoAction = "إلغاء تثبيت الفيديو"
    override val adminDeleteVideoAction = "حذف / حظر الفيديو نهائياً"
    override val adminBanCreatorAction = "حظر صاحب الفيديو من النشر مستقبلاً"
    override val adminOpenCreditsPanelAction = "لوحة شحن أرصدة المستخدمين ⚡"
    override val adminCreditsPanelTitle = "لوحة شحن الرصيد السريعة"
    override val adminSearchCreatorPlaceholder = "ابحث عن @اسم المستخدم..."
    override val adminAdd200Button = "+200 نقرة"
    override val adminAdd1000Button = "+1000 نقرة"
    override val adminActivateVipButton = "تفعيل VIP"
    override val adminUnbanCreatorButton = "رفع الحظر"
    override val creatorBannedBadge = "🚫 محظور من النشر"
    override val creatorBannedPublishError = "🚫 حسابك محظور حالياً من النشر بواسطة الإدارة"
    override val pinnedBadgeLabel = "📌 مثبت"
    override val bannerPausedByAdminNotice = "🛡️ البانر متوقف من طرف المدير"
    override val adminActionDoneNotice = "✓ تم تنفيذ إجراء المدير بنجاح"
    override val adminPinDialogTitle = "وضع المدير السري"
    override val adminPinDialogSubtitle = "أدخل الرمز السري للمدير (PIN) للمتابعة"
    override val adminPinPlaceholder = "الرمز السري"
    override val adminPinUnlockButton = "تفعيل وضع المدير"
    override val adminPinWrongError = "الرمز السري غير صحيح"
    override val exitAdminModeButton = "خروج من وضع المدير"
    override val adminModeExitedNotice = "تم الخروج من وضع المدير"
    override val adminTabLimitReachedFormat = "⚠️ فيديوهات وصلت للحد (25 نقرة) (%d)"
    override val adminTabCreatorsFormat = "أرصدة الناشرين (%d)"
    override val adminNoExhaustedVideos = "✅ لا توجد فيديوهات وصلت للحد المجاني (25 نقرة) حالياً"
    override val adminRechargeReactivateButton = "شحن رصيد وإعادة تفعيل البانر"
    override val adminBannerReactivatedNotice = "✓ تم شحن الرصيد وإعادة تفعيل البانر فوراً"
    override val reportShortLabel = "إبلاغ"
    override val reportModalTitle = "الإبلاغ عن الفيديو"
    override val reportModalSubtitle = "اختر سبب الإبلاغ لمساعدتنا في الحفاظ على جودة الحلول:"
    override val submitReportButton = "إرسال البلاغ"
    override val reportThankYouNotice = "✅ شكراً لك، تم استلام بلاغك وسيتم مراجعته فوراً."
    override val reportAlreadySubmittedNotice = "✓ لقد قمت بالإبلاغ عن هذا الفيديو مسبقاً وهو قيد المراجعة."
    override val adminTabReportsFormat = "🚩 البلاغات (%d)"
    override val adminNoReportsMessage = "✅ لا توجد بلاغات نشطة حالياً"
    override val adminAutoHiddenReviewBadge = "⚠️ مخفي مؤقتاً • قيد المراجعة (5+ بلاغات)"
    override val adminReportsCountFormat = "🚩 %d بلاغ"
    override val adminReportDeleteVideoButton = "🗑️ حذف الفيديو نهائياً"
    override val adminReportBanUserButton = "⛔ حذف الفيديو وحظر الناشر"
    override val adminReportDismissRestoreButton = "✅ تجاهل البلاغ وإعادة نشر الفيديو"
    override val adminReportRestoredNotice = "✓ تم تجاهل البلاغ وإعادة نشر الفيديو للعامة"
    override val adminReportBannedDeletedNotice = "✓ تم حذف الفيديو وحظر الناشر نهائياً"
    override val dailyUploadRemainingFormat = "متبقي لك اليوم: %d/%d منشورات"
    override val dailyUploadUnlimitedAdminLabel = "🛡️ وضع المدير: نشر غير محدود"
    override val dailyUploadLimitReachedStandardAlert = "⏳ استهلكت حد النشر اليومي (0/3). يرجى العودة غداً أو الترقية لباقة VIP لنشر حتى 10 فيديوهات يومياً."
    override val dailyUploadLimitReachedVipAlert = "⏳ استهلكت الحد اليومي لباقة VIP (0/10 منشورات). يرجى العودة غداً لنشر المزيد."
    override val upgradeToVipButton = "👑 الترقية لباقة VIP"
    override val actionPaidTask = "مهمة بمكافأة"
    override val paidTaskCta = "📩 نفذ المهمة وتواصل مع المعلن"
    override val paidTaskTitleLabel = "عنوان المهمة المطلوبة"
    override val paidTaskTitlePlaceholder = "مثال: حمّل التطبيق وسجل حساباً وأرسل إثباتاً"
    override val rewardValueLabel = "قيمة أو نوع المكافأة"
    override val rewardValuePlaceholder = "اكتب المكافأة بحرية (مثال: 100 جوهرة أو 20 درهم)"
    override val rewardTypeLabel = "تصنيف المكافأة"
    override val advertiserContactLabel = "وسيلة تواصل المعلن لاستلام المكافأة"
    override val advertiserContactPlaceholder = "تليجرام (@user)، واتساب (+212...)، إنستغرام، أو إيميل"
    override val paidTaskBadgeLabel = "💰 مهمة بمكافأة"
    override val advertiserContactFallbackCopied = "✓ تم نسخ وسيلة تواصل المعلن: %s"
    override val termsAndPrivacyLink = "الشروط والخصوصية / Terms & Privacy"
    override val termsAndPrivacyTitle = "الشروط والخصوصية"
    override val termsCreatorResponsibilityTitle = "1. مسؤولية الناشر عن المحتوى"
    override val termsCreatorResponsibilityBody = "يتحمل الناشر المسؤولية الكاملة عن دقة وأصالة الفيديوهات المرفوعة (بحد أقصى 30 ثانية) والالتزام بعدم نشر أي محتوى مخالف أو مضلل أو منتهك لحقوق الغير."
    override val termsExternalDisclaimerTitle = "2. إخلاء المسؤولية عن الروابط والمهام"
    override val termsExternalDisclaimerBody = "يعمل تطبيق SolveReels كمنصة عرض للحلول والعروض فقط. جميع عمليات الشراء عبر المتاجر الخارجية أو الاتفاقات المباشرة لتنفيذ المهام وتوزيع المكافآت تتم مباشرة بين المعلن والمستخدم على مسؤوليتهما الشخصية دون أدنى مسؤولية أو وساطة مالية من التطبيق."
    override val termsPackagesPolicyTitle = "3. سياسة شحن باقات النقرات"
    override val termsPackagesPolicyBody = "يحصل كل فيديو تسويقي على 25 نقرة حقيقية مجانية. عند استهلاك الحد المجاني يتوقف البانر تلقائياً حتى يتم شحن رصيد إضافي أو تفعيل باقة VIP عبر البريد الرسمي، ولا تُسترد الأرصدة المشحونة بعد تفعيلها."
    override val authWelcomeTitle = "SolveReels • حلول يومية في 30 ثانية"
    override val authWelcomeSubtitle = "سجّل الدخول بحسابك في Google لتصفح الحلول الحقيقية، حفظ المفضلة، ونشر فيديوهاتك مباشرة عبر السحابة."
    override val signInWithGoogleButton = "تسجيل الدخول عبر Google"
    override val loadingLiveFeedLabel = "جاري تحميل الفيديوهات المباشرة..."
    override val emptyLiveFeedMessage = "لا توجد فيديوهات منشورة حالياً. كن أول من ينشر حلاً عملياً!"
    override val postFirstReelLabel = "نشر أول حل"
    override val videoRequiredNotice = "يرجى اختيار مقطع فيديو (30 ثانية كحد أقصى) لرفعه عبر Cloudinary"
    override val uploadStepVideoLabel = "جاري ضغط ورفع الفيديو إلى Cloudinary..."
    override val uploadStepImageLabel = "جاري رفع صورة المنتج..."
    override val uploadStepSavingLabel = "جاري حفظ الفيديو في قاعدة البيانات..."
    override val cloudinaryUploadFailedFormat = "فشل رفع الملف عبر Cloudinary: %s"
    override val authModalTitle = "تسجيل الدخول للمتابعة"
    override val authModalSubtitle = "تصفح الفيديوهات والعروض متاح للجميع، وسجّل الدخول بحساب Google عند النشر أو التعليق أو الحفظ أو الإبلاغ."
    override val continueBrowsingGuestButton = "متابعة التصفح كزائر"
    override val editProfileButton = "✏️ تعديل الملف الشخصي"
    override val editProfileTitle = "تعديل الملف الشخصي"
    override val changeAvatarButton = "تغيير الصورة الشخصية"
    override val displayNameLabel = "الاسم المعروض"
    override val displayNamePlaceholder = "مثال: أحمد للحلول السريعة"
    override val usernameHandleLabel = "اسم المستخدم (@username)"
    override val usernameHandlePlaceholder = "مثال: @ahmed_hacks"
    override val saveProfileButton = "حفظ التعديلات"
    override val savingProfileProgressLabel = "جاري حفظ التعديلات وتحديث منشوراتك..."
    override val uploadingAvatarProgressLabel = "جاري رفع الصورة الشخصية إلى Cloudinary..."
    override val profileUpdatedSuccess = "✓ تم حفظ التعديلات وتحديث ملفك في جميع الفيديوهات والتعليقات"
    override val invalidProfileInputError = "يرجى إدخال الاسم المعروض واسم مستخدم لا يقل عن حرفين"
    override val onVideoTextLabel = "نص بارز على الفيديو (اختياري)"
    override val onVideoTextPlaceholder = "مثال: وداعاً لفوضى الأسلاك في 10 ثوانٍ!"
    override val onVideoTextHelper = "يظهر هذا النص بخلفية شفافة أنيقة فوق الفيديو لجذب المشاهدين"
    override val supportRequestSectionTitle = "تواصل مع الإدارة لطلب وسيلة الدفع أو إرسال الوصل"
    override val supportRequestSectionSubtitle = "اختر الباقة أعلاه ثم اكتب رسالتك أو أرفق صورة وصل الدفع، وسيصلك الرد أو التفعيل في الإشعارات."
    override val supportRequestMessagePlaceholder = "مثال: أرجو إرسال وسيلة الدفع المتاحة في دولتي، أو تأكيد تحويل الباقة..."
    override val attachReceiptPhotoButton = "📷 إرفاق صورة (وصل الدفع)"
    override val uploadingReceiptProgressLabel = "جاري رفع صورة الوصل إلى Cloudinary..."
    override val receiptAttachedBadge = "✓ تم رفع صورة الوصل بنجاح"
    override val removeReceiptButton = "حذف الصورة"
    override val submitSupportRequestButton = "إرسال الطلب للإدارة"
    override val submittingRequestProgressLabel = "جاري إرسال الطلب للإدارة..."
    override val supportRequestSentSuccess = "✅ تم إرسال طلبك للإدارة بنجاح! سيصلك الرد أو التفعيل في إشعاراتك."
    override val supportRequestValidationError = "يرجى كتابة رسالة للإدارة أو إرفاق صورة وصل الدفع"
    override val secondaryGmailOptionLabel = "خيار إضافي: التواصل عبر البريد الإلكتروني (Gmail)"
    override val adminTabTopupRequestsFormat = "📩 طلبات الشحن (%d)"
    override val adminNoSupportRequests = "✅ لا توجد طلبات شحن أو رسائل حالياً"
    override val adminCustomCreditsPlaceholder = "رصيد مخصص"
    override val adminApplyCustomCreditsButton = "شحن"
    override val adminSendTextReplyButton = "💬 إرسال رد نصي للناشر"
    override val adminReplyPlaceholder = "اكتب رداً للناشر (مثلاً: رقم حساب CIH أو PayPal)..."
    override val adminSendReplyConfirmButton = "إرسال لإشعارات الناشر"
    override val adminReplySentNotice = "✓ تم إرسال الرد النصي إلى إشعارات الناشر"
    override val adminLatestReplyLabel = "آخر رد مرسل:"
    override val supportStatusPending = "⏳ قيد الانتظار"
    override val supportStatusReplied = "💬 تم الرد"
    override val supportStatusFulfilled = "✅ تم التفعيل"
    override val receiptImagePreviewTitle = "معاينة صورة الوصل"
    override val adminTabAdminsFormat = "👮 إدارة المشرفين (%d)"
    override val adminAdminsSectionTitle = "👮 إدارة المشرفين والمدراء"
    override val adminSearchUsersPlaceholder = "ابحث بالبريد الإلكتروني أو @اسم المستخدم..."
    override val adminActiveAdminsHeader = "المشرفون النشطون حالياً"
    override val adminAllMembersHeader = "أعضاء التطبيق"
    override val adminSuperAdminBadge = "👑 المدير العام (دائم)"
    override val adminSubAdminBadge = "👮 مشرف نشط"
    override val adminMakeAdminButton = "✅ ترقية إلى مشرف (Make Admin)"
    override val adminRevokeAdminButton = "⛔ إيقاف صلاحية المشرف (Revoke Admin)"
    override val adminPromotedNoticeFormat = "✅ تم ترقية %s إلى مشرف بنجاح"
    override val adminRevokedNoticeFormat = "⛔ تم إيقاف صلاحية المشرف لـ %s"
    override val adminNoMembersMatch = "لا يوجد أعضاء مطابقون للبحث"
    override val viewsEarningsCardTitle = "💰 أرباح المشاهدات"
    override val totalViewsStatLabel = "إجمالي المشاهدات"
    override val currentBalanceStatLabel = "الرصيد القابل للسحب"
    override val ratePer1000HintFormat = "سعر الألف مشاهدة: $%.2f"
    override val withdrawEarningsButton = "سحب الأرباح (Withdraw)"
    override val withdrawMinimumHint = "الحد الأدنى للسحب $1.000"
    override val myWithdrawalsHeader = "سجل طلبات السحب"
    override val withdrawalStatusPending = "⏳ قيد المراجعة"
    override val withdrawalStatusPaid = "✅ تم الدفع"
    override val viewPaymentProofButton = "عرض وصل التحويل"
    override val withdrawModalTitle = "سحب أرباح المشاهدات"
    override val withdrawAvailableLabelFormat = "الرصيد المتاح للسحب: %s"
    override val withdrawAmountLabel = "المبلغ المطلوب سحبه ($)"
    override val withdrawAmountHint = "الحد الأدنى $1.00"
    override val withdrawMethodTitle = "اختر طريقة الدفع"
    override val withdrawFullNameLabel = "الاسم الكامل (كما في الحساب البنكي / الهوية)"
    override val withdrawMoroccoAccountLabel = "رقم الحساب البنكي (CIH RIB) أو الهاتف (Cash Plus)"
    override val withdrawGlobalWalletLabel = "عنوان محفظة USDT (TRC20) أو معرف Binance Pay"
    override val attachAccountQrButton = "📷 إرفاق صورة (QR Code أو بيانات الحساب)"
    override val uploadingAttachmentLabel = "جاري رفع الصورة إلى Cloudinary..."
    override val attachmentReadyBadge = "تم إرفاق الصورة ✓"
    override val removeAttachmentButton = "إزالة"
    override val submitWithdrawButton = "إرسال طلب السحب"
    override val submittingWithdrawLabel = "جاري إرسال الطلب..."
    override val withdrawValidationAmountError = "أدخل مبلغاً بين $1.00 ورصيدك المتاح"
    override val withdrawValidationFieldsError = "يرجى إدخال جميع بيانات الدفع المطلوبة"
    override val withdrawRequestSuccessNotice = "✅ تم إرسال طلب السحب بنجاح وخصم المبلغ من رصيدك"
    override val adminTabWithdrawalsFormat = "💸 طلبات السحب (%d)"
    override val adminSearchWithdrawalPlaceholder = "ابحث باسم المستخدم أو بيانات الدفع..."
    override val adminViewsRateTitle = "⚙️ سعر كل 1,000 مشاهدة ($)"
    override val adminViewsRateSaveButton = "حفظ السعر"
    override val adminViewsRateSavedNotice = "✅ تم تحديث سعر الـ 1,000 مشاهدة بنجاح"
    override val adminViewsRateInvalidError = "أدخل سعراً صحيحاً بين $0.00 و $100.00"
    override val adminNoWithdrawalsMessage = "✅ لا توجد طلبات سحب حالياً"
    override val adminConfirmPayoutButton = "✅ تأكيد الدفع"
    override val adminAttachTransferProofButton = "📷 إرفاق صورة وصل التحويل (اختياري)"
    override val adminPayoutConfirmedNotice = "✅ تم تأكيد الدفع وإرسال إشعار فوري للناشر"
    override val adminAccountAttachmentLabel = "صورة QR / بيانات الحساب"
    override val adminTransferProofLabel = "صورة وصل التحويل"
    override val adminCopyDetailsButton = "نسخ البيانات"
    override val shareAppIconDesc = "مشاركة التطبيق"
    override val shareAppButtonLabel = "📲 شارك التطبيق مع أصدقائك"
    override val shareAppChooserTitle = "مشاركة تطبيق SolveReels"
    override val shareAppMessageTemplate = "🚀 جرّب تطبيق SolveReels! فيديوهات حلول يومية سريعة في 30 ثانية، عروض مميزة، وإمكانية الربح من المشاهدات.\n\n📥 حمّل التطبيق الآن من MediaFire:\n%s"
    override val appLinkCopiedToast = "✅ تم نسخ رابط التطبيق!"
    override val cpaOfferDetectedMessage = "✅ تم التعرف على رابط عرض CPA موثق!"
    override val verifiedCpaBadgeLabel = "🎁 عرض مكافأة موثق • إكمال خطوة واحدة"
    override val verifiedCpaOfferBadge = "🎁 عرض مكافأة موثق"
    override val verifiedAppBadge = "📱 تطبيق رسمي موثق"
    override val verifiedSiteBadge = "✓ موقع موثق"
    override val autoVerifiedLinkSuccessFormat = "✅ تم توثيق الرابط تلقائياً: %s"
    override val unverifiedExternalLinkNotice = "🔗 رابط خارجي غير موثق (يمكنك طلب التوثيق من الإدارة)"
    override val invalidHttpsProtocolError = "⛔ يجب أن يبدأ الرابط بـ https:// فقط لحماية المستخدمين"
    override val adminTabDomainsFormat = "🛡️ النطاقات (%d)"
    override val adminDomainsTitle = "محرك النطاقات الموثوقة (Auto-Verification)"
    override val adminDomainsSubtitle = "أضف أي نطاق جديد ليحصل تلقائياً على شارة التوثيق المناسبة عند النشر في التطبيق."
    override val adminDomainInputPlaceholder = "مثال: mybrand.com أو https://shop.com"
    override val adminDomainAddButton = "إضافة النطاق"
    override val adminDomainInvalidError = "أدخل نطاقاً صحيحاً مثل example.com"
    override val adminDomainAddedNoticeFormat = "✅ تمت إضافة النطاق %s لقائمة التوثيق"
    override val adminDomainRemovedNotice = "تم حذف النطاق من القائمة المخصصة"
    override val adminDomainCustomListTitle = "النطاقات المضافة من الإدارة"
    override val adminDomainBuiltInListTitle = "النطاقات الأساسية المدمجة"
    override val adminDomainEmptyCustomMessage = "لا توجد نطاقات مخصصة مضافة بعد."
    override val guidesTabLabel = "📰 شروحات"
    override val reelsTabLabel = "Reels"
    override val postTypeChooserTitle = "ماذا تريد أن تنشر اليوم؟"
    override val postTypeChooserSubtitle = "اختر بين فيديو حل قصير أو مقال شرح مفصل قابل للأرشفة في محركات البحث."
    override val postTypeReelTitle = "🎬 فيديو قصير (Reel)"
    override val postTypeReelSubtitle = "مقطع سريع 30 ثانية أو أقل مع بانر تسويقي ذكي"
    override val postTypeGuideTitle = "📰 مقال شرح (Guide)"
    override val postTypeGuideSubtitle = "شرح تفصيلي بالصور والخطوات مع بانر مزدوج في الوسط والنهاية"
    override val createGuideTitle = "نشر مقال شرح جديد (SEO Guide)"
    override val guideCoverImageLabel = "صورة المقال البارزة *"
    override val guideCoverPickPrompt = "اضغط لاختيار صورة غلاف واضحة للمقال"
    override val guideCoverRequiredError = "يرجى اختيار صورة غلاف للمقال"
    override val guideTitleLabel = "عنوان الشرح (SEO Title) *"
    override val guideTitlePlaceholder = "مثال: شرح استخدام CashApp والحصول على مكافأة"
    override val guideBodyLabel = "شرح مفصل والخطوات *"
    override val guideBodyPlaceholder = "اكتب الخطوات في فقرات واضحة ومنسقة ليظهر الشرح بأفضل شكل للقارئ ولمحركات البحث..."
    override val guideBodyHelper = "افصل بين كل فقرة وأخرى بسطر فارغ ليتم عرض البانر التسويقي تلقائياً في وسط المقال ونهايته"
    override val guideValidationError = "أدخل عنواناً (3 أحرف على الأقل) وشرحاً مفصلاً (10 أحرف على الأقل)"
    override val guidePublishButton = "نشر مقال الشرح الآن"
    override val guideUploadingCoverLabel = "جاري رفع صورة المقال إلى Cloudinary..."
    override val guideSavingLabel = "جاري حفظ المقال وإعداد بيانات SEO..."
    override val guidePublishedSuccess = "✅ تم نشر مقال الشرح بنجاح!"
    override val guideBannerSectionTitle = "إضافة بانر تسويقي ذكي للمقال؟ (اختياري)"
    override val guideBannerMidBadge = "عرض مرتبط بالشرح"
    override val guideBannerEndBadge = "خلاصة العرض / الرابط الرسمي"
    override val guideReadButton = "اقرأ الشرح"
    override val guideShareButton = "مشاركة المقال"
    override val guideShareChooserTitle = "مشاركة مقال الشرح"
    override val guideShareMessageTemplate = "%s\n\nاقرأ الشرح الكامل على SolveReels:\n%s"
    override val guideSeoPreviewLabel = "معاينة SEO والرابط الدائم"
    override val guidesEmptyTitle = "لا توجد شروحات مطابقة حالياً"
    override val guidesEmptyBody = "كن أول من يكتب شرحاً مفصلاً ومفيداً لمستخدمي SolveReels."
    override val guidesPostFirstButton = "نشر أول مقال شرح"
    override val searchTabGuides = "شروحات"
    override val searchEmptyGuides = "لا توجد مقالات شرح مطابقة للبحث"
    override val guideDeleteConfirmNotice = "تم حذف المقال"
    override val legalPrivacyLink = "سياسة الخصوصية"
    override val legalTermsLink = "شروط الاستخدام"
    override val legalDisclaimerLink = "إخلاء المسؤولية والتسويق بالعمولة"
    override val legalOfficialEmailLabel = "البريد الرسمي للتواصل والدعم:"
    override val legalPlatformSubtitle = "منصة SolveReels • الوثائق والسياسات الرسمية"
    override val legalPrivacyTitle = "سياسة الخصوصية"
    override val legalPrivacyIntro = "تحترم منصة SolveReels خصوصيتك وتلتزم بحماية بياناتك الشخصية عند تصفح الفيديوهات القصيرة ومقالات الشرح."
    override val legalPrivacyCookiesTitle = "1. ملفات تعريف الارتباط والإعلانات (مثل Monetag)"
    override val legalPrivacyCookiesBody = "قد تستخدم المنصة ومزودو الإعلانات الخارجيون (مثل Monetag وشركاء الإعلانات المعتمدين) ملفات تعريف الارتباط (Cookies) أو تقنيات القياس المجهولة لعرض إعلانات ملائمة وتحسين أداء التطبيق."
    override val legalPrivacyDataTitle = "2. البيانات التي نعالجها"
    override val legalPrivacyDataBody = "عند تسجيل الدخول عبر Google نحفظ فقط الاسم والمعرف والصورة الشخصية وسجل المحفوظات والمنشورات لتشغيل ميزات الحساب ومزامنتها عبر السحابة. التصفح كزائر متاح دون إنشاء حساب."
    override val legalPrivacyRightsTitle = "3. حقوقك والتواصل معنا"
    override val legalPrivacyRightsBody = "يمكنك طلب تعديل بياناتك أو حذف حسابك أو الاستفسار عن سياسة الخصوصية في أي وقت عبر البريد الرسمي: ham.loumani@gmail.com."
    override val legalTermsTitle = "شروط الاستخدام"
    override val legalTermsProhibitedTitle = "1. منع المحتوى الوهمي أو المضلل أو المخالف"
    override val legalTermsProhibitedBody = "يُحظر تماماً نشر أي محتوى وهمي أو مضلل أو احتيالي أو ينتهك القوانين أو حقوق الملكية الفكرية، أو استخدام روابط ضارة أو خادعة."
    override val legalTermsModerationTitle = "2. الإشراف وحماية المجتمع"
    override val legalTermsModerationBody = "تحتفظ إدارة SolveReels بالحق في مراجعة أو إخفاء أو حذف أي فيديو أو مقال شرح أو تعليق مخالف، وإيقاف الحسابات التي تسيء استخدام المنصة أو تتكرر عليها البلاغات."
    override val legalTermsCreatorsTitle = "3. مسؤولية الناشرين وباقات النقرات"
    override val legalTermsCreatorsBody = "يتحمل كل ناشر المسؤولية الكاملة عن دقة الشروحات والروابط والمنتجات التي ينشرها. يحصل كل بانر على 25 نقرة مجانية حقيقية، وبعدها يتوقف البانر تلقائياً حتى شحن رصيد إضافي أو تفعيل VIP."
    override val legalDisclaimerTitle = "إخلاء المسؤولية والتسويق بالعمولة"
    override val legalDisclaimerAffiliateTitle = "1. روابط التسويق بالعمولة والعروض (Affiliate / CPA)"
    override val legalDisclaimerAffiliateBody = "قد تحتوي بعض الفيديوهات ومقالات الشرح داخل SolveReels على روابط تسويق بالعمولة أو عروض مكافآت (CPA / Affiliate Links) ينشرها صناع محتوى مستقلون مقابل عمولة دون تكلفة إضافية على المستخدم."
    override val legalDisclaimerThirdPartyTitle = "2. عدم مسؤولية المنصة عن المواقع الخارجية"
    override val legalDisclaimerThirdPartyBody = "منصة SolveReels وسيط تقني للاكتشاف فقط، وليست مسؤولة عن محتوى المواقع الخارجية أو جودة المنتجات أو سياسات الدفع أو المكافآت التي تتم خارج المنصة."
    override val legalDisclaimerAdsTitle = "3. الإعلانات الخارجية والتواصل الرسمي"
    override val legalDisclaimerAdsBody = "تظهر بعض الإعلانات المقدمة من أطراف ثالثة (مثل Monetag) لدعم استمرارية المنصة. لأي بلاغ أو استفسار قانوني يرجى مراسلتنا عبر ham.loumani@gmail.com."
    override val promoCodeLabel = "🎟️ كود الخصم أو رمز العرض (اختياري / Promo Code)"
    override val promoCodePlaceholder = "مثال: SAVE30"
    override val promoCodeBoxTitle = "🎟️ كود الخصم"
    override val promoCodeCopyButton = "📋 نسخ"
    override val promoCodeCopiedToast = "✅ تم النسخ"
    override val chatWithAdminButton = "💬 محادثة الإدارة"
    override val adminChatHeaderTitle = "💬 محادثة الإدارة"
    override val adminChatHeaderSubtitle = "تواصل مباشر وسري مع فريق SolveReels فقط"
    override val adminChatReplyHeaderTitle = "رد الإدارة المباشر"
    override val adminChatInputPlaceholder = "اكتب رسالتك هنا..."
    override val adminChatAttachPhotoButton = "📷 إرفاق صورة"
    override val adminChatUploadingImageLabel = "جارٍ رفع الصورة إلى Cloudinary..."
    override val adminChatSendButton = "إرسال"
    override val adminChatEmptyUserTitle = "ابدأ محادثة مباشرة مع الإدارة"
    override val adminChatEmptyUserBody = "يمكنك إرسال استفسارك أو إرفاق صور الوصولات وسيرد عليك المدير أو أحد المشرفين هنا مباشرة."
    override val adminChatEmptyAdminBody = "لا توجد رسائل بعد. أرسل رسالة نصية أو صورة (مثل وصل التحويل) لبدء المحادثة."
    override val adminChatRoleBadgeAdmin = "الإدارة"
    override val adminChatRoleBadgeYou = "أنت"
    override val adminChatPhotoOnlyPreview = "📷 صورة مرفقة"
    override val adminChatImageAttachedLabel = "✅ صورة جاهزة للإرسال"
    override val adminChatSendFailedError = "تعذّر إرسال الرسالة. حاول مجدداً."
    override val adminChatMessageRequiredError = "اكتب رسالة أو أرفق صورة قبل الإرسال."
    override val adminTabChatsFormat = "💬 رسائل الأعضاء (%d)"
    override val adminSearchChatMemberPlaceholder = "ابحث باسم المستخدم (@username) لبدء محادثة..."
    override val adminChatsEmptyInbox = "لا توجد محادثات نشطة بعد."
    override val adminChatsStartNewSection = "بدء محادثة مع عضو"
    override val adminChatsActiveSection = "المحادثات الأخيرة"
    override val adminChatsStartButton = "مراسلة"
    override val shareProfileButtonLabel = "🔗 مشاركة الملف الشخصي"
    override val shareProfileMessageTemplate = "شاهد جميع فيديوهات ومنشورات ومنتجات %s على تطبيق SolveReels:\n%s"
    override val shareProfileChooserTitle = "مشاركة الملف الشخصي"
    override val shareProfileCopiedToast = "✅ تم نسخ رابط الملف الشخصي!"
    override val profileGuidesSectionTitle = "📰 المقالات والشروحات"
    override val followButtonLabel = "+ متابعة"
    override val followingButtonLabel = "✓ متابَع"
    override val followersStatLabel = "المتابعون"
    override val feedTabForYou = "🔥 الرائج"
    override val feedTabFollowing = "👥 أتابعهم"
    override val followingEmptySignInTitle = "سجّل الدخول لمتابعة الناشرين المفضلين لديك"
    override val followingEmptyNoneTitle = "أنت لا تتابع أحداً بعد. اضغط «+ متابعة» على أي فيديو!"
    override val followingExploreButton = "🔥 تصفح الرائج"
    override val followedToastFormat = "✓ تمت متابعة %s"
    override val unfollowedToastFormat = "تم إلغاء متابعة %s"
    override val followActionFailedToast = "تعذّر تحديث المتابعة. حاول مجدداً."
    override val postOptionsMenuDesc = "خيارات المنشور"
    override val editPostMenuLabel = "✏️ تعديل"
    override val deletePostMenuLabel = "🗑️ حذف"
    override val editReelModalTitle = "✏️ تعديل الفيديو والبانر"
    override val editGuideModalTitle = "✏️ تعديل المقال والبانر"
    override val editPostTitleLabel = "العنوان"
    override val editReelOnVideoTextLabel = "النص البارز على الفيديو (اختياري)"
    override val editGuideBodyLabel = "نص المقال والشرح"
    override val editPostBannerSectionTitle = "بيانات البانر التسويقي"
    override val editPostAddBannerToggle = "إضافة بانر تسويقي"
    override val editPostPreservedClicksFormat = "🔒 يتم الاحتفاظ بعداد النقرات المستهلكة تلقائياً (%d نقرة)"
    override val editPostSaveButton = "💾 حفظ التعديلات"
    override val editPostSavingLabel = "جارٍ الحفظ..."
    override val editPostSavedToast = "✅ تم حفظ التعديلات بنجاح!"
    override val editPostFailedToast = "تعذّر حفظ التعديلات. حاول مجدداً."
    override val editPostInvalidTitleError = "يرجى إدخال عنوان صالح (3 أحرف على الأقل)."
    override val editPostInvalidGuideBodyError = "يرجى كتابة نص شرح لا يقل عن 10 أحرف."
    override val editPostInvalidBannerUrlError = "يرجى إدخال رابط HTTPS صحيح للبانر."
    override val deletePostConfirmTitle = "تأكيد حذف المنشور"
    override val deletePostConfirmBody = "هل أنت متأكد من حذف هذا المنشور؟"
    override val deletePostConfirmButton = "🗑️ حذف"
    override val deletePostCancelButton = "إلغاء"
    override val deletePostSuccessToast = "✅ تم حذف المنشور بنجاح."
    override val deletePostFailedToast = "تعذّر حذف المنشور. حاول مجدداً."
    override val editPostCategoryLabel = "التصنيف"
    override val viewsCountFormat = "%s مشاهدة"
    override val viewsLabelDesc = "المشاهدات"
}

private object EnglishStrings : AppStrings {
    override val appTitle = "SolveReels"
    override val switchLangLabel = "AR"
    override val selectCountryTitle = "Country Targeting"
    override val searchCountryPlaceholder = "Search country or currency..."
    override val noCountriesFound = "No matching country"
    override val allGlobalLabel = "All / Global"
    override val verifiedStoreBadge = "🛍️ Verified Store"
    override val externalLinkBadge = "External Link ↗"
    override val bannerVerifiedShort = "Verified ✓"
    override val bannerExternalShort = "External ↗"
    override val bannerExternalStoreLabel = "External link"
    override val bannerClicksFormat = "🔥 %d clicks"
    override val freeLabel = "Free"
    override val realClicksFormat = "🔥 %d real clicks"
    override val clickCountedNotice = "✓ Your real click was counted"
    override val orderNowCta = "Order Product Now"
    override val registerNowCta = "Register Now"
    override val downloadAppCta = "Download App"
    override val affiliateDisclaimer = "The creator may earn a commission from attached links at no extra cost to you"
    override val tapToViewOffer = "Tap to view tool & link"
    override val shareChooserTitle = "Share Life-Hack Reel"
    override val shareMessageTemplate = "Check out this quick everyday fix on SolveReels: %s"
    override val guestBadge = "Guest Mode"
    override val createPostButton = "Post Fix"
    override val noVideosForCountry = "No country-specific reels found yet"
    override val showAllCountries = "Show Global Feed"
    override val pausedLabel = "Paused"
    override val inAppBrowserLoading = "Opening link securely..."
    override val openExternalBrowser = "Open in External Browser"
    override val secureConnection = "Verified & Secure Store"
    override val externalConnection = "External Destination"
    override val simulatedDestinationTitle = "In-App Offer Preview"
    override val simulatedDestinationBody = "Destination opened inside the built-in browser and counted +1 unique real click for your session."
    override val closeLabel = "Close"
    override val loginTitle = "Quick Creator Sign-In"
    override val loginSubtitle = "Browsing is open to everyone as a guest. Sign in within seconds to publish your own 30s solution."
    override val handlePlaceholder = "Creator handle (e.g. @ahmed_hacks)"
    override val continueAsCreator = "Sign In & Create Post"
    override val quickDemoLogin = "1-Tap Demo Login (@tariq_solves)"
    override val createPostTitle = "Publish New Solution Reel"
    override val videoUploadBanner = "💡 Upload a video solving a daily problem in 30 seconds or less"
    override val pickVideoFromGallery = "Pick Video from Device"
    override val orSimulateClip = "Or test duration validation:"
    override val simValidClip = "18s Valid Clip ✓"
    override val simTooLongClip = "45s Clip ✕"
    override val durationTooLongError = "Video exceeds the 30-second limit. Please pick a shorter clip."
    override val durationValidFormat = "✓ Valid clip (%ds / 30s max)"
    override val cloudinaryNotice = "☁️ Video is automatically compressed & stored via Cloudinary"
    override val titleLabel = "Video Caption / Solution Description *"
    override val titlePlaceholder = "e.g. Fix tangled desk cables smartly in 10 seconds"
    override val tagLabel = "Problem Category"
    override val tagPlaceholder = "e.g. Tech Fix"
    override val targetCountryLabel = "Target Country"
    override val addAffiliateToggle = "Add Affiliate Banner? (Optional)"
    override val actionTypeLabel = "Action Type"
    override val actionBuy = "Buy"
    override val actionRegister = "Register"
    override val actionDownload = "Download"
    override val productImageLabel = "Product or Offer Image"
    override val uploadProductImagePrompt = "Tap to upload product image"
    override val orPasteImageUrl = "Or paste Image URL"
    override val productImageUrlPlaceholder = "https://example.com/product.jpg"
    override val removeProductImage = "Remove image"
    override val productNameLabel = "Product / Offer Name"
    override val productNamePlaceholder = "e.g. Magnetic Cable Organizer"
    override val productPriceLabel = "Price (%s)"
    override val affiliateUrlLabel = "Affiliate URL"
    override val affiliateUrlPlaceholder = "https://amazon.com/dp/..."
    override val liveUrlCheckLabel = "Live Link Check:"
    override val amazonGeoRedirectHint = "💡 Visitors will be automatically redirected to their local Amazon store."
    override val publishButton = "Publish Reel Now"
    override val uploadingCloudinary = "Compressing & uploading via Cloudinary..."
    override val publishedSuccess = "Reel published to feed!"
    override val signOutLabel = "Sign Out"
    override val signedInAs = "Signed in as %s"
    override val likesLabel = "Like"
    override val commentsLabel = "Comments"
    override val shareLabel = "Share"
    override val muteToggleLabel = "Toggle audio mute"
    override val commentsSheetTitle = "Comments"
    override val sortNewest = "Newest"
    override val sortTop = "Top"
    override val writeCommentPlaceholder = "Add a helpful comment..."
    override val sendCommentLabel = "Send"
    override val loginToCommentPrompt = "Sign in to join the conversation and post a comment"
    override val signInToCommentButton = "Sign In to Comment"
    override val commentLinkBlockedError = "⚠️ Links are not allowed in comments to protect creators."
    override val commentProfanityBlockedError = "⚠️ Please keep comments respectful and helpful."
    override val justNowLabel = "Just now"
    override val noCommentsYet = "No comments yet. Be the first to comment!"
    override val saveLabel = "Save"
    override val savedShortLabel = "Saved"
    override val savedToastAdded = "Saved to your bookmarks"
    override val savedToastRemoved = "Removed from Saved"
    override val profileTitle = "Profile"
    override val savedTabLabel = "Saved"
    override val myReelsTabLabel = "My Reels"
    override val noSavedReelsTitle = "No saved reels yet"
    override val noSavedReelsBody = "Tap the 🔖 Save icon on any reel to revisit the solution and offer later."
    override val noMyReelsTitle = "No published reels yet"
    override val noMyReelsBody = "Share your first 30-second everyday life-hack reel."
    override val browseReelsButton = "Browse Reels"
    override val removeSavedLabel = "Remove bookmark"
    override val signInFromProfileButton = "Sign In"
    override val resetFiltersLabel = "Show All Reels"
    override val noVideosForFilter = "No reels match this category or country yet"
    override val urgencyTrendingBadge = "⚡ Trending now • High demand in your country"
    override val searchButtonLabel = "Search"
    override val searchInputPlaceholder = "Search reels, products, tags, or @handle..."
    override val searchTabVideos = "Videos / Products"
    override val searchTabCreators = "Users / Creators"
    override val searchEmptyVideos = "No matching reels or products found"
    override val searchEmptyCreators = "No matching creators found"
    override val creatorReelsCountFormat = "%d reels"
    override val viewCreatorProfileButton = "View Profile"
    override val freeQuotaExhaustedAlert = "🔴 Free quota ended (25/25 clicks) - Banner paused"
    override val freeQuotaProgressFormat = "Free quota: %d / %d clicks"
    override val topUpCreditsButton = "Top Up Click Credits"
    override val creatorBalanceVipLabel = "👑 VIP Active (Unlimited Clicks)"
    override val creatorBalanceClicksFormat = "⚡ Paid Click Balance: %d clicks"
    override val packagesModalTitle = "Click Credit Packages"
    override val packagesModalSubtitle = "Choose a package to keep your affiliate banners active and earning"
    override val popularPackBadge = "Most Popular"
    override val sendReceiptViaGmailButton = "✉️ Send Payment Receipt via Gmail"
    override val gmailFallbackNotice = "Could not open email app; copy the email address and send your receipt manually"
    override val transferDetailsSectionTitle = "Transfer & Payment Details"
    override val transferDetailsSectionSubtitle = "Transfer the package amount to one of the accounts below, then send your receipt via Gmail:"
    override val officialSupportEmailLabel = "Official Activation Email (Gmail)"
    override val copyLabel = "Copy"
    override val copiedToastFormat = "✓ Copied %s"
    override val notificationsTitle = "Notifications"
    override val noNotificationsYet = "No activation or top-up notifications yet"
    override val notificationsSignInPrompt = "Sign in as a creator to receive package activation notifications"
    override val markAllReadButton = "Mark all read"
    override val adminModeToggleLabel = "Admin Mode (Demo)"
    override val adminModeActiveBadge = "🛡️ Admin Mode Active"
    override val adminShieldLabel = "Admin Tools"
    override val adminQuickControlsTitle = "Admin Quick Controls"
    override val adminBannerDisableAction = "Pause Affiliate Banner Now"
    override val adminBannerEnableAction = "Enable Affiliate Banner"
    override val adminGrantVerifiedAction = "Grant \"Verified Store ✓\" Manually"
    override val adminRevokeVerifiedAction = "Revoke Manual Verification"
    override val adminPinVideoAction = "Pin to Top (Featured)"
    override val adminUnpinVideoAction = "Unpin Video"
    override val adminDeleteVideoAction = "Delete / Ban Video Permanently"
    override val adminBanCreatorAction = "Ban Creator from Future Publishing"
    override val adminOpenCreditsPanelAction = "Open User Credits Panel ⚡"
    override val adminCreditsPanelTitle = "Admin Quick Credits Panel"
    override val adminSearchCreatorPlaceholder = "Search creator @handle..."
    override val adminAdd200Button = "+200 Clicks"
    override val adminAdd1000Button = "+1000 Clicks"
    override val adminActivateVipButton = "Activate VIP"
    override val adminUnbanCreatorButton = "Unban"
    override val creatorBannedBadge = "🚫 Publishing Banned"
    override val creatorBannedPublishError = "🚫 This account is currently banned from publishing"
    override val pinnedBadgeLabel = "📌 Pinned"
    override val bannerPausedByAdminNotice = "🛡️ Banner paused by Admin"
    override val adminActionDoneNotice = "✓ Admin action applied"
    override val adminPinDialogTitle = "Admin Secret Access"
    override val adminPinDialogSubtitle = "Enter the admin PIN to unlock moderation tools"
    override val adminPinPlaceholder = "Secret PIN"
    override val adminPinUnlockButton = "Unlock Admin Mode"
    override val adminPinWrongError = "Incorrect secret PIN"
    override val exitAdminModeButton = "Exit Admin Mode"
    override val adminModeExitedNotice = "Exited Admin Mode"
    override val adminTabLimitReachedFormat = "⚠️ Limit Reached (25 Clicks) (%d)"
    override val adminTabCreatorsFormat = "Creator Credits (%d)"
    override val adminNoExhaustedVideos = "✅ No reels have reached the 25-click free limit right now"
    override val adminRechargeReactivateButton = "Recharge & Reactivate Banner"
    override val adminBannerReactivatedNotice = "✓ Credits topped up and banner reactivated"
    override val reportShortLabel = "Report"
    override val reportModalTitle = "Report Video"
    override val reportModalSubtitle = "Select a reason to help us keep SolveReels helpful and safe:"
    override val submitReportButton = "Submit Report"
    override val reportThankYouNotice = "✅ Thank you, your report has been received and will be reviewed immediately."
    override val reportAlreadySubmittedNotice = "✓ You have already reported this video and it is being reviewed."
    override val adminTabReportsFormat = "🚩 Reports (%d)"
    override val adminNoReportsMessage = "✅ No active video reports right now"
    override val adminAutoHiddenReviewBadge = "⚠️ Auto-Hidden • Under Review (5+ reports)"
    override val adminReportsCountFormat = "🚩 %d reports"
    override val adminReportDeleteVideoButton = "🗑️ Delete Video"
    override val adminReportBanUserButton = "⛔ Ban User & Delete"
    override val adminReportDismissRestoreButton = "✅ Dismiss & Restore"
    override val adminReportRestoredNotice = "✓ Report dismissed and video restored to feed"
    override val adminReportBannedDeletedNotice = "✓ Video deleted and creator banned"
    override val dailyUploadRemainingFormat = "Remaining today: %d/%d posts"
    override val dailyUploadUnlimitedAdminLabel = "🛡️ Admin Mode: Unlimited posts"
    override val dailyUploadLimitReachedStandardAlert = "⏳ Daily upload limit reached (0/3). Come back tomorrow or upgrade to VIP to post up to 10 reels daily."
    override val dailyUploadLimitReachedVipAlert = "⏳ VIP daily upload limit reached (0/10 posts). Please come back tomorrow to share more."
    override val upgradeToVipButton = "👑 Upgrade to VIP"
    override val actionPaidTask = "Paid Task"
    override val paidTaskCta = "📩 Complete Task & Contact Advertiser"
    override val paidTaskTitleLabel = "Task Description"
    override val paidTaskTitlePlaceholder = "e.g. Install app, sign up, and send screenshot"
    override val rewardValueLabel = "Reward Value or Description"
    override val rewardValuePlaceholder = "Write any reward freely (e.g. 100 Diamonds or $5)"
    override val rewardTypeLabel = "Reward Category"
    override val advertiserContactLabel = "Advertiser Contact to Claim Reward"
    override val advertiserContactPlaceholder = "Telegram (@user), WhatsApp (+212...), Instagram, or Email"
    override val paidTaskBadgeLabel = "💰 Paid Task"
    override val advertiserContactFallbackCopied = "✓ Advertiser contact copied: %s"
    override val termsAndPrivacyLink = "الشروط والخصوصية / Terms & Privacy"
    override val termsAndPrivacyTitle = "Terms & Privacy"
    override val termsCreatorResponsibilityTitle = "1. Creator Content Responsibility"
    override val termsCreatorResponsibilityBody = "Creators are solely responsible for the accuracy, originality, and legality of their 30-second solution reels and any attached links, product claims, or task offers."
    override val termsExternalDisclaimerTitle = "2. External Links & Direct Tasks Disclaimer"
    override val termsExternalDisclaimerBody = "SolveReels is a discovery platform only. Purchases on external stores and direct agreements or reward payouts between advertisers and users for Paid Tasks occur strictly between those parties without platform guarantee or financial custody."
    override val termsPackagesPolicyTitle = "3. Click Credit Packages Policy"
    override val termsPackagesPolicyBody = "Each promotional reel includes 25 free real clicks. Once exhausted, the banner pauses automatically until additional click credits or VIP status are activated via official support email. Activated credit packages are non-refundable."
    override val authWelcomeTitle = "SolveReels • Daily Fixes in 30 Seconds"
    override val authWelcomeSubtitle = "Sign in with your Google account to watch real community reels, bookmark favorites, and publish videos directly to the cloud."
    override val signInWithGoogleButton = "Sign in with Google"
    override val loadingLiveFeedLabel = "Loading live reels..."
    override val emptyLiveFeedMessage = "No reels have been published yet. Be the first to share a solution!"
    override val postFirstReelLabel = "Post First Solution"
    override val videoRequiredNotice = "Please pick a video clip (30 seconds max) to upload to Cloudinary"
    override val uploadStepVideoLabel = "Compressing & uploading video to Cloudinary..."
    override val uploadStepImageLabel = "Uploading product image..."
    override val uploadStepSavingLabel = "Saving reel to Firestore..."
    override val cloudinaryUploadFailedFormat = "Cloudinary upload failed: %s"
    override val authModalTitle = "Sign in to continue"
    override val authModalSubtitle = "Watching reels and shopping offers are open to everyone. Sign in with Google to publish, comment, bookmark, report, or manage your profile."
    override val continueBrowsingGuestButton = "Continue browsing as Guest"
    override val editProfileButton = "✏️ Edit Profile"
    override val editProfileTitle = "Edit Profile"
    override val changeAvatarButton = "Change Profile Photo"
    override val displayNameLabel = "Display Name"
    override val displayNamePlaceholder = "e.g. Ahmed Hacks"
    override val usernameHandleLabel = "Username (@username)"
    override val usernameHandlePlaceholder = "e.g. @ahmed_hacks"
    override val saveProfileButton = "Save Changes"
    override val savingProfileProgressLabel = "Saving profile & syncing reels..."
    override val uploadingAvatarProgressLabel = "Uploading profile photo to Cloudinary..."
    override val profileUpdatedSuccess = "✓ Profile updated across all your reels & comments"
    override val invalidProfileInputError = "Please enter a display name and a username (at least 2 chars)"
    override val onVideoTextLabel = "On-Video Highlight Text (Optional)"
    override val onVideoTextPlaceholder = "e.g. Bye tangled cables in 10 seconds!"
    override val onVideoTextHelper = "Shown with a sleek translucent badge over the video to boost engagement"
    override val supportRequestSectionTitle = "Contact Admin for Payment Method or Receipt"
    override val supportRequestSectionSubtitle = "Select a package above, write a message or attach your receipt photo, and Admin will reply in your notifications."
    override val supportRequestMessagePlaceholder = "e.g. Please send payment method for my country, or confirm my transfer..."
    override val attachReceiptPhotoButton = "📷 Attach Photo (Payment Receipt)"
    override val uploadingReceiptProgressLabel = "Uploading receipt photo to Cloudinary..."
    override val receiptAttachedBadge = "✓ Receipt photo uploaded"
    override val removeReceiptButton = "Remove"
    override val submitSupportRequestButton = "Send Request to Admin"
    override val submittingRequestProgressLabel = "Sending request to Admin..."
    override val supportRequestSentSuccess = "✅ Request sent to Admin! You will receive a reply or activation in Notifications."
    override val supportRequestValidationError = "Please enter a message or attach a payment receipt photo"
    override val secondaryGmailOptionLabel = "Secondary option: Contact via Gmail"
    override val adminTabTopupRequestsFormat = "📩 Top-up Requests (%d)"
    override val adminNoSupportRequests = "✅ No top-up requests right now"
    override val adminCustomCreditsPlaceholder = "Custom credits"
    override val adminApplyCustomCreditsButton = "Apply"
    override val adminSendTextReplyButton = "💬 Send Text Reply"
    override val adminReplyPlaceholder = "Write a reply (e.g. CIH RIB or PayPal email)..."
    override val adminSendReplyConfirmButton = "Send to Notifications"
    override val adminReplySentNotice = "✓ Reply sent to creator's notifications"
    override val adminLatestReplyLabel = "Latest reply:"
    override val supportStatusPending = "⏳ Pending"
    override val supportStatusReplied = "💬 Replied"
    override val supportStatusFulfilled = "✅ Fulfilled"
    override val receiptImagePreviewTitle = "Receipt Preview"
    override val adminTabAdminsFormat = "👮 Admins (%d)"
    override val adminAdminsSectionTitle = "👮 Admins Management"
    override val adminSearchUsersPlaceholder = "Search by email or @username..."
    override val adminActiveAdminsHeader = "Currently Active Admins"
    override val adminAllMembersHeader = "App Members"
    override val adminSuperAdminBadge = "👑 Super Admin (Permanent)"
    override val adminSubAdminBadge = "👮 Active Sub-Admin"
    override val adminMakeAdminButton = "✅ Make Admin"
    override val adminRevokeAdminButton = "⛔ Revoke Admin"
    override val adminPromotedNoticeFormat = "✅ Promoted %s to Sub-Admin"
    override val adminRevokedNoticeFormat = "⛔ Revoked Sub-Admin access for %s"
    override val adminNoMembersMatch = "No matching members found"
    override val viewsEarningsCardTitle = "💰 Views Earnings"
    override val totalViewsStatLabel = "Total Views"
    override val currentBalanceStatLabel = "Available Balance"
    override val ratePer1000HintFormat = "Current rate: $%.2f per 1,000 views"
    override val withdrawEarningsButton = "Withdraw Earnings"
    override val withdrawMinimumHint = "Minimum withdrawal: $1.000"
    override val myWithdrawalsHeader = "Withdrawal History"
    override val withdrawalStatusPending = "⏳ Pending"
    override val withdrawalStatusPaid = "✅ Paid"
    override val viewPaymentProofButton = "View Transfer Receipt"
    override val withdrawModalTitle = "Withdraw Views Earnings"
    override val withdrawAvailableLabelFormat = "Withdrawable balance: %s"
    override val withdrawAmountLabel = "Amount to Withdraw ($)"
    override val withdrawAmountHint = "Minimum $1.00"
    override val withdrawMethodTitle = "Select Payment Method"
    override val withdrawFullNameLabel = "Full Name (as on Bank / ID)"
    override val withdrawMoroccoAccountLabel = "CIH Account (RIB) or Cash Plus Phone"
    override val withdrawGlobalWalletLabel = "USDT (TRC20) Wallet Address or Binance Pay ID"
    override val attachAccountQrButton = "📷 Attach Image (QR Code or Account Info)"
    override val uploadingAttachmentLabel = "Uploading image to Cloudinary..."
    override val attachmentReadyBadge = "Image Attached ✓"
    override val removeAttachmentButton = "Remove"
    override val submitWithdrawButton = "Submit Withdrawal Request"
    override val submittingWithdrawLabel = "Submitting request..."
    override val withdrawValidationAmountError = "Enter an amount between $1.00 and your available balance"
    override val withdrawValidationFieldsError = "Please fill in all required payout details"
    override val withdrawRequestSuccessNotice = "✅ Withdrawal request submitted & deducted from balance"
    override val adminTabWithdrawalsFormat = "💸 Withdrawals (%d)"
    override val adminSearchWithdrawalPlaceholder = "Search @handle or payout details..."
    override val adminViewsRateTitle = "⚙️ Rate per 1,000 Views ($)"
    override val adminViewsRateSaveButton = "Save Rate"
    override val adminViewsRateSavedNotice = "✅ Updated rate per 1,000 views"
    override val adminViewsRateInvalidError = "Enter a valid rate between $0.00 and $100.00"
    override val adminNoWithdrawalsMessage = "✅ No withdrawal requests right now"
    override val adminConfirmPayoutButton = "✅ Confirm Payout"
    override val adminAttachTransferProofButton = "📷 Attach Transfer Receipt (Optional)"
    override val adminPayoutConfirmedNotice = "✅ Payout confirmed and creator notified"
    override val adminAccountAttachmentLabel = "Account / QR Image"
    override val adminTransferProofLabel = "Transfer Receipt"
    override val adminCopyDetailsButton = "Copy Details"
    override val shareAppIconDesc = "Share App"
    override val shareAppButtonLabel = "📲 Share App with Friends"
    override val shareAppChooserTitle = "Share SolveReels App"
    override val shareAppMessageTemplate = "🚀 Check out SolveReels! Quick 30-second everyday solution reels, smart deals, and creator view monetization.\n\n📥 Download the app now from MediaFire:\n%s"
    override val appLinkCopiedToast = "✅ App link copied!"
    override val cpaOfferDetectedMessage = "✅ Verified CPA offer link detected!"
    override val verifiedCpaBadgeLabel = "🎁 Verified Reward Offer • 1-Step Action"
    override val verifiedCpaOfferBadge = "🎁 Verified Offer"
    override val verifiedAppBadge = "📱 Verified App"
    override val verifiedSiteBadge = "✓ Verified Site"
    override val autoVerifiedLinkSuccessFormat = "✅ Link automatically verified: %s"
    override val unverifiedExternalLinkNotice = "🔗 Unverified external link (you can request verification from Admin)"
    override val invalidHttpsProtocolError = "⛔ Link must start with https:// only to protect users"
    override val adminTabDomainsFormat = "🛡️ Domains (%d)"
    override val adminDomainsTitle = "Trusted Domains Engine (Auto-Verification)"
    override val adminDomainsSubtitle = "Add any new domain to automatically grant its verification badge when creators publish."
    override val adminDomainInputPlaceholder = "e.g. mybrand.com or https://shop.com"
    override val adminDomainAddButton = "Add Domain"
    override val adminDomainInvalidError = "Enter a valid domain such as example.com"
    override val adminDomainAddedNoticeFormat = "✅ Added %s to trusted domains"
    override val adminDomainRemovedNotice = "Domain removed from custom list"
    override val adminDomainCustomListTitle = "Admin-Added Domains"
    override val adminDomainBuiltInListTitle = "Built-in Trusted Domains"
    override val adminDomainEmptyCustomMessage = "No custom domains added yet."
    override val guidesTabLabel = "📰 Guides"
    override val reelsTabLabel = "Reels"
    override val postTypeChooserTitle = "What would you like to publish?"
    override val postTypeChooserSubtitle = "Pick a short 30s solution Reel or a detailed SEO-ready Guide article."
    override val postTypeReelTitle = "🎬 Short Video (Reel)"
    override val postTypeReelSubtitle = "Up to 30 seconds clip with a smart affiliate banner"
    override val postTypeGuideTitle = "📰 Guide Article (SEO)"
    override val postTypeGuideSubtitle = "Step-by-step tutorial with cover photo & mid/end banners"
    override val createGuideTitle = "Publish New SEO Guide"
    override val guideCoverImageLabel = "Featured Cover Image *"
    override val guideCoverPickPrompt = "Tap to select a crisp cover image"
    override val guideCoverRequiredError = "Please select a cover image for your guide"
    override val guideTitleLabel = "Guide Title (SEO Title) *"
    override val guideTitlePlaceholder = "e.g. How to Use CashApp and Claim Your Bonus"
    override val guideBodyLabel = "Detailed Steps & Content *"
    override val guideBodyPlaceholder = "Write clear step-by-step paragraphs so readers and search engines can follow easily..."
    override val guideBodyHelper = "Separate paragraphs with a blank line to place the smart banner cleanly in the middle and end"
    override val guideValidationError = "Enter a title (min 3 chars) and detailed steps (min 10 chars)"
    override val guidePublishButton = "Publish Guide Now"
    override val guideUploadingCoverLabel = "Uploading cover image to Cloudinary..."
    override val guideSavingLabel = "Saving guide & generating SEO metadata..."
    override val guidePublishedSuccess = "✅ Guide published successfully!"
    override val guideBannerSectionTitle = "Attach Optional Smart Affiliate Banner?"
    override val guideBannerMidBadge = "Featured Solution Offer"
    override val guideBannerEndBadge = "Official Offer Summary"
    override val guideReadButton = "Read Guide"
    override val guideShareButton = "Share Guide"
    override val guideShareChooserTitle = "Share Guide Article"
    override val guideShareMessageTemplate = "%s\n\nRead the full step-by-step guide on SolveReels:\n%s"
    override val guideSeoPreviewLabel = "SEO Preview & Canonical URL"
    override val guidesEmptyTitle = "No guides match this filter yet"
    override val guidesEmptyBody = "Be the first creator to publish a detailed step-by-step guide on SolveReels."
    override val guidesPostFirstButton = "Publish First Guide"
    override val searchTabGuides = "Guides"
    override val searchEmptyGuides = "No matching guide articles found"
    override val guideDeleteConfirmNotice = "Guide deleted"
    override val legalPrivacyLink = "Privacy Policy"
    override val legalTermsLink = "Terms of Service"
    override val legalDisclaimerLink = "Affiliate & Ads Disclaimer"
    override val legalOfficialEmailLabel = "Official Contact & Support Email:"
    override val legalPlatformSubtitle = "SolveReels • Official Legal Policies"
    override val legalPrivacyTitle = "Privacy Policy"
    override val legalPrivacyIntro = "SolveReels respects your privacy and protects your information while browsing short reels and step-by-step guides."
    override val legalPrivacyCookiesTitle = "1. Cookies & Third-Party Ads (e.g., Monetag)"
    override val legalPrivacyCookiesBody = "The platform and third-party advertising partners (such as Monetag and authorized ad networks) may use cookies or anonymous measurement identifiers to deliver relevant ads and improve performance."
    override val legalPrivacyDataTitle = "2. Data We Process"
    override val legalPrivacyDataBody = "When signing in with Google, we store your display name, @handle, profile photo, bookmarks, and published content to power cloud sync. Guest browsing remains available without an account."
    override val legalPrivacyRightsTitle = "3. Your Rights & Contact"
    override val legalPrivacyRightsBody = "You may request profile updates, account deletion, or privacy clarification anytime at ham.loumani@gmail.com."
    override val legalTermsTitle = "Terms of Service"
    override val legalTermsProhibitedTitle = "1. No Fake, Misleading, or Violating Content"
    override val legalTermsProhibitedBody = "Publishing fake, deceptive, scam, illegal, or copyright-infringing content, as well as malicious or cloaked links, is strictly prohibited."
    override val legalTermsModerationTitle = "2. Moderation & Community Safety"
    override val legalTermsModerationBody = "SolveReels reserves the right to review, hide, or delete any violating reel, guide, or comment, and suspend accounts that breach platform policies."
    override val legalTermsCreatorsTitle = "3. Creator Responsibility & Click Packages"
    override val legalTermsCreatorsBody = "Creators are solely responsible for the accuracy of their tutorials, links, and offers. Every smart banner starts with 25 free real clicks and pauses until topped up or upgraded to VIP."
    override val legalDisclaimerTitle = "Affiliate & Ads Disclaimer"
    override val legalDisclaimerAffiliateTitle = "1. Affiliate & CPA Reward Links"
    override val legalDisclaimerAffiliateBody = "Some reels and guides on SolveReels contain CPA or affiliate reward links posted by independent creators. Creators may earn a commission at no extra cost to you."
    override val legalDisclaimerThirdPartyTitle = "2. External Sites Liability"
    override val legalDisclaimerThirdPartyBody = "SolveReels is a discovery platform only and is not responsible for external third-party website content, product quality, terms, or off-platform reward payouts."
    override val legalDisclaimerAdsTitle = "3. Third-Party Advertising & Contact"
    override val legalDisclaimerAdsBody = "Third-party ad placements (such as Monetag) may appear to help keep the platform running. For legal inquiries or reports, email ham.loumani@gmail.com."
    override val promoCodeLabel = "🎟️ Promo Code / Offer Code (Optional)"
    override val promoCodePlaceholder = "e.g. SAVE30"
    override val promoCodeBoxTitle = "🎟️ Promo Code"
    override val promoCodeCopyButton = "📋 Copy"
    override val promoCodeCopiedToast = "✅ Copied"
    override val chatWithAdminButton = "💬 Chat with Admin"
    override val adminChatHeaderTitle = "💬 Chat with Admin"
    override val adminChatHeaderSubtitle = "Private direct support with SolveReels team only"
    override val adminChatReplyHeaderTitle = "Admin Direct Reply"
    override val adminChatInputPlaceholder = "Write your message..."
    override val adminChatAttachPhotoButton = "📷 Attach Photo"
    override val adminChatUploadingImageLabel = "Uploading image to Cloudinary..."
    override val adminChatSendButton = "Send"
    override val adminChatEmptyUserTitle = "Start a Direct Chat with Admin"
    override val adminChatEmptyUserBody = "Send your question or attach payment receipts and the Admin team will reply right here."
    override val adminChatEmptyAdminBody = "No messages yet. Send a message or attach a photo (e.g. transfer receipt) to start the chat."
    override val adminChatRoleBadgeAdmin = "Admin"
    override val adminChatRoleBadgeYou = "You"
    override val adminChatPhotoOnlyPreview = "📷 Photo attachment"
    override val adminChatImageAttachedLabel = "✅ Image ready to send"
    override val adminChatSendFailedError = "Could not send message. Please try again."
    override val adminChatMessageRequiredError = "Write a message or attach a photo first."
    override val adminTabChatsFormat = "💬 Member Chats (%d)"
    override val adminSearchChatMemberPlaceholder = "Search by @username to start a chat..."
    override val adminChatsEmptyInbox = "No active member chats yet."
    override val adminChatsStartNewSection = "Start Chat with Member"
    override val adminChatsActiveSection = "Recent Conversations"
    override val adminChatsStartButton = "Message"
    override val shareProfileButtonLabel = "🔗 Share Profile"
    override val shareProfileMessageTemplate = "Check out all videos, guides, and products by %s on SolveReels:\n%s"
    override val shareProfileChooserTitle = "Share Creator Profile"
    override val shareProfileCopiedToast = "✅ Profile link copied!"
    override val profileGuidesSectionTitle = "📰 Published Guides"
    override val followButtonLabel = "+ Follow"
    override val followingButtonLabel = "✓ Following"
    override val followersStatLabel = "Followers"
    override val feedTabForYou = "🔥 For You"
    override val feedTabFollowing = "👥 Following"
    override val followingEmptySignInTitle = "Sign in to follow your favorite creators"
    override val followingEmptyNoneTitle = "You aren't following anyone yet. Tap + Follow on any reel!"
    override val followingExploreButton = "🔥 Explore For You"
    override val followedToastFormat = "✓ Following %s"
    override val unfollowedToastFormat = "Unfollowed %s"
    override val followActionFailedToast = "Could not update follow status. Please try again."
    override val postOptionsMenuDesc = "Post options"
    override val editPostMenuLabel = "✏️ Edit"
    override val deletePostMenuLabel = "🗑️ Delete"
    override val editReelModalTitle = "✏️ Edit Reel & Banner"
    override val editGuideModalTitle = "✏️ Edit Guide & Banner"
    override val editPostTitleLabel = "Title"
    override val editReelOnVideoTextLabel = "Highlight on-video text (optional)"
    override val editGuideBodyLabel = "Guide content"
    override val editPostBannerSectionTitle = "Marketing Banner Details"
    override val editPostAddBannerToggle = "Add marketing banner"
    override val editPostPreservedClicksFormat = "🔒 Existing real clicks counter is preserved automatically (%d clicks)"
    override val editPostSaveButton = "💾 Save Changes"
    override val editPostSavingLabel = "Saving..."
    override val editPostSavedToast = "✅ Changes saved successfully!"
    override val editPostFailedToast = "Could not save changes. Please try again."
    override val editPostInvalidTitleError = "Please enter a valid title (at least 3 characters)."
    override val editPostInvalidGuideBodyError = "Please enter guide content (at least 10 characters)."
    override val editPostInvalidBannerUrlError = "Please enter a valid HTTPS banner URL."
    override val deletePostConfirmTitle = "Delete Post"
    override val deletePostConfirmBody = "Are you sure you want to delete this post?"
    override val deletePostConfirmButton = "🗑️ Delete"
    override val deletePostCancelButton = "Cancel"
    override val deletePostSuccessToast = "✅ Post deleted."
    override val deletePostFailedToast = "Could not delete post. Please try again."
    override val editPostCategoryLabel = "Category"
    override val viewsCountFormat = "%s views"
    override val viewsLabelDesc = "Views"
}

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.AR) ArabicStrings else EnglishStrings

fun AppStrings.ctaFor(actionType: ActionType): String = when (actionType) {
    ActionType.BUY -> orderNowCta
    ActionType.REGISTER -> registerNowCta
    ActionType.DOWNLOAD -> downloadAppCta
    ActionType.PAID_TASK -> paidTaskCta
}

fun AppStrings.actionLabelFor(actionType: ActionType): String = when (actionType) {
    ActionType.BUY -> actionBuy
    ActionType.REGISTER -> actionRegister
    ActionType.DOWNLOAD -> actionDownload
    ActionType.PAID_TASK -> actionPaidTask
}

fun AppStrings.badgeFor(status: VerificationStatus): String = when (status) {
    VerificationStatus.VERIFIED_STORE -> verifiedStoreBadge
    VerificationStatus.VERIFIED_CPA_OFFER -> verifiedCpaOfferBadge
    VerificationStatus.VERIFIED_APP -> verifiedAppBadge
    VerificationStatus.VERIFIED_SITE -> verifiedSiteBadge
    VerificationStatus.EXTERNAL_LINK -> externalLinkBadge
    VerificationStatus.INVALID_PROTOCOL -> invalidHttpsProtocolError
}
