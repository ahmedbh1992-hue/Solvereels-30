import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  onSnapshot,
  orderBy,
  query,
  runTransaction,
  serverTimestamp,
  setDoc,
  Timestamp,
  updateDoc,
  where,
  writeBatch,
  increment,
  arrayUnion,
  arrayRemove,
  DocumentData,
  DocumentSnapshot,
} from 'firebase/firestore';
import { db } from './firebase';
import {
  ACCENT_COLORS,
  ADMIN_EMAIL,
  ActionType,
  AdminChatMessage,
  AdminChatThread,
  AffiliateBanner,
  AUTO_HIDE_REPORT_THRESHOLD,
  calculateEarningsPerView,
  CreatorAccount,
  CreatorNotification,
  CreditPackage,
  DEFAULT_RATE_PER_1000_VIEWS_USD,
  deriveAvatarInitials,
  EMPTY_TRUSTED_DOMAINS,
  generateSeoMetaDescription,
  generateSeoSlug,
  GuideArticle,
  isSuperAdminEmail,
  normalizeCreatorHandle,
  ReelCategory,
  ReelComment,
  ReelVideo,
  ReportReason,
  RewardType,
  roundUsdEarnings,
  SupportRequest,
  TrustedDomainsConfig,
  UserPrivateProfile,
  VideoReport,
  WithdrawalMethod,
  WithdrawalRequest,
} from '../types/models';

function toMillis(val: unknown): number {
  if (val instanceof Timestamp) return val.toMillis();
  if (val && typeof val === 'object' && 'toMillis' in val && typeof (val as { toMillis: () => number }).toMillis === 'function') {
    return (val as { toMillis: () => number }).toMillis();
  }
  if (typeof val === 'number') return val;
  return 0;
}

function parseBanner(raw: unknown): AffiliateBanner | null {
  if (!raw || typeof raw !== 'object') return null;
  const m = raw as Record<string, unknown>;
  const actionTypeRaw = String(m.actionType || 'BUY');
  const actionType: ActionType = (['BUY', 'REGISTER', 'DOWNLOAD', 'PAID_TASK'].includes(actionTypeRaw)
    ? actionTypeRaw
    : 'BUY') as ActionType;
  const rewardTypeRaw = m.rewardType ? String(m.rewardType) : undefined;
  const rewardType =
    rewardTypeRaw && ['MOBILE_TOPUP', 'GAME_RECHARGE', 'BANK_TRANSFER', 'DIGITAL_PAYMENT'].includes(rewardTypeRaw)
      ? (rewardTypeRaw as RewardType)
      : undefined;
  return {
    actionType,
    productNameAr: String(m.productNameAr || ''),
    productNameEn: String(m.productNameEn || ''),
    descriptionAr: String(m.descriptionAr || ''),
    descriptionEn: String(m.descriptionEn || ''),
    priceUsd: Number(m.priceUsd || 0),
    url: String(m.url || ''),
    realClicks: Number(m.realClicks || 0),
    productImageUrl: m.productImageUrl ? String(m.productImageUrl) : undefined,
    freeClicksLimit: Number(m.freeClicksLimit || 25),
    isManuallyVerifiedStore: Boolean(m.manuallyVerifiedStore),
    isEnabledByAdmin: m.enabledByAdmin !== false,
    rewardText: String(m.rewardText || ''),
    rewardType,
    advertiserContact: String(m.advertiserContact || ''),
    promoCode: String(m.promoCode || ''),
  };
}

function buildNewBannerMap(banner: AffiliateBanner): Record<string, unknown> {
  const m: Record<string, unknown> = {
    actionType: banner.actionType,
    productNameAr: (banner.productNameAr.trim() || banner.productNameEn.trim() || 'Offer').slice(0, 150),
    productNameEn: (banner.productNameEn.trim() || banner.productNameAr.trim() || 'Offer').slice(0, 150),
    descriptionAr: banner.descriptionAr.trim().slice(0, 300),
    descriptionEn: banner.descriptionEn.trim().slice(0, 300),
    priceUsd: Math.max(0, Number(banner.priceUsd || 0)),
    url: banner.url.trim().slice(0, 1000),
    realClicks: 0,
    freeClicksLimit: 25,
    manuallyVerifiedStore: false,
    enabledByAdmin: true,
    rewardText: banner.rewardText.trim().slice(0, 300),
    advertiserContact: banner.advertiserContact.trim().slice(0, 200),
  };
  if (banner.productImageUrl?.trim()) m.productImageUrl = banner.productImageUrl.trim().slice(0, 1000);
  if (banner.rewardType) m.rewardType = banner.rewardType;
  if (banner.promoCode.trim()) m.promoCode = banner.promoCode.trim().slice(0, 40);
  return m;
}

function buildPreservedBannerMap(
  incoming: AffiliateBanner,
  existing?: Record<string, unknown> | null
): Record<string, unknown> {
  const m: Record<string, unknown> = {
    actionType: incoming.actionType,
    productNameAr: (incoming.productNameAr.trim() || 'Offer').slice(0, 150),
    productNameEn: (incoming.productNameEn.trim() || 'Offer').slice(0, 150),
    descriptionAr: incoming.descriptionAr.trim().slice(0, 300),
    descriptionEn: incoming.descriptionEn.trim().slice(0, 300),
    priceUsd: Math.max(0, Number(incoming.priceUsd || 0)),
    url: incoming.url.trim().slice(0, 1000),
    realClicks: existing ? Number(existing.realClicks || 0) : 0,
    freeClicksLimit: existing ? Number(existing.freeClicksLimit || 25) : 25,
    manuallyVerifiedStore: existing ? Boolean(existing.manuallyVerifiedStore) : false,
    enabledByAdmin: existing ? existing.enabledByAdmin !== false : true,
    rewardText: incoming.rewardText.trim().slice(0, 300),
    advertiserContact: incoming.advertiserContact.trim().slice(0, 200),
  };
  const img = incoming.productImageUrl?.trim() || (existing?.productImageUrl ? String(existing.productImageUrl).trim() : '');
  if (img) m.productImageUrl = img.slice(0, 1000);
  if (incoming.rewardType) m.rewardType = incoming.rewardType;
  if (incoming.promoCode.trim()) m.promoCode = incoming.promoCode.trim().slice(0, 40);
  return m;
}

function mapReel(snap: DocumentSnapshot<DocumentData>): ReelVideo {
  const d = snap.data() || {};
  const catRaw = String(d.category || 'HACKS');
  const category: ReelCategory = (['ALL', 'HOME', 'TECH', 'CARS', 'HACKS'].includes(catRaw) ? catRaw : 'HACKS') as ReelCategory;
  const accentNum = typeof d.accentHex === 'number' ? (d.accentHex & 0xffffff).toString(16).padStart(6, '0') : '00E5C3';
  return {
    id: snap.id,
    creatorUid: String(d.creatorUid || ''),
    creatorHandle: String(d.creatorHandle || '@creator'),
    creatorDisplayName: String(d.creatorDisplayName || ''),
    creatorAvatarInitials: String(d.creatorAvatarInitials || 'SR'),
    creatorAvatarUrl: String(d.creatorAvatarUrl || ''),
    isCreatorVerified: Boolean(d.creatorVerified),
    titleAr: String(d.titleAr || ''),
    titleEn: String(d.titleEn || ''),
    onVideoText: String(d.onVideoText || ''),
    problemTagAr: String(d.problemTagAr || ''),
    problemTagEn: String(d.problemTagEn || ''),
    category,
    durationSeconds: Number(d.durationSeconds || 15),
    targetCountry: String(d.targetCountry || 'ALL'),
    likesCount: Number(d.likesCount || 0),
    sharesCount: Number(d.sharesCount || 0),
    commentsCount: Number(d.commentsCount || 0),
    viewsCount: Number(d.viewsCount || 0),
    accentHex: `#${accentNum}`,
    videoUrl: String(d.videoUrl || ''),
    banner: parseBanner(d.banner),
    isPinned: Boolean(d.pinned),
    isUnderReview: Boolean(d.underReview),
    reportCount: Number(d.reportCount || 0),
    createdAtMillis: toMillis(d.createdAt),
  };
}

function mapGuide(snap: DocumentSnapshot<DocumentData>): GuideArticle {
  const d = snap.data() || {};
  const title = String(d.title || '');
  const content = String(d.content || '');
  return {
    id: snap.id,
    creatorUid: String(d.creatorUid || ''),
    creatorHandle: String(d.creatorHandle || '@creator'),
    creatorDisplayName: String(d.creatorDisplayName || ''),
    creatorAvatarInitials: String(d.creatorAvatarInitials || 'SR'),
    creatorAvatarUrl: String(d.creatorAvatarUrl || ''),
    isCreatorVerified: Boolean(d.creatorVerified),
    title,
    coverImageUrl: String(d.coverImageUrl || ''),
    content,
    seoSlug: String(d.seoSlug || generateSeoSlug(title, snap.id)),
    seoMetaDescription: String(d.seoMetaDescription || generateSeoMetaDescription(content)),
    targetCountry: String(d.targetCountry || 'ALL'),
    banner: parseBanner(d.banner),
    sharesCount: Number(d.sharesCount || 0),
    views: Number(d.views || 0),
    isPinned: Boolean(d.pinned),
    isUnderReview: Boolean(d.underReview),
    createdAtMillis: toMillis(d.createdAt),
  };
}

function mapCreator(snap: DocumentSnapshot<DocumentData>): CreatorAccount {
  const d = snap.data() || {};
  return {
    uid: snap.id,
    handle: String(d.handle || '@creator'),
    displayName: String(d.displayName || d.handle || '@creator'),
    avatarInitials: String(d.avatarInitials || 'SR'),
    avatarUrl: String(d.avatarUrl || ''),
    paidClicksBalance: Number(d.paidClicksBalance || 0),
    viewsEarnings: Number(d.viewsEarnings || 0),
    totalViews: Number(d.totalViews || 0),
    followersCount: Number(d.followersCount || 0),
    isVip: Boolean(d.vip),
    isBanned: Boolean(d.banned),
    isVerified: Boolean(d.verified),
  };
}

function mapUser(snap: DocumentSnapshot<DocumentData>): UserPrivateProfile {
  const d = snap.data() || {};
  const email = String(d.email || '');
  const isSuper = email.trim().toLowerCase() === ADMIN_EMAIL;
  return {
    uid: snap.id,
    email,
    handle: String(d.handle || '@creator'),
    displayName: String(d.displayName || ''),
    avatarUrl: String(d.avatarUrl || ''),
    isAdmin: isSuper || Boolean(d.isAdmin),
    isSuperAdmin: isSuper,
    likedVideoIds: Array.isArray(d.likedVideoIds) ? d.likedVideoIds.map(String) : [],
    savedVideoIds: Array.isArray(d.savedVideoIds) ? d.savedVideoIds.map(String) : [],
    clickedVideoIds: Array.isArray(d.clickedVideoIds) ? d.clickedVideoIds.map(String) : [],
    reportedVideoIds: Array.isArray(d.reportedVideoIds) ? d.reportedVideoIds.map(String) : [],
    followingUids: Array.isArray(d.followingUids) ? d.followingUids.map(String) : [],
    uploadTimestamps: Array.isArray(d.uploadTimestamps) ? d.uploadTimestamps.map(String) : [],
  };
}

// ---------- Bootstrap ----------
export async function ensureUserAndCreatorBootstrap(
  uid: string,
  email: string,
  displayName?: string | null,
  photoUrl?: string | null
): Promise<void> {
  const userRef = doc(db, 'users', uid);
  const creatorRef = doc(db, 'creators', uid);
  const cleanEmail = email.trim();
  const baseHandle = normalizeCreatorHandle(displayName || cleanEmail.split('@')[0] || 'creator');
  const cleanDisplay = (displayName?.trim() || baseHandle).slice(0, 100);
  const initials = deriveAvatarInitials(cleanDisplay, baseHandle);
  const avatar = (photoUrl || '').trim().slice(0, 1000);

  const [uSnap, cSnap] = await Promise.all([getDoc(userRef), getDoc(creatorRef)]);
  const batch = writeBatch(db);
  let dirty = false;

  if (!uSnap.exists()) {
    const payload: Record<string, unknown> = {
      uid,
      email: cleanEmail,
      handle: baseHandle,
      displayName: cleanDisplay,
      isAdmin: false,
      likedVideoIds: [],
      savedVideoIds: [],
      clickedVideoIds: [],
      reportedVideoIds: [],
      followingUids: [],
      uploadTimestamps: [],
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };
    if (avatar) payload.avatarUrl = avatar;
    batch.set(userRef, payload);
    dirty = true;
  }

  if (!cSnap.exists()) {
    const payload: Record<string, unknown> = {
      uid,
      handle: baseHandle,
      displayName: cleanDisplay,
      avatarInitials: initials,
      paidClicksBalance: 0,
      vip: false,
      banned: false,
      verified: false,
      publicVisible: true,
      viewsEarnings: 0.0,
      totalViews: 0,
      followersCount: 0,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };
    if (avatar) payload.avatarUrl = avatar;
    batch.set(creatorRef, payload);
    dirty = true;
  }

  if (dirty) await batch.commit();
}

// ---------- Subscriptions ----------
export function subscribeReels(isAdmin: boolean, cb: (reels: ReelVideo[]) => void) {
  const col = collection(db, 'reels');
  const q = isAdmin ? query(col, orderBy('createdAt', 'desc')) : query(col, where('underReview', '==', false));
  return onSnapshot(
    q,
    (snap) => {
      const items = snap.docs.map(mapReel).sort((a, b) => b.createdAtMillis - a.createdAtMillis);
      cb(items);
    },
    (err) => console.warn('Reels listener error:', err.message)
  );
}

export function subscribeGuides(isAdmin: boolean, cb: (guides: GuideArticle[]) => void) {
  const col = collection(db, 'guides');
  const q = isAdmin ? query(col, orderBy('createdAt', 'desc')) : query(col, where('underReview', '==', false));
  return onSnapshot(
    q,
    (snap) => {
      const items = snap.docs.map(mapGuide).sort((a, b) => b.createdAtMillis - a.createdAtMillis);
      cb(items);
    },
    (err) => console.warn('Guides listener error:', err.message)
  );
}

export function subscribeCreators(cb: (creators: CreatorAccount[]) => void) {
  const q = query(collection(db, 'creators'), where('publicVisible', '==', true));
  return onSnapshot(
    q,
    (snap) => cb(snap.docs.map(mapCreator)),
    (err) => console.warn('Creators listener error:', err.message)
  );
}

export function subscribeUserProfile(uid: string, cb: (profile: UserPrivateProfile | null) => void) {
  return onSnapshot(
    doc(db, 'users', uid),
    (snap) => cb(snap.exists() ? mapUser(snap) : null),
    () => cb(null)
  );
}

export function subscribeTrustedDomains(cb: (cfg: TrustedDomainsConfig) => void) {
  return onSnapshot(
    doc(db, 'app_config', 'trusted_domains'),
    (snap) => {
      if (!snap.exists()) {
        cb(EMPTY_TRUSTED_DOMAINS);
        return;
      }
      const d = snap.data();
      cb({
        storeDomains: Array.isArray(d.storeDomains) ? d.storeDomains.map(String) : [],
        cpaOfferDomains: Array.isArray(d.cpaOfferDomains) ? d.cpaOfferDomains.map(String) : [],
        officialAppDomains: Array.isArray(d.officialAppDomains) ? d.officialAppDomains.map(String) : [],
        verifiedSiteDomains: Array.isArray(d.verifiedSiteDomains) ? d.verifiedSiteDomains.map(String) : [],
      });
    },
    () => cb(EMPTY_TRUSTED_DOMAINS)
  );
}

export function subscribeMonetizationRate(cb: (rate: number) => void) {
  return onSnapshot(
    doc(db, 'app_config', 'monetization'),
    (snap) => {
      const val = snap.exists() ? Number(snap.data().ratePer1000ViewsUsd) : DEFAULT_RATE_PER_1000_VIEWS_USD;
      cb(Number.isFinite(val) && val >= 0 ? val : DEFAULT_RATE_PER_1000_VIEWS_USD);
    },
    () => cb(DEFAULT_RATE_PER_1000_VIEWS_USD)
  );
}

export function subscribeNotifications(uid: string, isAdmin: boolean, cb: (list: CreatorNotification[]) => void) {
  const col = collection(db, 'notifications');
  const q = isAdmin ? query(col) : query(col, where('recipientUid', '==', uid));
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs
        .map((s) => {
          const d = s.data();
          return {
            id: s.id,
            recipientUid: String(d.recipientUid || ''),
            recipientHandle: String(d.recipientHandle || ''),
            messageAr: String(d.messageAr || ''),
            messageEn: String(d.messageEn || ''),
            isRead: Boolean(d.read),
            createdAtMillis: toMillis(d.createdAt),
          };
        })
        .sort((a, b) => b.createdAtMillis - a.createdAtMillis);
      cb(list);
    },
    () => cb([])
  );
}

export function subscribeComments(reelId: string, cb: (comments: ReelComment[]) => void) {
  const q = query(collection(db, 'reels', reelId, 'comments'), orderBy('createdAt', 'desc'));
  return onSnapshot(
    q,
    (snap) => {
      cb(
        snap.docs.map((s) => {
          const d = s.data();
          return {
            id: s.id,
            authorUid: String(d.authorUid || ''),
            authorHandle: String(d.authorHandle || '@user'),
            authorInitials: String(d.authorInitials || 'SR'),
            authorAvatarUrl: String(d.authorAvatarUrl || ''),
            textAr: String(d.textAr || ''),
            textEn: String(d.textEn || ''),
            likesCount: Number(d.likesCount || 0),
            likedByUids: Array.isArray(d.likedByUids) ? d.likedByUids.map(String) : [],
            createdAtMillis: toMillis(d.createdAt),
          };
        })
      );
    },
    () => cb([])
  );
}

export function subscribeAdminChatMessages(userId: string, cb: (msgs: AdminChatMessage[]) => void) {
  const q = query(collection(db, 'admin_chats', userId, 'messages'), orderBy('createdAt', 'asc'));
  return onSnapshot(
    q,
    (snap) => {
      cb(
        snap.docs.map((s) => {
          const d = s.data();
          return {
            id: s.id,
            chatUserId: String(d.chatUserId || userId),
            senderUid: String(d.senderUid || ''),
            senderRole: d.senderRole === 'ADMIN' ? 'ADMIN' : 'USER',
            senderHandle: String(d.senderHandle || ''),
            text: String(d.text || ''),
            imageUrl: String(d.imageUrl || ''),
            createdAtMillis: toMillis(d.createdAt),
          };
        })
      );
    },
    () => cb([])
  );
}

export function subscribeAdminChatThreads(cb: (threads: AdminChatThread[]) => void) {
  const q = query(collection(db, 'admin_chats'), orderBy('lastMessageAt', 'desc'));
  return onSnapshot(
    q,
    (snap) => {
      cb(
        snap.docs.map((s) => {
          const d = s.data();
          return {
            userId: s.id,
            userHandle: String(d.userHandle || '@user'),
            userDisplayName: String(d.userDisplayName || d.userHandle || '@user'),
            userAvatarInitials: String(d.userAvatarInitials || 'SR'),
            userAvatarUrl: String(d.userAvatarUrl || ''),
            lastMessageText: String(d.lastMessageText || ''),
            lastMessageHasImage: Boolean(d.lastMessageHasImage),
            lastSenderUid: String(d.lastSenderUid || ''),
            lastSenderRole: d.lastSenderRole === 'ADMIN' ? 'ADMIN' : 'USER',
            lastMessageAtMillis: toMillis(d.lastMessageAt),
            unreadByAdmin: Number(d.unreadByAdmin || 0),
            unreadByUser: Number(d.unreadByUser || 0),
          };
        })
      );
    },
    () => cb([])
  );
}

export function subscribeWithdrawals(uid: string, isAdmin: boolean, cb: (list: WithdrawalRequest[]) => void) {
  const col = collection(db, 'withdrawal_requests');
  const q = isAdmin ? query(col) : query(col, where('creatorUid', '==', uid));
  return onSnapshot(
    q,
    (snap) => {
      cb(
        snap.docs
          .map((s) => {
            const d = s.data();
            return {
              id: s.id,
              creatorUid: String(d.creatorUid || ''),
              creatorHandle: String(d.creatorHandle || ''),
              amountUsd: Number(d.amountUsd || 0),
              paymentMethod: (d.paymentMethod === 'GLOBAL_USDT_BINANCE'
                ? 'GLOBAL_USDT_BINANCE'
                : 'MOROCCO_CIH_CASHPLUS') as WithdrawalMethod,
              fullName: String(d.fullName || ''),
              accountOrWallet: String(d.accountOrWallet || ''),
              attachmentImageUrl: String(d.attachmentImageUrl || ''),
              paymentProofImageUrl: String(d.paymentProofImageUrl || ''),
              status: d.status === 'PAID' ? 'PAID' : 'PENDING',
              createdAtMillis: toMillis(d.createdAt),
            } as WithdrawalRequest;
          })
          .sort((a, b) => b.createdAtMillis - a.createdAtMillis)
      );
    },
    () => cb([])
  );
}

export function subscribeSupportRequests(uid: string, isAdmin: boolean, cb: (list: SupportRequest[]) => void) {
  const col = collection(db, 'support_requests');
  const q = isAdmin ? query(col) : query(col, where('creatorUid', '==', uid));
  return onSnapshot(
    q,
    (snap) => {
      cb(
        snap.docs
          .map((s) => {
            const d = s.data();
            return {
              id: s.id,
              creatorUid: String(d.creatorUid || ''),
              creatorHandle: String(d.creatorHandle || ''),
              packageId: String(d.packageId || ''),
              packageTitleAr: String(d.packageTitleAr || ''),
              packageTitleEn: String(d.packageTitleEn || ''),
              packagePriceLabel: String(d.packagePriceLabel || ''),
              message: String(d.message || ''),
              receiptImageUrl: String(d.receiptImageUrl || ''),
              status: (['PENDING', 'REPLIED', 'FULFILLED'].includes(String(d.status))
                ? String(d.status)
                : 'PENDING') as SupportRequest['status'],
              adminReply: String(d.adminReply || ''),
              createdAtMillis: toMillis(d.createdAt),
            };
          })
          .sort((a, b) => b.createdAtMillis - a.createdAtMillis)
      );
    },
    () => cb([])
  );
}

export function subscribeAllUsersForSuperAdmin(cb: (users: UserPrivateProfile[]) => void) {
  return onSnapshot(
    collection(db, 'users'),
    (snap) => cb(snap.docs.map(mapUser)),
    () => cb([])
  );
}

export function subscribeReports(cb: (reports: VideoReport[]) => void) {
  return onSnapshot(
    collection(db, 'reports'),
    (snap) => {
      cb(
        snap.docs.map((s) => {
          const d = s.data();
          return {
            id: s.id,
            reelId: String(d.reelId || ''),
            reporterUid: String(d.reporterUid || ''),
            reason: (d.reason || 'INAPPROPRIATE_CONTENT') as ReportReason,
            createdAtMillis: toMillis(d.createdAt),
          };
        })
      );
    },
    () => cb([])
  );
}

// ---------- Actions ----------
export async function toggleLikeReel(uid: string, reelId: string): Promise<boolean> {
  return runTransaction(db, async (tx) => {
    const userRef = doc(db, 'users', uid);
    const reelRef = doc(db, 'reels', reelId);
    const [uSnap, rSnap] = await Promise.all([tx.get(userRef), tx.get(reelRef)]);
    if (!uSnap.exists() || !rSnap.exists()) return false;
    const liked: string[] = Array.isArray(uSnap.data().likedVideoIds) ? uSnap.data().likedVideoIds : [];
    const currentLikes = Number(rSnap.data().likesCount || 0);
    const nowLiked = !liked.includes(reelId);
    tx.update(userRef, {
      likedVideoIds: nowLiked ? arrayUnion(reelId) : arrayRemove(reelId),
      updatedAt: serverTimestamp(),
    });
    tx.update(reelRef, {
      likesCount: Math.max(0, currentLikes + (nowLiked ? 1 : -1)),
      updatedAt: serverTimestamp(),
    });
    return nowLiked;
  });
}

export async function toggleSaveReel(uid: string, reelId: string): Promise<boolean> {
  const userRef = doc(db, 'users', uid);
  const uSnap = await getDoc(userRef);
  if (!uSnap.exists()) return false;
  const saved: string[] = Array.isArray(uSnap.data().savedVideoIds) ? uSnap.data().savedVideoIds : [];
  const nowSaved = !saved.includes(reelId);
  await updateDoc(userRef, {
    savedVideoIds: nowSaved ? arrayUnion(reelId) : arrayRemove(reelId),
    updatedAt: serverTimestamp(),
  });
  return nowSaved;
}

export async function toggleFollowCreator(followerUid: string, targetCreatorUid: string): Promise<boolean> {
  if (!followerUid || !targetCreatorUid || followerUid === targetCreatorUid) return false;
  return runTransaction(db, async (tx) => {
    const edgeRef = doc(db, 'creators', targetCreatorUid, 'followers', followerUid);
    const creatorRef = doc(db, 'creators', targetCreatorUid);
    const userRef = doc(db, 'users', followerUid);
    const [edgeSnap, creatorSnap, userSnap] = await Promise.all([tx.get(edgeRef), tx.get(creatorRef), tx.get(userRef)]);
    if (!creatorSnap.exists() || !userSnap.exists()) return false;
    const current = Number(creatorSnap.data().followersCount || 0);
    if (edgeSnap.exists()) {
      tx.delete(edgeRef);
      tx.update(creatorRef, {
        followersCount: Math.max(0, current - 1),
        lastFollowerByUid: followerUid,
        updatedAt: serverTimestamp(),
      });
      tx.update(userRef, {
        followingUids: arrayRemove(targetCreatorUid),
        updatedAt: serverTimestamp(),
      });
      return false;
    }
    tx.set(edgeRef, {
      followerUid,
      targetCreatorUid,
      createdAt: serverTimestamp(),
    });
    tx.update(creatorRef, {
      followersCount: current + 1,
      lastFollowerByUid: followerUid,
      updatedAt: serverTimestamp(),
    });
    tx.update(userRef, {
      followingUids: arrayUnion(targetCreatorUid),
      updatedAt: serverTimestamp(),
    });
    return true;
  });
}

export async function addReelComment(
  reelId: string,
  user: UserPrivateProfile,
  text: string
): Promise<void> {
  const commentId = `c_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`;
  const batch = writeBatch(db);
  const cRef = doc(db, 'reels', reelId, 'comments', commentId);
  const rRef = doc(db, 'reels', reelId);
  batch.set(cRef, {
    reelId,
    authorUid: user.uid,
    authorHandle: user.handle.slice(0, 50),
    authorInitials: deriveAvatarInitials(user.displayName, user.handle),
    ...(user.avatarUrl ? { authorAvatarUrl: user.avatarUrl.slice(0, 1000) } : {}),
    textAr: text.slice(0, 500),
    textEn: text.slice(0, 500),
    likesCount: 0,
    likedByUids: [],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
  batch.update(rRef, {
    commentsCount: increment(1),
    updatedAt: serverTimestamp(),
  });
  await batch.commit();
}

export async function toggleCommentLike(reelId: string, commentId: string, uid: string): Promise<void> {
  await runTransaction(db, async (tx) => {
    const cRef = doc(db, 'reels', reelId, 'comments', commentId);
    const snap = await tx.get(cRef);
    if (!snap.exists()) return;
    const liked: string[] = Array.isArray(snap.data().likedByUids) ? snap.data().likedByUids : [];
    const current = Number(snap.data().likesCount || 0);
    const nowLiked = !liked.includes(uid);
    tx.update(cRef, {
      likesCount: Math.max(0, current + (nowLiked ? 1 : -1)),
      likedByUids: nowLiked ? arrayUnion(uid) : arrayRemove(uid),
      updatedAt: serverTimestamp(),
    });
  });
}

export async function recordUniqueReelView(viewerUid: string, deviceId: string, reelId: string): Promise<boolean> {
  return runTransaction(db, async (tx) => {
    const reelRef = doc(db, 'reels', reelId);
    const viewRef = doc(db, 'reels', reelId, 'views', viewerUid);
    if ((await tx.get(viewRef)).exists()) return false;
    const rSnap = await tx.get(reelRef);
    if (!rSnap.exists()) return false;
    const cfgSnap = await tx.get(doc(db, 'app_config', 'monetization'));
    const rate = cfgSnap.exists() ? Number(cfgSnap.data().ratePer1000ViewsUsd ?? DEFAULT_RATE_PER_1000_VIEWS_USD) : DEFAULT_RATE_PER_1000_VIEWS_USD;
    const perView = calculateEarningsPerView(rate);
    const creatorUid = String(rSnap.data().creatorUid || '');
    const creatorRef = creatorUid ? doc(db, 'creators', creatorUid) : null;
    const cSnap = creatorRef ? await tx.get(creatorRef) : null;

    tx.set(viewRef, {
      uid: viewerUid,
      reelId,
      deviceId: deviceId.slice(0, 128),
      earnedUsd: perView,
      createdAt: serverTimestamp(),
    });
    tx.update(reelRef, {
      viewsCount: Number(rSnap.data().viewsCount || 0) + 1,
      updatedAt: serverTimestamp(),
    });
    if (creatorRef && cSnap?.exists()) {
      tx.update(creatorRef, {
        viewsEarnings: roundUsdEarnings(Number(cSnap.data().viewsEarnings || 0) + perView),
        totalViews: Number(cSnap.data().totalViews || 0) + 1,
        lastViewedReelId: reelId,
        lastViewedByUid: viewerUid,
        updatedAt: serverTimestamp(),
      });
    }
    return true;
  });
}

export async function recordUniqueGuideView(viewerUid: string, deviceId: string, guideId: string): Promise<boolean> {
  return runTransaction(db, async (tx) => {
    const guideRef = doc(db, 'guides', guideId);
    const viewRef = doc(db, 'guides', guideId, 'views', viewerUid);
    if ((await tx.get(viewRef)).exists()) return false;
    const gSnap = await tx.get(guideRef);
    if (!gSnap.exists()) return false;
    const cfgSnap = await tx.get(doc(db, 'app_config', 'monetization'));
    const rate = cfgSnap.exists() ? Number(cfgSnap.data().ratePer1000ViewsUsd ?? DEFAULT_RATE_PER_1000_VIEWS_USD) : DEFAULT_RATE_PER_1000_VIEWS_USD;
    const perView = calculateEarningsPerView(rate);
    const creatorUid = String(gSnap.data().creatorUid || '');
    const creatorRef = creatorUid ? doc(db, 'creators', creatorUid) : null;
    const cSnap = creatorRef ? await tx.get(creatorRef) : null;

    tx.set(viewRef, {
      uid: viewerUid,
      guideId,
      deviceId: deviceId.slice(0, 128),
      earnedUsd: perView,
      createdAt: serverTimestamp(),
    });
    tx.update(guideRef, {
      views: Number(gSnap.data().views || 0) + 1,
      updatedAt: serverTimestamp(),
    });
    if (creatorRef && cSnap?.exists()) {
      tx.update(creatorRef, {
        viewsEarnings: roundUsdEarnings(Number(cSnap.data().viewsEarnings || 0) + perView),
        totalViews: Number(cSnap.data().totalViews || 0) + 1,
        lastViewedGuideId: guideId,
        lastViewedByUid: viewerUid,
        updatedAt: serverTimestamp(),
      });
    }
    return true;
  });
}

export async function recordReelUniqueClick(uid: string, reelId: string): Promise<boolean> {
  return runTransaction(db, async (tx) => {
    const reelRef = doc(db, 'reels', reelId);
    const clickRef = doc(db, 'reels', reelId, 'clicks', uid);
    if ((await tx.get(clickRef)).exists()) return false;
    const rSnap = await tx.get(reelRef);
    if (!rSnap.exists() || !rSnap.data().banner) return false;
    const banner = rSnap.data().banner as Record<string, unknown>;
    const currentClicks = Number(banner.realClicks || 0);
    const creatorUid = String(rSnap.data().creatorUid || '');
    const creatorRef = creatorUid ? doc(db, 'creators', creatorUid) : null;
    const cSnap = creatorRef ? await tx.get(creatorRef) : null;

    tx.set(clickRef, { uid, reelId, createdAt: serverTimestamp() });
    tx.update(reelRef, { 'banner.realClicks': currentClicks + 1, updatedAt: serverTimestamp() });
    if (
      creatorRef &&
      cSnap?.exists() &&
      currentClicks >= 25 &&
      !cSnap.data().vip &&
      Number(cSnap.data().paidClicksBalance || 0) > 0
    ) {
      tx.update(creatorRef, {
        paidClicksBalance: Number(cSnap.data().paidClicksBalance || 0) - 1,
        lastDebitedReelId: reelId,
        lastDebitedByUid: uid,
        updatedAt: serverTimestamp(),
      });
    }
    return true;
  });
}

export async function recordGuideUniqueClick(uid: string, guideId: string): Promise<boolean> {
  return runTransaction(db, async (tx) => {
    const guideRef = doc(db, 'guides', guideId);
    const clickRef = doc(db, 'guides', guideId, 'clicks', uid);
    if ((await tx.get(clickRef)).exists()) return false;
    const gSnap = await tx.get(guideRef);
    if (!gSnap.exists() || !gSnap.data().banner) return false;
    const banner = gSnap.data().banner as Record<string, unknown>;
    tx.set(clickRef, { uid, guideId, createdAt: serverTimestamp() });
    tx.update(guideRef, { 'banner.realClicks': Number(banner.realClicks || 0) + 1, updatedAt: serverTimestamp() });
    return true;
  });
}

export async function incrementReelShare(reelId: string): Promise<void> {
  await updateDoc(doc(db, 'reels', reelId), { sharesCount: increment(1), updatedAt: serverTimestamp() });
}

export async function incrementGuideShare(guideId: string): Promise<void> {
  await updateDoc(doc(db, 'guides', guideId), { sharesCount: increment(1), updatedAt: serverTimestamp() });
}

export async function submitVideoReport(uid: string, reelId: string, reason: ReportReason): Promise<'SUBMITTED' | 'ALREADY'> {
  return runTransaction(db, async (tx) => {
    const repRef = doc(db, 'reports', `${reelId}_${uid}`);
    const reelRef = doc(db, 'reels', reelId);
    const [repSnap, rSnap] = await Promise.all([tx.get(repRef), tx.get(reelRef)]);
    if (repSnap.exists()) return 'ALREADY';
    if (!rSnap.exists()) throw new Error('Reel not found');
    const nextCount = Number(rSnap.data().reportCount || 0) + 1;
    tx.set(repRef, {
      reelId,
      reporterUid: uid,
      reason,
      createdAt: serverTimestamp(),
    });
    tx.update(reelRef, {
      reportCount: nextCount,
      underReview: nextCount >= AUTO_HIDE_REPORT_THRESHOLD ? true : Boolean(rSnap.data().underReview),
      updatedAt: serverTimestamp(),
    });
    return 'SUBMITTED';
  });
}

// ---------- Publish / Edit / Delete ----------
export async function publishReel(params: {
  user: UserPrivateProfile;
  creatorVerified: boolean;
  title: string;
  onVideoText: string;
  category: ReelCategory;
  targetCountry: string;
  durationSeconds: number;
  videoUrl: string;
  banner: AffiliateBanner | null;
}): Promise<string> {
  const reelId = `reel_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
  const colorHex = ACCENT_COLORS[Math.floor(Math.random() * ACCENT_COLORS.length)].replace('#', '');
  const accentInt = parseInt(`ff${colorHex}`, 16) | 0;
  const payload: Record<string, unknown> = {
    creatorUid: params.user.uid,
    creatorHandle: params.user.handle.slice(0, 50),
    creatorDisplayName: (params.user.displayName || params.user.handle).slice(0, 100),
    creatorAvatarInitials: deriveAvatarInitials(params.user.displayName, params.user.handle),
    creatorVerified: params.creatorVerified,
    titleAr: params.title.trim().slice(0, 200),
    titleEn: params.title.trim().slice(0, 200),
    onVideoText: params.onVideoText.trim().slice(0, 120),
    problemTagAr: params.title.trim().slice(0, 60),
    problemTagEn: params.title.trim().slice(0, 60),
    category: params.category === 'ALL' ? 'HACKS' : params.category,
    durationSeconds: Math.min(30, Math.max(1, Math.round(params.durationSeconds))),
    targetCountry: params.targetCountry,
    likesCount: 0,
    sharesCount: 0,
    commentsCount: 0,
    viewsCount: 0,
    accentHex: accentInt,
    videoUrl: params.videoUrl.trim().slice(0, 1000),
    pinned: false,
    underReview: false,
    reportCount: 0,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
  if (params.user.avatarUrl) payload.creatorAvatarUrl = params.user.avatarUrl.slice(0, 1000);
  if (params.banner) payload.banner = buildNewBannerMap(params.banner);

  await setDoc(doc(db, 'reels', reelId), payload);
  return reelId;
}

export async function publishGuide(params: {
  user: UserPrivateProfile;
  creatorVerified: boolean;
  title: string;
  coverImageUrl: string;
  content: string;
  targetCountry: string;
  banner: AffiliateBanner | null;
}): Promise<string> {
  const guideId = `guide_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
  const cleanTitle = params.title.trim().slice(0, 180);
  const cleanContent = params.content.trim().slice(0, 12000);
  const payload: Record<string, unknown> = {
    creatorUid: params.user.uid,
    creatorHandle: params.user.handle.slice(0, 50),
    creatorDisplayName: (params.user.displayName || params.user.handle).slice(0, 100),
    creatorAvatarInitials: deriveAvatarInitials(params.user.displayName, params.user.handle),
    creatorVerified: params.creatorVerified,
    title: cleanTitle,
    coverImageUrl: params.coverImageUrl.trim().slice(0, 1000),
    content: cleanContent,
    seoSlug: generateSeoSlug(cleanTitle, guideId).slice(0, 100),
    seoMetaDescription: generateSeoMetaDescription(cleanContent).slice(0, 200),
    targetCountry: params.targetCountry,
    sharesCount: 0,
    views: 0,
    pinned: false,
    underReview: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
  if (params.user.avatarUrl) payload.creatorAvatarUrl = params.user.avatarUrl.slice(0, 1000);
  if (params.banner) payload.banner = buildNewBannerMap(params.banner);

  await setDoc(doc(db, 'guides', guideId), payload);
  return guideId;
}

export async function updateReelContentAndBanner(params: {
  reelId: string;
  title: string;
  onVideoText: string;
  category: ReelCategory;
  targetCountry: string;
  banner: AffiliateBanner | null;
}): Promise<void> {
  await runTransaction(db, async (tx) => {
    const ref = doc(db, 'reels', params.reelId);
    const snap = await tx.get(ref);
    if (!snap.exists()) throw new Error('Reel not found');
    const existingBanner = (snap.data().banner as Record<string, unknown>) || null;
    const cleanTitle = params.title.trim().slice(0, 200);
    const updates: Record<string, unknown> = {
      titleAr: cleanTitle,
      titleEn: cleanTitle,
      onVideoText: params.onVideoText.trim().slice(0, 120),
      problemTagAr: cleanTitle.slice(0, 60),
      problemTagEn: cleanTitle.slice(0, 60),
      category: params.category === 'ALL' ? 'HACKS' : params.category,
      targetCountry: params.targetCountry,
      updatedAt: serverTimestamp(),
    };
    if (params.banner) {
      updates.banner = buildPreservedBannerMap(params.banner, existingBanner);
    }
    tx.update(ref, updates);
  });
}

export async function updateGuideContentAndBanner(params: {
  guideId: string;
  title: string;
  content: string;
  targetCountry: string;
  banner: AffiliateBanner | null;
}): Promise<void> {
  await runTransaction(db, async (tx) => {
    const ref = doc(db, 'guides', params.guideId);
    const snap = await tx.get(ref);
    if (!snap.exists()) throw new Error('Guide not found');
    const existingBanner = (snap.data().banner as Record<string, unknown>) || null;
    const cleanTitle = params.title.trim().slice(0, 180);
    const cleanContent = params.content.trim().slice(0, 12000);
    const updates: Record<string, unknown> = {
      title: cleanTitle,
      content: cleanContent,
      seoSlug: generateSeoSlug(cleanTitle, params.guideId).slice(0, 100),
      seoMetaDescription: generateSeoMetaDescription(cleanContent).slice(0, 200),
      targetCountry: params.targetCountry,
      updatedAt: serverTimestamp(),
    };
    if (params.banner) {
      updates.banner = buildPreservedBannerMap(params.banner, existingBanner);
    }
    tx.update(ref, updates);
  });
}

export async function deleteReelDoc(reelId: string): Promise<void> {
  await deleteDoc(doc(db, 'reels', reelId));
}

export async function deleteGuideDoc(guideId: string): Promise<void> {
  await deleteDoc(doc(db, 'guides', guideId));
}

// ---------- Profile ----------
export async function updateOwnProfile(
  uid: string,
  displayName: string,
  rawHandle: string,
  avatarUrl: string
): Promise<void> {
  const handle = normalizeCreatorHandle(rawHandle);
  const cleanName = displayName.trim().slice(0, 100) || handle;
  const initials = deriveAvatarInitials(cleanName, handle);
  const batch = writeBatch(db);
  batch.update(doc(db, 'users', uid), {
    displayName: cleanName,
    handle,
    ...(avatarUrl ? { avatarUrl: avatarUrl.slice(0, 1000) } : {}),
    updatedAt: serverTimestamp(),
  });
  batch.update(doc(db, 'creators', uid), {
    displayName: cleanName,
    handle,
    avatarInitials: initials,
    ...(avatarUrl ? { avatarUrl: avatarUrl.slice(0, 1000) } : {}),
    updatedAt: serverTimestamp(),
  });
  await batch.commit();
}

// ---------- Support, Withdrawals & Admin Chat ----------
export async function submitSupportRequest(params: {
  user: UserPrivateProfile;
  pkg: CreditPackage;
  message: string;
  receiptImageUrl: string;
}): Promise<void> {
  const reqId = `req_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`;
  const payload: Record<string, unknown> = {
    creatorUid: params.user.uid,
    creatorHandle: params.user.handle,
    packageId: params.pkg.id,
    packageTitleAr: params.pkg.titleAr,
    packageTitleEn: params.pkg.titleEn,
    packagePriceLabel: `${params.pkg.priceMad} MAD / $${params.pkg.priceUsd}`,
    message: params.message.trim().slice(0, 1000),
    status: 'PENDING',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
  if (params.receiptImageUrl) payload.receiptImageUrl = params.receiptImageUrl;
  await setDoc(doc(db, 'support_requests', reqId), payload);
}

export async function submitWithdrawalRequest(params: {
  user: UserPrivateProfile;
  amountUsd: number;
  paymentMethod: WithdrawalMethod;
  fullName: string;
  accountOrWallet: string;
  attachmentImageUrl: string;
}): Promise<void> {
  const reqId = `wd_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`;
  await runTransaction(db, async (tx) => {
    const cRef = doc(db, 'creators', params.user.uid);
    const cSnap = await tx.get(cRef);
    if (!cSnap.exists()) throw new Error('Creator profile not found');
    const bal = Number(cSnap.data().viewsEarnings || 0);
    const amt = roundUsdEarnings(params.amountUsd);
    if (amt < 1.0 || amt > bal) throw new Error('Invalid withdrawal amount');
    const payload: Record<string, unknown> = {
      creatorUid: params.user.uid,
      creatorHandle: params.user.handle,
      amountUsd: amt,
      paymentMethod: params.paymentMethod,
      fullName: params.fullName.trim().slice(0, 120),
      accountOrWallet: params.accountOrWallet.trim().slice(0, 200),
      status: 'PENDING',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };
    if (params.attachmentImageUrl) payload.attachmentImageUrl = params.attachmentImageUrl;
    tx.set(doc(db, 'withdrawal_requests', reqId), payload);
    tx.update(cRef, {
      viewsEarnings: roundUsdEarnings(bal - amt),
      lastWithdrawalRequestId: reqId,
      updatedAt: serverTimestamp(),
    });
  });
}

export async function sendAdminChatMessage(params: {
  chatUserId: string;
  sender: UserPrivateProfile;
  memberHandle: string;
  memberDisplayName: string;
  memberAvatarUrl: string;
  text: string;
  imageUrl: string;
  asAdmin: boolean;
}): Promise<void> {
  const msgId = `msg_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`;
  const cleanText = params.text.trim().slice(0, 2000);
  const cleanImg = params.imageUrl.trim().slice(0, 1000);
  if (!cleanText && !cleanImg) return;

  const threadRef = doc(db, 'admin_chats', params.chatUserId);
  const msgRef = doc(db, 'admin_chats', params.chatUserId, 'messages', msgId);
  const snap = await getDoc(threadRef);
  const batch = writeBatch(db);
  const preview = cleanText || (cleanImg ? '📷 Image' : '');

  if (!snap.exists()) {
    batch.set(threadRef, {
      userId: params.chatUserId,
      userHandle: params.memberHandle.slice(0, 50),
      userDisplayName: params.memberDisplayName.slice(0, 100),
      userAvatarInitials: deriveAvatarInitials(params.memberDisplayName, params.memberHandle),
      ...(params.memberAvatarUrl ? { userAvatarUrl: params.memberAvatarUrl.slice(0, 1000) } : {}),
      lastMessageText: preview,
      lastMessageHasImage: Boolean(cleanImg),
      lastSenderUid: params.sender.uid,
      lastSenderRole: params.asAdmin ? 'ADMIN' : 'USER',
      lastMessageAt: serverTimestamp(),
      unreadByAdmin: params.asAdmin ? 0 : 1,
      unreadByUser: params.asAdmin ? 1 : 0,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  } else {
    batch.update(threadRef, {
      lastMessageText: preview,
      lastMessageHasImage: Boolean(cleanImg),
      lastSenderUid: params.sender.uid,
      lastSenderRole: params.asAdmin ? 'ADMIN' : 'USER',
      lastMessageAt: serverTimestamp(),
      unreadByAdmin: params.asAdmin ? 0 : increment(1),
      unreadByUser: params.asAdmin ? increment(1) : 0,
      updatedAt: serverTimestamp(),
    });
  }

  const msgPayload: Record<string, unknown> = {
    chatUserId: params.chatUserId,
    senderUid: params.sender.uid,
    senderRole: params.asAdmin ? 'ADMIN' : 'USER',
    senderHandle: params.sender.handle.slice(0, 50),
    text: cleanText,
    createdAt: serverTimestamp(),
  };
  if (cleanImg) msgPayload.imageUrl = cleanImg;
  batch.set(msgRef, msgPayload);
  await batch.commit();
}

export async function markAdminChatRead(chatUserId: string, asAdmin: boolean): Promise<void> {
  const ref = doc(db, 'admin_chats', chatUserId);
  const snap = await getDoc(ref);
  if (!snap.exists()) return;
  await updateDoc(ref, {
    ...(asAdmin ? { unreadByAdmin: 0 } : { unreadByUser: 0 }),
    updatedAt: serverTimestamp(),
  });
}

// ---------- Admin Actions ----------
export async function adminTogglePinReel(reelId: string, pinned: boolean): Promise<void> {
  await updateDoc(doc(db, 'reels', reelId), { pinned, updatedAt: serverTimestamp() });
}

export async function adminToggleBannerEnabled(reelId: string, enabled: boolean): Promise<void> {
  await updateDoc(doc(db, 'reels', reelId), { 'banner.enabledByAdmin': enabled, updatedAt: serverTimestamp() });
}

export async function adminRestoreReel(reelId: string): Promise<void> {
  await updateDoc(doc(db, 'reels', reelId), { underReview: false, reportCount: 0, updatedAt: serverTimestamp() });
}

export async function adminUpdateCreatorModeration(
  uid: string,
  updates: Partial<{ paidClicksBalance: number; vip: boolean; banned: boolean; verified: boolean }>
): Promise<void> {
  await updateDoc(doc(db, 'creators', uid), { ...updates, updatedAt: serverTimestamp() });
}

export async function adminToggleSubAdmin(targetUid: string, targetEmail: string, makeAdmin: boolean): Promise<void> {
  if (isSuperAdminEmail(targetEmail, true)) return;
  await updateDoc(doc(db, 'users', targetUid), { isAdmin: makeAdmin, updatedAt: serverTimestamp() });
}

export async function adminSaveMonetizationRate(adminUid: string, rate: number): Promise<void> {
  await setDoc(doc(db, 'app_config', 'monetization'), {
    ratePer1000ViewsUsd: Math.max(0, Math.min(100, rate)),
    updatedByUid: adminUid,
    updatedAt: serverTimestamp(),
  });
}

export async function adminSaveTrustedDomains(adminUid: string, cfg: TrustedDomainsConfig): Promise<void> {
  await setDoc(doc(db, 'app_config', 'trusted_domains'), {
    ...cfg,
    updatedByUid: adminUid,
    updatedAt: serverTimestamp(),
  });
}

export async function adminMarkWithdrawalPaid(req: WithdrawalRequest, proofUrl: string): Promise<void> {
  const batch = writeBatch(db);
  batch.update(doc(db, 'withdrawal_requests', req.id), {
    status: 'PAID',
    ...(proofUrl ? { paymentProofImageUrl: proofUrl } : {}),
    updatedAt: serverTimestamp(),
  });
  batch.set(doc(db, 'notifications', `notif_${Date.now()}`), {
    recipientUid: req.creatorUid,
    recipientHandle: req.creatorHandle,
    messageAr: `✅ تم إرسال أرباحك بمبلغ $${req.amountUsd.toFixed(3)} بنجاح!`,
    messageEn: `✅ Your payout of $${req.amountUsd.toFixed(3)} has been sent!`,
    read: false,
    createdAt: serverTimestamp(),
  });
  await batch.commit();
}
