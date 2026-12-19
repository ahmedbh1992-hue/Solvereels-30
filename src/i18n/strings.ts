import { ActionType, AppLanguage, VerificationStatus } from '../types/models';

export interface AppStrings {
  appTitle: string;
  switchLangLabel: string;
  reelsTab: string;
  guidesTab: string;
  forYouTab: string;
  followingTab: string;
  selectCountryTitle: string;
  searchCountryPlaceholder: string;
  noCountriesFound: string;
  allGlobalLabel: string;
  searchPlaceholder: string;
  noSearchResults: string;
  verifiedStoreBadge: string;
  verifiedCpaBadge: string;
  verifiedAppBadge: string;
  verifiedSiteBadge: string;
  externalLinkBadge: string;
  invalidProtocolBadge: string;
  autoVerifiedCpaNotice: string;
  autoVerifiedStoreNotice: string;
  autoVerifiedAppNotice: string;
  autoVerifiedSiteNotice: string;
  verifiedCpaBannerPill: string;
  bannerClicksFormat: string;
  viewsCountFormat: string;
  viewsLabel: string;
  orderNowCta: string;
  registerNowCta: string;
  downloadAppCta: string;
  completeTaskCta: string;
  promoCodeLabel: string;
  copyLabel: string;
  copiedToast: string;
  followButton: string;
  followingButton: string;
  followersLabel: string;
  shareProfileButton: string;
  profileLinkCopied: string;
  chatWithAdminButton: string;
  adminInboxTitle: string;
  sendMessagePlaceholder: string;
  attachImageLabel: string;
  noMessagesYet: string;
  signInWithGoogle: string;
  signInTitle: string;
  signInSubtitle: string;
  signOutLabel: string;
  publishButton: string;
  choosePostTypeTitle: string;
  postReelOption: string;
  postGuideOption: string;
  createReelTitle: string;
  createGuideTitle: string;
  titleLabel: string;
  onVideoTextLabel: string;
  guideBodyLabel: string;
  coverImageLabel: string;
  videoUploadLabel: string;
  categoryLabel: string;
  targetCountryLabel: string;
  addBannerToggle: string;
  bannerTitleLabel: string;
  priceUsdLabel: string;
  rewardTextLabel: string;
  bannerUrlLabel: string;
  uploadingText: string;
  editPostLabel: string;
  deletePostLabel: string;
  editReelTitle: string;
  editGuideTitle: string;
  preservedClicksNotice: string;
  saveChangesButton: string;
  postUpdatedToast: string;
  deleteConfirmTitle: string;
  deleteConfirmBody: string;
  confirmDeleteButton: string;
  cancelButton: string;
  postDeletedToast: string;
  commentsTitle: string;
  sortNewest: string;
  sortTop: string;
  writeCommentPlaceholder: string;
  commentLinkBlocked: string;
  commentProfanityBlocked: string;
  noCommentsYet: string;
  reportTitle: string;
  submitReportButton: string;
  reportSuccessToast: string;
  alreadyReportedToast: string;
  saveLabel: string;
  savedLabel: string;
  shareLabel: string;
  myReelsTab: string;
  myGuidesTab: string;
  savedTab: string;
  earningsWalletTitle: string;
  withdrawButton: string;
  packagesButton: string;
  clicksBalanceLabel: string;
  vipBadge: string;
  adminPanelTitle: string;
  readGuideButton: string;
  guidesEmptyTitle: string;
  guidesEmptyBody: string;
  followingEmptyTitle: string;
  followingEmptyBody: string;
  noReelsFound: string;
  showAllFilters: string;
  closeLabel: string;
  editProfileLabel: string;
  displayNameLabel: string;
  handleLabel: string;
  pinnedBadge: string;
  openOfferButton: string;
  affiliateDisclaimer: string;
  notificationsTitle: string;
  noNotifications: string;
  termsLabel: string;
  privacyLabel: string;
  disclaimerLabel: string;
}

const AR: AppStrings = {
  appTitle: 'SolveReels',
  switchLangLabel: 'EN',
  reelsTab: '🎬 ريلز',
  guidesTab: '📰 شروحات',
  forYouTab: '🔥 الرائج',
  followingTab: '👥 أتابعهم',
  selectCountryTitle: 'اختر الدولة',
  searchCountryPlaceholder: 'ابحث عن دولة...',
  noCountriesFound: 'لا توجد نتائج',
  allGlobalLabel: 'عالمي',
  searchPlaceholder: 'ابحث في الفيديوهات، الشروحات، أو الصناع...',
  noSearchResults: 'لا توجد نتائج مطابقة لبحثك.',
  verifiedStoreBadge: '🛍️ متجر موثق',
  verifiedCpaBadge: '🎁 عرض مكافأة موثق',
  verifiedAppBadge: '📱 تطبيق رسمي موثق',
  verifiedSiteBadge: '🌐 موقع رسمي موثق',
  externalLinkBadge: '🔗 رابط خارجي',
  invalidProtocolBadge: '⚠️ رابط غير صالح (استخدم https://)',
  autoVerifiedCpaNotice: '✅ تم التعرف على رابط عرض CPA موثق!',
  autoVerifiedStoreNotice: '✅ تم التعرف على متجر موثق تلقائياً!',
  autoVerifiedAppNotice: '✅ تم التعرف على تطبيق رسمي موثق!',
  autoVerifiedSiteNotice: '✅ تم التعرف على موقع رسمي موثق!',
  verifiedCpaBannerPill: '🎁 عرض مكافأة موثق • إكمال خطوة واحدة',
  bannerClicksFormat: '%s نقرة',
  viewsCountFormat: '%s مشاهدة',
  viewsLabel: 'المشاهدات',
  orderNowCta: 'اطلب الآن',
  registerNowCta: 'سجّل الآن',
  downloadAppCta: 'حمّل التطبيق',
  completeTaskCta: 'إكمال المهمة',
  promoCodeLabel: '🎟️ كود الخصم أو رمز العرض (اختياري)',
  copyLabel: '📋 نسخ',
  copiedToast: '✅ تم النسخ',
  followButton: '+ متابعة',
  followingButton: '✓ متابَع',
  followersLabel: 'المتابعون',
  shareProfileButton: '🔗 مشاركة الملف الشخصي',
  profileLinkCopied: '✅ تم نسخ رابط الملف الشخصي!',
  chatWithAdminButton: '💬 محادثة الإدارة',
  adminInboxTitle: '💬 رسائل الأعضاء',
  sendMessagePlaceholder: 'اكتب رسالتك...',
  attachImageLabel: '📷 إرفاق صورة',
  noMessagesYet: 'لا توجد رسائل بعد. ابدأ المحادثة مع الإدارة!',
  signInWithGoogle: 'تسجيل الدخول بحساب Google',
  signInTitle: 'مرحباً بك في SolveReels',
  signInSubtitle: 'سجّل دخولك لنشر الفيديوهات والشروحات، المتابعة، وجمع أرباح المشاهدات.',
  signOutLabel: 'تسجيل الخروج',
  publishButton: 'نشر',
  choosePostTypeTitle: 'اختر نوع المنشور',
  postReelOption: '🎬 فيديو قصير (Reel)',
  postGuideOption: '📰 مقال شرح (Guide)',
  createReelTitle: 'نشر فيديو حل جديد',
  createGuideTitle: 'نشر مقال شرح جديد',
  titleLabel: 'العنوان',
  onVideoTextLabel: 'النص البارز على الفيديو (اختياري)',
  guideBodyLabel: 'نص الشرح المفصل والخطوات',
  coverImageLabel: 'صورة المقال البارزة',
  videoUploadLabel: 'اختر الفيديو (حتى 30 ثانية)',
  categoryLabel: 'التصنيف',
  targetCountryLabel: 'دولة الاستهداف',
  addBannerToggle: 'تفعيل البانر التسويقي',
  bannerTitleLabel: 'اسم المنتج / عنوان العرض',
  priceUsdLabel: 'السعر بالدولار (USD)',
  rewardTextLabel: 'وصف المكافأة',
  bannerUrlLabel: 'الرابط التسويقي (https://)',
  uploadingText: 'جارٍ الرفع إلى Cloudinary...',
  editPostLabel: '✏️ تعديل',
  deletePostLabel: '🗑️ حذف',
  editReelTitle: 'تعديل الفيديو والبانر',
  editGuideTitle: 'تعديل المقال والبانر',
  preservedClicksNotice: 'سيتم الاحتفاظ بعداد النقرات الحالي: %s نقرة',
  saveChangesButton: 'حفظ التعديلات',
  postUpdatedToast: '✅ تم حفظ التعديلات بنجاح!',
  deleteConfirmTitle: 'حذف المنشور',
  deleteConfirmBody: 'هل أنت متأكد من حذف هذا المنشور؟',
  confirmDeleteButton: 'حذف نهائي',
  cancelButton: 'إلغاء',
  postDeletedToast: '✅ تم حذف المنشور بنجاح.',
  commentsTitle: 'التعليقات',
  sortNewest: 'الأحدث',
  sortTop: 'الأعلى',
  writeCommentPlaceholder: 'أضف تعليقاً (بدون روابط)...',
  commentLinkBlocked: 'غير مسموح بوضع روابط داخل التعليقات.',
  commentProfanityBlocked: 'التعليق يحتوي على كلمات غير لائقة.',
  noCommentsYet: 'لا توجد تعليقات بعد. كن أول من يعلّق!',
  reportTitle: 'الإبلاغ عن الفيديو',
  submitReportButton: 'إرسال البلاغ',
  reportSuccessToast: '✅ تم استلام بلاغك للمراجعة.',
  alreadyReportedToast: 'لقد أبلغت عن هذا الفيديو مسبقاً.',
  saveLabel: 'حفظ',
  savedLabel: 'محفوظ',
  shareLabel: 'مشاركة',
  myReelsTab: 'فيديوهاتي',
  myGuidesTab: 'شروحاتي',
  savedTab: 'المحفوظات',
  earningsWalletTitle: '💰 أرباح المشاهدات',
  withdrawButton: 'سحب الأرباح',
  packagesButton: 'باقات النقرات',
  clicksBalanceLabel: 'رصيد النقرات',
  vipBadge: '👑 VIP غير محدود',
  adminPanelTitle: '🛡️ لوحة المدير',
  readGuideButton: 'اقرأ الشرح',
  guidesEmptyTitle: 'لا توجد شروحات حالياً',
  guidesEmptyBody: 'كن أول من ينشر شرحاً مفصلاً مع صور وروابط موثقة!',
  followingEmptyTitle: 'لا توجد فيديوهات من متابَعيك بعد',
  followingEmptyBody: 'تابع صناع المحتوى المفضلين لتظهر فيديوهاتهم هنا أولاً.',
  noReelsFound: 'لا توجد فيديوهات لهذا الفلتر حالياً.',
  showAllFilters: 'عرض جميع الدول والتصنيفات',
  closeLabel: 'إغلاق',
  editProfileLabel: 'تعديل الملف',
  displayNameLabel: 'الاسم الظاهر',
  handleLabel: 'اسم المستخدم (@handle)',
  pinnedBadge: '📌 مثبت',
  openOfferButton: 'افتح الرابط',
  affiliateDisclaimer: 'قد يحتوي هذا العرض على روابط تسويقية تابعة لمصادر خارجية.',
  notificationsTitle: 'الإشعارات',
  noNotifications: 'لا توجد إشعارات حالياً.',
  termsLabel: 'شروط الاستخدام',
  privacyLabel: 'الخصوصية',
  disclaimerLabel: 'إخلاء المسؤولية',
};

const EN: AppStrings = {
  appTitle: 'SolveReels',
  switchLangLabel: 'عربي',
  reelsTab: '🎬 Reels',
  guidesTab: '📰 Guides',
  forYouTab: '🔥 For You',
  followingTab: '👥 Following',
  selectCountryTitle: 'Select Country',
  searchCountryPlaceholder: 'Search country...',
  noCountriesFound: 'No countries found',
  allGlobalLabel: 'Global',
  searchPlaceholder: 'Search reels, guides, or creators...',
  noSearchResults: 'No matching results found.',
  verifiedStoreBadge: '🛍️ Verified Store',
  verifiedCpaBadge: '🎁 Verified Offer',
  verifiedAppBadge: '📱 Verified App',
  verifiedSiteBadge: '🌐 Verified Site',
  externalLinkBadge: '🔗 External Link',
  invalidProtocolBadge: '⚠️ Invalid URL (use https://)',
  autoVerifiedCpaNotice: '✅ Verified CPA offer link detected!',
  autoVerifiedStoreNotice: '✅ Verified store detected automatically!',
  autoVerifiedAppNotice: '✅ Verified official app detected!',
  autoVerifiedSiteNotice: '✅ Verified official site detected!',
  verifiedCpaBannerPill: '🎁 Verified Reward Offer • 1 Step',
  bannerClicksFormat: '%s clicks',
  viewsCountFormat: '%s views',
  viewsLabel: 'Views',
  orderNowCta: 'Order Now',
  registerNowCta: 'Register Now',
  downloadAppCta: 'Download App',
  completeTaskCta: 'Complete Task',
  promoCodeLabel: '🎟️ Promo Code (Optional)',
  copyLabel: '📋 Copy',
  copiedToast: '✅ Copied',
  followButton: '+ Follow',
  followingButton: '✓ Following',
  followersLabel: 'Followers',
  shareProfileButton: '🔗 Share Profile',
  profileLinkCopied: '✅ Profile link copied!',
  chatWithAdminButton: '💬 Chat with Admin',
  adminInboxTitle: '💬 Member Messages',
  sendMessagePlaceholder: 'Write a message...',
  attachImageLabel: '📷 Attach Image',
  noMessagesYet: 'No messages yet. Start a chat with Admin!',
  signInWithGoogle: 'Sign in with Google',
  signInTitle: 'Welcome to SolveReels',
  signInSubtitle: 'Sign in to publish reels & guides, follow creators, and earn from views.',
  signOutLabel: 'Sign Out',
  publishButton: 'Publish',
  choosePostTypeTitle: 'Choose Post Type',
  postReelOption: '🎬 Short Video (Reel)',
  postGuideOption: '📰 SEO Article (Guide)',
  createReelTitle: 'Publish New Reel',
  createGuideTitle: 'Publish New SEO Guide',
  titleLabel: 'Title',
  onVideoTextLabel: 'On-Video Highlight Text (Optional)',
  guideBodyLabel: 'Detailed Guide & Steps',
  coverImageLabel: 'Featured Cover Image',
  videoUploadLabel: 'Select Video (up to 30s)',
  categoryLabel: 'Category',
  targetCountryLabel: 'Target Country',
  addBannerToggle: 'Enable Marketing Banner',
  bannerTitleLabel: 'Product / Offer Title',
  priceUsdLabel: 'Price (USD)',
  rewardTextLabel: 'Reward Description',
  bannerUrlLabel: 'Marketing URL (https://)',
  uploadingText: 'Uploading to Cloudinary...',
  editPostLabel: '✏️ Edit',
  deletePostLabel: '🗑️ Delete',
  editReelTitle: 'Edit Reel & Banner',
  editGuideTitle: 'Edit Guide & Banner',
  preservedClicksNotice: 'Existing click counter will be preserved: %s clicks',
  saveChangesButton: 'Save Changes',
  postUpdatedToast: '✅ Changes saved!',
  deleteConfirmTitle: 'Delete Post',
  deleteConfirmBody: 'Are you sure you want to delete this post?',
  confirmDeleteButton: 'Delete',
  cancelButton: 'Cancel',
  postDeletedToast: '✅ Post deleted.',
  commentsTitle: 'Comments',
  sortNewest: 'Newest',
  sortTop: 'Top',
  writeCommentPlaceholder: 'Add a comment (no links)...',
  commentLinkBlocked: 'Links are not allowed in comments.',
  commentProfanityBlocked: 'Comment contains inappropriate words.',
  noCommentsYet: 'No comments yet. Be the first!',
  reportTitle: 'Report Video',
  submitReportButton: 'Submit Report',
  reportSuccessToast: '✅ Report submitted for review.',
  alreadyReportedToast: 'You already reported this video.',
  saveLabel: 'Save',
  savedLabel: 'Saved',
  shareLabel: 'Share',
  myReelsTab: 'My Reels',
  myGuidesTab: 'My Guides',
  savedTab: 'Saved',
  earningsWalletTitle: '💰 Views Earnings',
  withdrawButton: 'Withdraw',
  packagesButton: 'Click Packages',
  clicksBalanceLabel: 'Click Credits',
  vipBadge: '👑 VIP Unlimited',
  adminPanelTitle: '🛡️ Admin Panel',
  readGuideButton: 'Read Guide',
  guidesEmptyTitle: 'No guides yet',
  guidesEmptyBody: 'Be the first to publish a step-by-step guide with verified links!',
  followingEmptyTitle: 'No reels from followed creators yet',
  followingEmptyBody: 'Follow creators to see their latest reels here.',
  noReelsFound: 'No reels match the current filter.',
  showAllFilters: 'Show All Countries & Categories',
  closeLabel: 'Close',
  editProfileLabel: 'Edit Profile',
  displayNameLabel: 'Display Name',
  handleLabel: 'Username (@handle)',
  pinnedBadge: '📌 Pinned',
  openOfferButton: 'Open Link',
  affiliateDisclaimer: 'This offer may include external affiliate links.',
  notificationsTitle: 'Notifications',
  noNotifications: 'No notifications yet.',
  termsLabel: 'Terms',
  privacyLabel: 'Privacy',
  disclaimerLabel: 'Disclaimer',
};

export function stringsFor(lang: AppLanguage): AppStrings {
  return lang === 'AR' ? AR : EN;
}

export function badgeForStatus(strings: AppStrings, status: VerificationStatus): string {
  switch (status) {
    case 'VERIFIED_STORE':
      return strings.verifiedStoreBadge;
    case 'VERIFIED_CPA_OFFER':
      return strings.verifiedCpaBadge;
    case 'VERIFIED_APP':
      return strings.verifiedAppBadge;
    case 'VERIFIED_SITE':
      return strings.verifiedSiteBadge;
    case 'INVALID_PROTOCOL':
      return strings.invalidProtocolBadge;
    default:
      return strings.externalLinkBadge;
  }
}

export function noticeForStatus(strings: AppStrings, status: VerificationStatus): string | null {
  switch (status) {
    case 'VERIFIED_CPA_OFFER':
      return strings.autoVerifiedCpaNotice;
    case 'VERIFIED_STORE':
      return strings.autoVerifiedStoreNotice;
    case 'VERIFIED_APP':
      return strings.autoVerifiedAppNotice;
    case 'VERIFIED_SITE':
      return strings.autoVerifiedSiteNotice;
    default:
      return null;
  }
}

export function ctaForAction(strings: AppStrings, action: ActionType): string {
  switch (action) {
    case 'BUY':
      return strings.orderNowCta;
    case 'REGISTER':
      return strings.registerNowCta;
    case 'DOWNLOAD':
      return strings.downloadAppCta;
    case 'PAID_TASK':
      return strings.completeTaskCta;
  }
}
