export type AppLanguage = 'AR' | 'EN';
export type MainFeedTab = 'REELS' | 'GUIDES';
export type ReelsFeedTab = 'FOR_YOU' | 'FOLLOWING';
export type ActionType = 'BUY' | 'REGISTER' | 'DOWNLOAD' | 'PAID_TASK';
export type RewardType = 'MOBILE_TOPUP' | 'GAME_RECHARGE' | 'BANK_TRANSFER' | 'DIGITAL_PAYMENT';
export type VerificationStatus =
  | 'VERIFIED_STORE'
  | 'VERIFIED_CPA_OFFER'
  | 'VERIFIED_APP'
  | 'VERIFIED_SITE'
  | 'EXTERNAL_LINK'
  | 'INVALID_PROTOCOL';
export type ReelCategory = 'ALL' | 'HOME' | 'TECH' | 'CARS' | 'HACKS';
export type CommentSort = 'NEWEST' | 'TOP';
export type WithdrawalMethod = 'MOROCCO_CIH_CASHPLUS' | 'GLOBAL_USDT_BINANCE';
export type WithdrawalStatus = 'PENDING' | 'PAID';
export type SupportRequestStatus = 'PENDING' | 'REPLIED' | 'FULFILLED';
export type ReportReason = 'INAPPROPRIATE_CONTENT' | 'BROKEN_OR_SCAM_LINK' | 'IRRELEVANT_NOT_LIFE_HACK';
export type LegalSection = 'PRIVACY_POLICY' | 'TERMS_OF_SERVICE' | 'AFFILIATE_DISCLAIMER';

export const ADMIN_EMAIL = 'ham.loumani@gmail.com';
export const OFFICIAL_SUPPORT_EMAIL = 'ham.loumani@gmail.com';
export const CLOUDINARY_CLOUD_NAME = 'cp6ha2oq';
export const CLOUDINARY_UPLOAD_PRESET = 'solvereels_preset';
export const DEFAULT_RATE_PER_1000_VIEWS_USD = 1.0;
export const MIN_WITHDRAWAL_USD = 1.0;
export const VIEW_QUALIFYING_MILLIS = 5000;
export const AUTO_HIDE_REPORT_THRESHOLD = 5;
export const DAILY_UPLOAD_LIMIT_STANDARD = 3;
export const DAILY_UPLOAD_LIMIT_VIP = 10;
export const SOLVEREELS_GUIDES_BASE_URL = 'https://solvereels.app/guides/';

export interface TargetCountry {
  code: string;
  flag: string;
  nameAr: string;
  nameEn: string;
  currencyCode: string;
  usdRate: number;
  decimalPlaces: number;
  amazonDomain: string | null;
}

export const TARGET_COUNTRIES: TargetCountry[] = [
  { code: 'ALL', flag: '🌍', nameAr: 'عالمي', nameEn: 'Global', currencyCode: 'USD', usdRate: 1.0, decimalPlaces: 2, amazonDomain: null },
  { code: 'MA', flag: '🇲🇦', nameAr: 'المغرب', nameEn: 'Morocco', currencyCode: 'MAD', usdRate: 10.0, decimalPlaces: 0, amazonDomain: null },
  { code: 'SA', flag: '🇸🇦', nameAr: 'السعودية', nameEn: 'Saudi Arabia', currencyCode: 'SAR', usdRate: 3.75, decimalPlaces: 0, amazonDomain: 'amazon.sa' },
  { code: 'AE', flag: '🇦🇪', nameAr: 'الإمارات', nameEn: 'UAE', currencyCode: 'AED', usdRate: 3.67, decimalPlaces: 0, amazonDomain: 'amazon.ae' },
  { code: 'EG', flag: '🇪🇬', nameAr: 'مصر', nameEn: 'Egypt', currencyCode: 'EGP', usdRate: 49.5, decimalPlaces: 0, amazonDomain: 'amazon.eg' },
  { code: 'QA', flag: '🇶🇦', nameAr: 'قطر', nameEn: 'Qatar', currencyCode: 'QAR', usdRate: 3.64, decimalPlaces: 0, amazonDomain: null },
  { code: 'KW', flag: '🇰🇼', nameAr: 'الكويت', nameEn: 'Kuwait', currencyCode: 'KWD', usdRate: 0.31, decimalPlaces: 2, amazonDomain: null },
  { code: 'BH', flag: '🇧🇭', nameAr: 'البحرين', nameEn: 'Bahrain', currencyCode: 'BHD', usdRate: 0.38, decimalPlaces: 2, amazonDomain: null },
  { code: 'OM', flag: '🇴🇲', nameAr: 'سلطنة عمان', nameEn: 'Oman', currencyCode: 'OMR', usdRate: 0.38, decimalPlaces: 2, amazonDomain: null },
  { code: 'JO', flag: '🇯🇴', nameAr: 'الأردن', nameEn: 'Jordan', currencyCode: 'JOD', usdRate: 0.71, decimalPlaces: 2, amazonDomain: null },
  { code: 'IQ', flag: '🇮🇶', nameAr: 'العراق', nameEn: 'Iraq', currencyCode: 'IQD', usdRate: 1310.0, decimalPlaces: 0, amazonDomain: null },
  { code: 'DZ', flag: '🇩🇿', nameAr: 'الجزائر', nameEn: 'Algeria', currencyCode: 'DZD', usdRate: 134.0, decimalPlaces: 0, amazonDomain: null },
  { code: 'TN', flag: '🇹🇳', nameAr: 'تونس', nameEn: 'Tunisia', currencyCode: 'TND', usdRate: 3.12, decimalPlaces: 2, amazonDomain: null },
  { code: 'US', flag: '🇺🇸', nameAr: 'أمريكا', nameEn: 'USA', currencyCode: 'USD', usdRate: 1.0, decimalPlaces: 2, amazonDomain: 'amazon.com' },
  { code: 'CA', flag: '🇨🇦', nameAr: 'كندا', nameEn: 'Canada', currencyCode: 'CAD', usdRate: 1.39, decimalPlaces: 2, amazonDomain: 'amazon.ca' },
  { code: 'GB', flag: '🇬🇧', nameAr: 'بريطانيا', nameEn: 'UK', currencyCode: 'GBP', usdRate: 0.79, decimalPlaces: 2, amazonDomain: 'amazon.co.uk' },
  { code: 'FR', flag: '🇫🇷', nameAr: 'فرنسا', nameEn: 'France', currencyCode: 'EUR', usdRate: 0.92, decimalPlaces: 2, amazonDomain: 'amazon.fr' },
  { code: 'DE', flag: '🇩🇪', nameAr: 'ألمانيا', nameEn: 'Germany', currencyCode: 'EUR', usdRate: 0.92, decimalPlaces: 2, amazonDomain: 'amazon.de' },
  { code: 'ES', flag: '🇪🇸', nameAr: 'إسبانيا', nameEn: 'Spain', currencyCode: 'EUR', usdRate: 0.92, decimalPlaces: 2, amazonDomain: 'amazon.es' },
  { code: 'IT', flag: '🇮🇹', nameAr: 'إيطاليا', nameEn: 'Italy', currencyCode: 'EUR', usdRate: 0.92, decimalPlaces: 2, amazonDomain: 'amazon.it' },
  { code: 'TR', flag: '🇹🇷', nameAr: 'تركيا', nameEn: 'Turkey', currencyCode: 'TRY', usdRate: 34.5, decimalPlaces: 0, amazonDomain: 'amazon.com.tr' },
  { code: 'AU', flag: '🇦🇺', nameAr: 'أستراليا', nameEn: 'Australia', currencyCode: 'AUD', usdRate: 1.54, decimalPlaces: 2, amazonDomain: 'amazon.com.au' },
  { code: 'NL', flag: '🇳🇱', nameAr: 'هولندا', nameEn: 'Netherlands', currencyCode: 'EUR', usdRate: 0.92, decimalPlaces: 2, amazonDomain: 'amazon.nl' },
  { code: 'CH', flag: '🇨🇭', nameAr: 'سويسرا', nameEn: 'Switzerland', currencyCode: 'CHF', usdRate: 0.88, decimalPlaces: 2, amazonDomain: null },
  { code: 'SE', flag: '🇸🇪', nameAr: 'السويد', nameEn: 'Sweden', currencyCode: 'SEK', usdRate: 10.7, decimalPlaces: 2, amazonDomain: 'amazon.se' },
];

export const REEL_CATEGORIES: { id: ReelCategory; labelAr: string; labelEn: string }[] = [
  { id: 'ALL', labelAr: 'الكل', labelEn: 'All' },
  { id: 'HOME', labelAr: '🏠 المنزل', labelEn: '🏠 Home' },
  { id: 'TECH', labelAr: '📱 تقنية', labelEn: '📱 Tech' },
  { id: 'CARS', labelAr: '🚗 سيارات', labelEn: '🚗 Cars' },
  { id: 'HACKS', labelAr: '🛠️ حيل ذكية', labelEn: '🛠️ Hacks' },
];

export const ACTION_EMOJI: Record<ActionType, string> = {
  BUY: '🛒',
  REGISTER: '📝',
  DOWNLOAD: '📥',
  PAID_TASK: '💰',
};

export const REWARD_TYPES: { id: RewardType; labelAr: string; labelEn: string }[] = [
  { id: 'MOBILE_TOPUP', labelAr: '📱 تعبئة رصيد/إنترنت', labelEn: '📱 Mobile / Internet Top-up' },
  { id: 'GAME_RECHARGE', labelAr: '🎮 شحن ألعاب Free Fire/PUBG', labelEn: '🎮 Game Top-up (Free Fire/PUBG)' },
  { id: 'BANK_TRANSFER', labelAr: '🏦 تحويل بنكي/CIH', labelEn: '🏦 Bank Transfer / CIH' },
  { id: 'DIGITAL_PAYMENT', labelAr: '🪙 دفع رقمي PayPal/Binance', labelEn: '🪙 Digital Payment (PayPal/Binance)' },
];

export const REPORT_REASONS: { id: ReportReason; labelAr: string; labelEn: string }[] = [
  { id: 'INAPPROPRIATE_CONTENT', labelAr: '🚫 محتوى غير لائق أو مخالف', labelEn: '🚫 Inappropriate content' },
  { id: 'BROKEN_OR_SCAM_LINK', labelAr: '🔗 رابط احتيالي أو لا يعمل', labelEn: '🔗 Broken or scam link' },
  { id: 'IRRELEVANT_NOT_LIFE_HACK', labelAr: '⏳ فيديو لا يحل مشكلة يومية', labelEn: '⏳ Irrelevant / Not a life hack' },
];

export interface CreditPackage {
  id: string;
  titleAr: string;
  titleEn: string;
  subtitleAr: string;
  subtitleEn: string;
  clicksAdded: number;
  grantsVip: boolean;
  priceMad: number;
  priceUsd: number;
  isPopular?: boolean;
}

export const DEFAULT_CREDIT_PACKAGES: CreditPackage[] = [
  {
    id: 'pack_200',
    titleAr: 'باقة 200 نقرة',
    titleEn: '200 Clicks Pack',
    subtitleAr: 'مثالية لإطلاق منتجك الأول',
    subtitleEn: 'Ideal for launching your first product',
    clicksAdded: 200,
    grantsVip: false,
    priceMad: 20,
    priceUsd: 2,
  },
  {
    id: 'pack_1000',
    titleAr: 'باقة 1000 نقرة',
    titleEn: '1,000 Clicks Pack',
    subtitleAr: 'الأكثر توفيراً للنمو المستمر',
    subtitleEn: 'Best value for growing creators',
    clicksAdded: 1000,
    grantsVip: false,
    priceMad: 80,
    priceUsd: 8,
    isPopular: true,
  },
  {
    id: 'pack_vip',
    titleAr: 'باقة شهر مفتوح VIP',
    titleEn: 'VIP Unlimited Month',
    subtitleAr: 'نقرات غير محدودة لجميع فيديوهاتك',
    subtitleEn: 'Unlimited clicks across all your reels',
    clicksAdded: 0,
    grantsVip: true,
    priceMad: 150,
    priceUsd: 15,
  },
];

export interface PaymentTransferMethod {
  id: string;
  regionTagAr: string;
  regionTagEn: string;
  providerName: string;
  accountDetails: string;
}

export const DEFAULT_TRANSFER_METHODS: PaymentTransferMethod[] = [
  { id: 'cih_bank', regionTagAr: '🇲🇦 المغرب', regionTagEn: '🇲🇦 Morocco', providerName: 'CIH Bank (RIB)', accountDetails: '230 780 4412908211002300 45' },
  { id: 'cash_plus', regionTagAr: '🇲🇦 المغرب', regionTagEn: '🇲🇦 Morocco', providerName: 'Cash Plus', accountDetails: 'SolveReels • Ref: SR-MA-8841' },
  { id: 'paypal', regionTagAr: '🌍 دولي', regionTagEn: '🌍 International', providerName: 'PayPal', accountDetails: OFFICIAL_SUPPORT_EMAIL },
  { id: 'usdt_trc20', regionTagAr: '🌍 دولي', regionTagEn: '🌍 International', providerName: 'USDT (TRC20)', accountDetails: 'TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE' },
];

export interface TrustedDomainsConfig {
  storeDomains: string[];
  cpaOfferDomains: string[];
  officialAppDomains: string[];
  verifiedSiteDomains: string[];
}

export const EMPTY_TRUSTED_DOMAINS: TrustedDomainsConfig = {
  storeDomains: [],
  cpaOfferDomains: [],
  officialAppDomains: [],
  verifiedSiteDomains: [],
};

export interface AffiliateBanner {
  actionType: ActionType;
  productNameAr: string;
  productNameEn: string;
  descriptionAr: string;
  descriptionEn: string;
  priceUsd: number;
  url: string;
  realClicks: number;
  productImageUrl?: string;
  freeClicksLimit: number;
  isManuallyVerifiedStore: boolean;
  isEnabledByAdmin: boolean;
  rewardText: string;
  rewardType?: RewardType;
  advertiserContact: string;
  promoCode: string;
}

export interface ReelComment {
  id: string;
  authorUid: string;
  authorHandle: string;
  authorInitials: string;
  authorAvatarUrl: string;
  textAr: string;
  textEn: string;
  likesCount: number;
  likedByUids: string[];
  createdAtMillis: number;
}

export interface ReelVideo {
  id: string;
  creatorUid: string;
  creatorHandle: string;
  creatorDisplayName: string;
  creatorAvatarInitials: string;
  creatorAvatarUrl: string;
  isCreatorVerified: boolean;
  titleAr: string;
  titleEn: string;
  onVideoText: string;
  problemTagAr: string;
  problemTagEn: string;
  category: ReelCategory;
  durationSeconds: number;
  targetCountry: string;
  likesCount: number;
  sharesCount: number;
  commentsCount: number;
  viewsCount: number;
  accentHex: string;
  videoUrl: string;
  banner: AffiliateBanner | null;
  isPinned: boolean;
  isUnderReview: boolean;
  reportCount: number;
  createdAtMillis: number;
}

export interface GuideArticle {
  id: string;
  creatorUid: string;
  creatorHandle: string;
  creatorDisplayName: string;
  creatorAvatarInitials: string;
  creatorAvatarUrl: string;
  isCreatorVerified: boolean;
  title: string;
  coverImageUrl: string;
  content: string;
  seoSlug: string;
  seoMetaDescription: string;
  targetCountry: string;
  banner: AffiliateBanner | null;
  sharesCount: number;
  views: number;
  isPinned: boolean;
  isUnderReview: boolean;
  createdAtMillis: number;
}

export interface CreatorAccount {
  uid: string;
  handle: string;
  displayName: string;
  avatarInitials: string;
  avatarUrl: string;
  paidClicksBalance: number;
  viewsEarnings: number;
  totalViews: number;
  followersCount: number;
  isVip: boolean;
  isBanned: boolean;
  isVerified: boolean;
}

export interface UserPrivateProfile {
  uid: string;
  email: string;
  handle: string;
  displayName: string;
  avatarUrl: string;
  isAdmin: boolean;
  isSuperAdmin: boolean;
  likedVideoIds: string[];
  savedVideoIds: string[];
  clickedVideoIds: string[];
  reportedVideoIds: string[];
  followingUids: string[];
  uploadTimestamps: string[];
}

export interface CreatorNotification {
  id: string;
  recipientUid: string;
  recipientHandle: string;
  messageAr: string;
  messageEn: string;
  isRead: boolean;
  createdAtMillis: number;
}

export interface SupportRequest {
  id: string;
  creatorUid: string;
  creatorHandle: string;
  packageId: string;
  packageTitleAr: string;
  packageTitleEn: string;
  packagePriceLabel: string;
  message: string;
  receiptImageUrl: string;
  status: SupportRequestStatus;
  adminReply: string;
  createdAtMillis: number;
}

export interface WithdrawalRequest {
  id: string;
  creatorUid: string;
  creatorHandle: string;
  amountUsd: number;
  paymentMethod: WithdrawalMethod;
  fullName: string;
  accountOrWallet: string;
  attachmentImageUrl: string;
  paymentProofImageUrl: string;
  status: WithdrawalStatus;
  createdAtMillis: number;
}

export interface AdminChatThread {
  userId: string;
  userHandle: string;
  userDisplayName: string;
  userAvatarInitials: string;
  userAvatarUrl: string;
  lastMessageText: string;
  lastMessageHasImage: boolean;
  lastSenderUid: string;
  lastSenderRole: 'USER' | 'ADMIN';
  lastMessageAtMillis: number;
  unreadByAdmin: number;
  unreadByUser: number;
}

export interface AdminChatMessage {
  id: string;
  chatUserId: string;
  senderUid: string;
  senderRole: 'USER' | 'ADMIN';
  senderHandle: string;
  text: string;
  imageUrl: string;
  createdAtMillis: number;
}

export interface VideoReport {
  id: string;
  reelId: string;
  reporterUid: string;
  reason: ReportReason;
  createdAtMillis: number;
}

export const BUILT_IN_STORE_DOMAINS = [
  'amazon', 'amzn.to', 'aliexpress', 'jumia', 'temu', 'shein', 'ebay', 'noon', 'youcan.shop', 'myshopify.com',
];
export const BUILT_IN_CPA_OFFER_DOMAINS = [
  'cpagrip', 'gripfile', 'filestrue', 'dwnlds', 'verifysuper', 'unlockedfiles', 'ogads', 'adbluemedia', 'cpabuild', 'filelodge.net',
];
export const BUILT_IN_APP_DOMAINS = ['play.google.com', 'apps.apple.com'];
export const BUILT_IN_SITE_DOMAINS = ['youtube.com', 'youtu.be', 'wa.me', 't.me', 'fiverr.com', 'binance.com'];

export function getCountryByCode(code: string): TargetCountry {
  return TARGET_COUNTRIES.find((c) => c.code === code) || TARGET_COUNTRIES[0];
}

export function extractCleanHost(rawUrl: string): string {
  return rawUrl
    .trim()
    .toLowerCase()
    .replace(/^https?:\/\//, '')
    .split('/')[0]
    .split('?')[0]
    .split('#')[0]
    .replace(/^www\./, '');
}

export function normalizeTrustedDomainInput(raw: string): string {
  const cleaned = raw
    .trim()
    .toLowerCase()
    .replace(/^https?:\/\//, '')
    .split('/')[0]
    .split('?')[0]
    .split('#')[0]
    .split(':')[0]
    .replace(/^www\./, '')
    .replace(/^\.+|\.+$/g, '');
  if (!cleaned || cleaned.includes(' ') || cleaned.length > 100) return '';
  return /^[a-z0-9][a-z0-9.-]*[a-z0-9]$/.test(cleaned) ? cleaned : '';
}

export function isValidHttpsUrl(rawUrl: string): boolean {
  const trimmed = rawUrl.trim();
  if (!/^https:\/\//i.test(trimmed) || trimmed.includes(' ') || trimmed.length <= 10) return false;
  const host = extractCleanHost(trimmed);
  return host.includes('.') && !host.startsWith('.') && !host.endsWith('.');
}

function matchesDomainRule(host: string, rawRule: string): boolean {
  const rule = rawRule.trim().toLowerCase().replace(/^www\./, '').replace(/^\.+|\.+$/g, '');
  if (!host || !rule) return false;
  if (rule.includes('.')) {
    return host === rule || host.endsWith(`.${rule}`);
  }
  const labels = host.split('.');
  return labels.length >= 2 && labels.slice(0, -1).some((l) => l === rule);
}

export function isVerifiedStatus(status: VerificationStatus): boolean {
  return (
    status === 'VERIFIED_STORE' ||
    status === 'VERIFIED_CPA_OFFER' ||
    status === 'VERIFIED_APP' ||
    status === 'VERIFIED_SITE'
  );
}

export function isRewardsTaskTag(rawTag: string): boolean {
  const n = rawTag.trim().toLowerCase();
  if (!n) return false;
  return n.includes('مهام') || n.includes('مكاف') || n.includes('cpa') || n.includes('reward') || n.includes('task');
}

export function verifyAffiliateUrl(
  rawUrl: string,
  customDomains: TrustedDomainsConfig = EMPTY_TRUSTED_DOMAINS
): VerificationStatus {
  const trimmed = rawUrl.trim();
  if (!trimmed) return 'EXTERNAL_LINK';
  if (!isValidHttpsUrl(trimmed)) return 'INVALID_PROTOCOL';
  const host = extractCleanHost(trimmed);
  if ([...BUILT_IN_STORE_DOMAINS, ...customDomains.storeDomains].some((r) => matchesDomainRule(host, r))) {
    return 'VERIFIED_STORE';
  }
  if ([...BUILT_IN_CPA_OFFER_DOMAINS, ...customDomains.cpaOfferDomains].some((r) => matchesDomainRule(host, r))) {
    return 'VERIFIED_CPA_OFFER';
  }
  if ([...BUILT_IN_APP_DOMAINS, ...customDomains.officialAppDomains].some((r) => matchesDomainRule(host, r))) {
    return 'VERIFIED_APP';
  }
  if ([...BUILT_IN_SITE_DOMAINS, ...customDomains.verifiedSiteDomains].some((r) => matchesDomainRule(host, r))) {
    return 'VERIFIED_SITE';
  }
  return 'EXTERNAL_LINK';
}

export function resolveBannerVerificationStatus(
  banner: AffiliateBanner,
  customDomains: TrustedDomainsConfig = EMPTY_TRUSTED_DOMAINS,
  tagText = ''
): VerificationStatus {
  if (banner.isManuallyVerifiedStore) return 'VERIFIED_STORE';
  if (banner.actionType === 'PAID_TASK' || isRewardsTaskTag(tagText)) return 'VERIFIED_CPA_OFFER';
  return verifyAffiliateUrl(banner.url, customDomains);
}

export function resolveSmartAmazonUrl(rawUrl: string, selectedCountryCode: string): string {
  const trimmed = rawUrl.trim();
  if (!trimmed) return trimmed;
  const normalized = /^https?:\/\//i.test(trimmed) ? trimmed : `https://${trimmed}`;
  const host = extractCleanHost(normalized);
  if (!['amazon.com', 'amzn.to'].includes(host)) return normalized;
  const country = getCountryByCode(selectedCountryCode);
  const targetDomain = country.amazonDomain || 'amazon.com';
  const afterScheme = normalized.replace(/^https?:\/\//i, '');
  const idx = afterScheme.search(/[/?#]/);
  const suffix = idx >= 0 ? afterScheme.slice(idx) : '';
  return `https://${targetDomain}${suffix}`;
}

export function formatLocalPrice(priceUsd: number, selectedCountryCode: string, itemCountryCode: string): string {
  const displayCode = selectedCountryCode !== 'ALL' ? selectedCountryCode : itemCountryCode !== 'ALL' ? itemCountryCode : 'US';
  const country = getCountryByCode(displayCode);
  const converted = priceUsd * country.usdRate;
  return country.decimalPlaces === 2
    ? `${converted.toFixed(2)} ${country.currencyCode}`
    : `${Math.round(converted)} ${country.currencyCode}`;
}

export function formatCompactCount(count: number): string {
  if (count >= 1_000_000) return `${(count / 1_000_000).toFixed(1)}M`;
  if (count >= 1_000) return `${(count / 1_000).toFixed(1)}K`;
  return String(Math.max(0, Math.floor(count)));
}

export function formatUsdEarnings(amount: number): string {
  return `$${Math.max(0, amount).toFixed(3)}`;
}

export function roundUsdEarnings(amount: number): number {
  return Math.round(Math.max(0, amount) * 10000) / 10000;
}

export function calculateEarningsPerView(ratePer1000: number): number {
  return roundUsdEarnings(Math.min(100, Math.max(0, ratePer1000)) / 1000);
}

export function isSuperAdminEmail(email?: string | null, verified = false): boolean {
  return verified && (email || '').trim().toLowerCase() === ADMIN_EMAIL;
}

export function isBannerAvailableToViewers(banner: AffiliateBanner | null, creator?: CreatorAccount): boolean {
  if (!banner || !banner.isEnabledByAdmin) return false;
  if (banner.realClicks < banner.freeClicksLimit) return true;
  if (creator?.isVip) return true;
  return (creator?.paidClicksBalance || 0) > 0;
}

export function rankReelsForFeed(
  videos: ReelVideo[],
  feedTab: ReelsFeedTab,
  selectedCountry: string,
  selectedCategory: ReelCategory,
  followedUids: Set<string>,
  includeUnderReview = false
): ReelVideo[] {
  return videos
    .filter((v) => {
      if (!includeUnderReview && v.isUnderReview) return false;
      const countryOk = selectedCountry === 'ALL' || v.targetCountry === selectedCountry || v.targetCountry === 'ALL';
      const categoryOk = selectedCategory === 'ALL' || v.category === selectedCategory;
      const followOk = feedTab === 'FOR_YOU' || (v.creatorUid && followedUids.has(v.creatorUid));
      return countryOk && categoryOk && followOk;
    })
    .sort((a, b) => {
      if (a.isPinned !== b.isPinned) return a.isPinned ? -1 : 1;
      if (feedTab === 'FOR_YOU') {
        if (b.likesCount !== a.likesCount) return b.likesCount - a.likesCount;
        if (b.viewsCount !== a.viewsCount) return b.viewsCount - a.viewsCount;
      }
      return b.createdAtMillis - a.createdAtMillis;
    });
}

export function normalizeCreatorHandle(raw: string, fallback = '@creator'): string {
  const cleaned = raw
    .trim()
    .replace(/^@+/, '')
    .replace(/\s+/g, '_')
    .replace(/@/g, '')
    .toLowerCase()
    .slice(0, 48);
  return cleaned.length >= 2 ? `@${cleaned}` : fallback;
}

export function deriveAvatarInitials(displayName: string, handle: string): string {
  const fromName = displayName.trim().replace(/[^\p{L}\p{N}]/gu, '').slice(0, 2).toUpperCase();
  if (fromName) return fromName;
  const fromHandle = handle.trim().replace(/^@+/, '').replace(/[^\p{L}\p{N}]/gu, '').slice(0, 2).toUpperCase();
  return fromHandle || 'SR';
}

export function generateSeoSlug(title: string, fallbackId = 'guide'): string {
  const normalized = title
    .trim()
    .toLowerCase()
    .replace(/[^\p{L}\p{N}\s-]/gu, '')
    .replace(/[\s_-]+/g, '-')
    .replace(/^-+|-+$/g, '')
    .slice(0, 80)
    .replace(/^-+|-+$/g, '');
  if (normalized.length >= 2) return normalized;
  return fallbackId.trim().toLowerCase().replace(/[^a-z0-9-]/g, '-').slice(0, 80) || 'guide';
}

export function generateSeoMetaDescription(content: string, maxLen = 155): string {
  const single = content.replace(/\s+/g, ' ').trim();
  if (single.length <= maxLen) return single;
  const cut = single.slice(0, maxLen - 1);
  const idx = cut.lastIndexOf(' ');
  const clean = idx > maxLen / 2 ? cut.slice(0, idx) : cut;
  return `${clean.replace(/[\s,.،;:]+$/, '')}…`;
}

export function splitGuideParagraphs(content: string): string[] {
  const paras = content.split(/\n{2,}/).map((p) => p.trim()).filter(Boolean);
  if (paras.length > 0) return paras;
  return content.split('\n').map((l) => l.trim()).filter(Boolean);
}

export function formatShortDate(millis: number, language: AppLanguage): string {
  if (!millis) return '';
  const diff = Math.max(0, Date.now() - millis);
  const mins = Math.floor(diff / 60000);
  const hrs = Math.floor(mins / 60);
  const days = Math.floor(hrs / 24);
  if (mins < 2) return language === 'AR' ? 'الآن' : 'Just now';
  if (mins < 60) return language === 'AR' ? `منذ ${mins} د` : `${mins}m ago`;
  if (hrs < 24) return language === 'AR' ? `منذ ${hrs} س` : `${hrs}h ago`;
  if (days < 7) return language === 'AR' ? `منذ ${days} ي` : `${days}d ago`;
  return new Date(millis).toLocaleDateString(language === 'AR' ? 'ar' : 'en-US', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  });
}

export function buildProfileShareUrl(handle: string): string {
  const clean = handle.trim().replace(/^@+/, '');
  const base = `${window.location.origin}${window.location.pathname}`;
  return `${base}?profile=${encodeURIComponent(clean)}`;
}

export function buildGuideShareUrl(slug: string): string {
  const clean = slug.trim().replace(/^\/+|\/+$/g, '');
  const base = `${window.location.origin}${window.location.pathname}`;
  return `${base}?guide=${encodeURIComponent(clean)}`;
}

export function optimizeCloudinaryVideoUrl(url: string): string {
  const t = url.trim();
  if (!t || t.includes('/video/upload/q_auto,f_auto/')) return t;
  return t.includes('/video/upload/') ? t.replace('/video/upload/', '/video/upload/q_auto,f_auto/') : t;
}

const COMMENT_LINK_REGEX =
  /(https?:\/\/\S*|\bhttps?\b|www\.\S*|\bwww\b|\b(bit\.ly|amzn\.to|tinyurl\.com|goo\.gl|youtu\.be|t\.co)\b(\/\S*)?|\b[a-z0-9-]+\.(com|ma|net|org|io|sa|ae|fr|de|es|it|uk|ca|eg|tr|co|me|tv|app|xyz|info|biz)\b(\/\S*)?)/i;

const PROFANITY_WORDS = [
  'fuck', 'shit', 'bitch', 'asshole', 'bastard', 'idiot', 'stupid', 'moron', 'scam', 'trash', 'loser',
  'غبي', 'احمق', 'تافه', 'حقير', 'سافل', 'منحط', 'كلب', 'حمار', 'لعنه', 'يلعن', 'نصاب', 'كذاب', 'وقح', 'زباله',
];

export function validateCommentText(rawText: string): 'VALID' | 'EMPTY' | 'BLOCKED_LINK' | 'BLOCKED_PROFANITY' {
  const trimmed = rawText.trim();
  if (!trimmed) return 'EMPTY';
  const lower = trimmed.toLowerCase();
  if (lower.includes('http://') || lower.includes('https://') || lower.includes('www.') || COMMENT_LINK_REGEX.test(lower)) {
    return 'BLOCKED_LINK';
  }
  const normalized = lower
    .replace(/[\u064B-\u065F\u0670]/g, '')
    .replace(/[أإآ]/g, 'ا')
    .replace(/ة/g, 'ه')
    .replace(/ى/g, 'ي');
  const tokens = normalized.split(/[\s.,!?;:()\[\]{}"'`~@#$%^&*+=<>\/\\|-]+/).filter(Boolean);
  if (tokens.some((tok) => PROFANITY_WORDS.some((bad) => tok === bad || tok.includes(bad)))) {
    return 'BLOCKED_PROFANITY';
  }
  return 'VALID';
}

export function getOrCreateDeviceId(): string {
  const key = 'solvereels_device_id';
  try {
    let existing = localStorage.getItem(key);
    if (!existing) {
      existing = `web_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`;
      localStorage.setItem(key, existing);
    }
    return existing;
  } catch {
    return `web_session_${Date.now()}`;
  }
}

export const ACCENT_COLORS = ['#00E5C3', '#FF4D67', '#FFB020', '#6366F1', '#10B981', '#EC4899'];
