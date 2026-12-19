import React, { useEffect, useMemo, useRef, useState } from 'react';
import { onAuthStateChanged, signInWithPopup, signOut, User } from 'firebase/auth';
import { X } from 'lucide-react';
import { auth, googleProvider } from './services/firebase';
import {
  AdminChatThread,
  AppLanguage,
  CreatorAccount,
  CreatorNotification,
  DEFAULT_RATE_PER_1000_VIEWS_USD,
  EMPTY_TRUSTED_DOMAINS,
  GuideArticle,
  LegalSection,
  MainFeedTab,
  ReelCategory,
  ReelVideo,
  ReelsFeedTab,
  TrustedDomainsConfig,
  UserPrivateProfile,
  WithdrawalRequest,
  buildGuideShareUrl,
  getOrCreateDeviceId,
  rankReelsForFeed,
} from './types/models';
import { stringsFor } from './i18n/strings';
import {
  adminTogglePinReel,
  ensureUserAndCreatorBootstrap,
  incrementGuideShare,
  incrementReelShare,
  recordGuideUniqueClick,
  recordReelUniqueClick,
  recordUniqueGuideView,
  recordUniqueReelView,
  subscribeAdminChatThreads,
  subscribeAllUsersForSuperAdmin,
  subscribeCreators,
  subscribeGuides,
  subscribeMonetizationRate,
  subscribeNotifications,
  subscribeReels,
  subscribeTrustedDomains,
  subscribeUserProfile,
  subscribeWithdrawals,
  toggleFollowCreator,
  toggleLikeReel,
  toggleSaveReel,
} from './services/firestoreService';
import { TopBar } from './components/TopBar';
import { BottomNav } from './components/BottomNav';
import { CountryPicker } from './components/CountryPicker';
import { ReelCard } from './components/ReelCard';
import { GuideReaderModal, GuidesFeed } from './components/GuidesView';
import { PostTypeChooser, PublishGuideModal, PublishReelModal } from './components/PublishModals';
import { DeleteConfirmModal, EditablePost, EditPostModal } from './components/EditDeleteModals';
import { CommentsModal, OfferSheet, ReportModal } from './components/CommentsAndReportModals';
import { SearchModal } from './components/SearchModal';
import { ProfileModal } from './components/ProfileView';
import {
  AdminChatModal,
  LegalModal,
  NotificationsModal,
  PackagesModal,
  WithdrawModal,
} from './components/MonetizationAndChatModals';
import { AdminPanelModal } from './components/AdminPanelModal';

export default function App() {
  const [language, setLanguage] = useState<AppLanguage>(() => {
    try {
      return localStorage.getItem('sr_lang') === 'EN' ? 'EN' : 'AR';
    } catch {
      return 'AR';
    }
  });
  const strings = useMemo(() => stringsFor(language), [language]);

  const [mainTab, setMainTab] = useState<MainFeedTab>('REELS');
  const [reelsFeedTab, setReelsFeedTab] = useState<ReelsFeedTab>('FOR_YOU');
  const [selectedCountry, setSelectedCountry] = useState('ALL');
  const [selectedCategory, setSelectedCategory] = useState<ReelCategory>('ALL');
  const [isMuted, setIsMuted] = useState(true);
  const [activeReelId, setActiveReelId] = useState<string | null>(null);

  // Auth & Firestore data
  const [authUser, setAuthUser] = useState<User | null>(null);
  const [userProfile, setUserProfile] = useState<UserPrivateProfile | null>(null);
  const [reels, setReels] = useState<ReelVideo[]>([]);
  const [guides, setGuides] = useState<GuideArticle[]>([]);
  const [creators, setCreators] = useState<CreatorAccount[]>([]);
  const [trustedDomains, setTrustedDomains] = useState<TrustedDomainsConfig>(EMPTY_TRUSTED_DOMAINS);
  const [ratePer1000, setRatePer1000] = useState<number>(DEFAULT_RATE_PER_1000_VIEWS_USD);
  const [notifications, setNotifications] = useState<CreatorNotification[]>([]);
  const [adminChats, setAdminChats] = useState<AdminChatThread[]>([]);
  const [withdrawals, setWithdrawals] = useState<WithdrawalRequest[]>([]);
  const [allUsers, setAllUsers] = useState<UserPrivateProfile[]>([]);

  // Modals & Deep links
  const [countryPickerOpen, setCountryPickerOpen] = useState(false);
  const [searchOpen, setSearchOpen] = useState(false);
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const [signInOpen, setSignInOpen] = useState(false);
  const [postChooserOpen, setPostChooserOpen] = useState(false);
  const [publishReelOpen, setPublishReelOpen] = useState(false);
  const [publishGuideOpen, setPublishGuideOpen] = useState(false);
  const [editingPost, setEditingPost] = useState<EditablePost | null>(null);
  const [deletingPost, setDeletingPost] = useState<EditablePost | null>(null);
  const [commentsReelId, setCommentsReelId] = useState<string | null>(null);
  const [reportReelId, setReportReelId] = useState<string | null>(null);
  const [openOffer, setOpenOffer] = useState<{
    kind: 'REEL' | 'GUIDE';
    id: string;
    targetCountry: string;
    banner: NonNullable<ReelVideo['banner']>;
  } | null>(null);
  const [activeGuideId, setActiveGuideId] = useState<string | null>(null);
  const [profileUid, setProfileUid] = useState<string | null>(null);
  const [packagesOpen, setPackagesOpen] = useState(false);
  const [withdrawOpen, setWithdrawOpen] = useState(false);
  const [adminPanelOpen, setAdminPanelOpen] = useState(false);
  const [chatTarget, setChatTarget] = useState<{
    userId: string;
    handle: string;
    displayName: string;
    avatarUrl: string;
    asAdmin: boolean;
  } | null>(null);
  const [legalSection, setLegalSection] = useState<LegalSection | null>(null);
  const [toastMsg, setToastMsg] = useState<string | null>(null);
  const deepLinkHandledRef = useRef(false);
  const viewedGuidesSessionRef = useRef<Set<string>>(new Set());
  const feedContainerRef = useRef<HTMLDivElement | null>(null);

  const showToast = (msg: string) => {
    setToastMsg(msg);
    window.setTimeout(() => {
      setToastMsg((cur) => (cur === msg ? null : cur));
    }, 2600);
  };

  // Sync RTL/LTR direction
  useEffect(() => {
    document.documentElement.dir = language === 'AR' ? 'rtl' : 'ltr';
    document.documentElement.lang = language === 'AR' ? 'ar' : 'en';
    try {
      localStorage.setItem('sr_lang', language);
    } catch {
      // ignore
    }
  }, [language]);

  // Auth listener
  useEffect(() => {
    return onAuthStateChanged(auth, async (u) => {
      setAuthUser(u);
      if (u && u.email) {
        await ensureUserAndCreatorBootstrap(u.uid, u.email, u.displayName, u.photoURL).catch(() => {});
      } else {
        setUserProfile(null);
      }
    });
  }, []);

  // User profile listener
  useEffect(() => {
    if (!authUser) return;
    return subscribeUserProfile(authUser.uid, setUserProfile);
  }, [authUser]);

  const isAdmin = Boolean(userProfile?.isAdmin);

  // Public + Admin Firestore listeners
  useEffect(() => subscribeReels(isAdmin, setReels), [isAdmin]);
  useEffect(() => subscribeGuides(isAdmin, setGuides), [isAdmin]);
  useEffect(() => subscribeCreators(setCreators), []);
  useEffect(() => subscribeTrustedDomains(setTrustedDomains), []);
  useEffect(() => subscribeMonetizationRate(setRatePer1000), []);

  useEffect(() => {
    if (!authUser) {
      setNotifications([]);
      setWithdrawals([]);
      return;
    }
    const unsubN = subscribeNotifications(authUser.uid, isAdmin, setNotifications);
    const unsubW = subscribeWithdrawals(authUser.uid, isAdmin, setWithdrawals);
    return () => {
      unsubN();
      unsubW();
    };
  }, [authUser, isAdmin]);

  useEffect(() => {
    if (!authUser || !isAdmin) {
      setAdminChats([]);
      setAllUsers([]);
      return;
    }
    const unsubC = subscribeAdminChatThreads(setAdminChats);
    const unsubU = userProfile?.isSuperAdmin
      ? subscribeAllUsersForSuperAdmin(setAllUsers)
      : () => {};
    return () => {
      unsubC();
      unsubU();
    };
  }, [authUser, isAdmin, userProfile?.isSuperAdmin]);

  // Handle ?profile= and ?guide= deep links
  useEffect(() => {
    if (deepLinkHandledRef.current) return;
    const params = new URLSearchParams(window.location.search);
    const profileHandle = params.get('profile');
    const guideSlug = params.get('guide');
    if (profileHandle && creators.length > 0) {
      const target = profileHandle.trim().toLowerCase().replace(/^@+/, '');
      const matched = creators.find((c) => c.handle.toLowerCase().replace(/^@+/, '') === target);
      if (matched) {
        setProfileUid(matched.uid);
        deepLinkHandledRef.current = true;
      }
    } else if (guideSlug && guides.length > 0) {
      const matched = guides.find((g) => g.seoSlug === guideSlug || g.id === guideSlug);
      if (matched) {
        setMainTab('GUIDES');
        setActiveGuideId(matched.id);
        deepLinkHandledRef.current = true;
      }
    }
  }, [creators, guides]);

  const creatorsById = useMemo(() => {
    const map = new Map<string, CreatorAccount>();
    creators.forEach((c) => map.set(c.uid, c));
    return map;
  }, [creators]);

  const followedUids = useMemo(
    () => new Set(userProfile?.followingUids || []),
    [userProfile?.followingUids]
  );

  const visibleReels = useMemo(
    () =>
      rankReelsForFeed(
        reels,
        reelsFeedTab,
        selectedCountry,
        selectedCategory,
        followedUids,
        isAdmin
      ),
    [reels, reelsFeedTab, selectedCountry, selectedCategory, followedUids, isAdmin]
  );

  const visibleGuides = useMemo(() => {
    return guides
      .filter((g) => {
        if (!isAdmin && g.isUnderReview) return false;
        return selectedCountry === 'ALL' || g.targetCountry === selectedCountry || g.targetCountry === 'ALL';
      })
      .sort((a, b) => {
        if (a.isPinned !== b.isPinned) return a.isPinned ? -1 : 1;
        return b.createdAtMillis - a.createdAtMillis;
      });
  }, [guides, selectedCountry, isAdmin]);

  // Track active reel on scroll
  useEffect(() => {
    if (visibleReels.length > 0 && (!activeReelId || !visibleReels.some((r) => r.id === activeReelId))) {
      setActiveReelId(visibleReels[0].id);
    }
  }, [visibleReels, activeReelId]);

  const handleOpenGuide = (guide: GuideArticle) => {
    setActiveGuideId(guide.id);
    if (authUser && !viewedGuidesSessionRef.current.has(guide.id)) {
      viewedGuidesSessionRef.current.add(guide.id);
      recordUniqueGuideView(authUser.uid, getOrCreateDeviceId(), guide.id).catch(() => {});
    }
  };

  const requireAuth = () => {
    setSignInOpen(true);
  };

  const handleGoogleSignIn = async () => {
    try {
      await signInWithPopup(auth, googleProvider);
      setSignInOpen(false);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Sign-in failed');
    }
  };

  const currentCreator = userProfile ? creatorsById.get(userProfile.uid) || null : null;
  const viewedCreator = profileUid ? creatorsById.get(profileUid) || null : null;
  const activeGuide = activeGuideId ? guides.find((g) => g.id === activeGuideId) || null : null;
  const unreadNotifications = notifications.filter((n) => !n.isRead).length;
  const unreadAdminChats = adminChats.reduce((acc, t) => acc + t.unreadByAdmin, 0);

  const profileBadgeCount = unreadNotifications + (isAdmin ? unreadAdminChats : 0);

  return (
    <div
      className={
        mainTab === 'REELS'
          ? 'flex h-[100dvh] flex-col overflow-hidden bg-[#090B10] text-[#F8FAFC] pb-bottom-nav'
          : 'flex min-h-[100dvh] flex-col bg-[#090B10] text-[#F8FAFC] pb-guides-nav'
      }
    >
      <TopBar
        language={language}
        strings={strings}
        mainTab={mainTab}
        reelsFeedTab={reelsFeedTab}
        selectedCountry={selectedCountry}
        selectedCategory={selectedCategory}
        onMainTabChange={setMainTab}
        onReelsFeedTabChange={setReelsFeedTab}
        onOpenCountryPicker={() => setCountryPickerOpen(true)}
        onCategoryChange={setSelectedCategory}
        onOpenSearch={() => setSearchOpen(true)}
        onToggleLanguage={() => setLanguage((l) => (l === 'AR' ? 'EN' : 'AR'))}
      />

      {/* Main Content */}
      <main className={mainTab === 'REELS' ? 'flex-1 min-h-0 overflow-hidden' : 'flex-1'}>
        {mainTab === 'REELS' ? (
          visibleReels.length === 0 ? (
            <div className="mx-auto flex h-full max-w-md flex-col items-center justify-center px-6 text-center space-y-3">
              <div className="text-5xl">{reelsFeedTab === 'FOLLOWING' ? '👥' : '🎬'}</div>
              <h3 className="text-lg font-extrabold">
                {reelsFeedTab === 'FOLLOWING' ? strings.followingEmptyTitle : strings.noReelsFound}
              </h3>
              <p className="text-xs text-[#94A3B8]">
                {reelsFeedTab === 'FOLLOWING' ? strings.followingEmptyBody : ''}
              </p>
              <button
                type="button"
                onClick={() => {
                  setReelsFeedTab('FOR_YOU');
                  setSelectedCountry('ALL');
                  setSelectedCategory('ALL');
                }}
                className="rounded-xl bg-[#00E5C3] px-4 py-2 text-xs font-extrabold text-[#090B10]"
              >
                {strings.showAllFilters}
              </button>
            </div>
          ) : (
            <div
              ref={feedContainerRef}
              className="h-full overflow-y-auto snap-y snap-mandatory no-scrollbar"
              onScroll={(e) => {
                const container = e.currentTarget;
                const center = container.scrollTop + container.clientHeight / 2;
                const children = Array.from(container.children) as HTMLElement[];
                for (let i = 0; i < children.length; i++) {
                  const el = children[i];
                  if (el.offsetTop <= center && el.offsetTop + el.offsetHeight >= center) {
                    const r = visibleReels[i];
                    if (r && r.id !== activeReelId) setActiveReelId(r.id);
                    break;
                  }
                }
              }}
            >
              {visibleReels.map((reel) => {
                const creator = creatorsById.get(reel.creatorUid);
                const isOwner = Boolean(userProfile && userProfile.uid === reel.creatorUid);
                const isLiked = Boolean(userProfile?.likedVideoIds.includes(reel.id));
                const isSaved = Boolean(userProfile?.savedVideoIds.includes(reel.id));
                const isFollowing = Boolean(reel.creatorUid && followedUids.has(reel.creatorUid));
                return (
                  <ReelCard
                    key={reel.id}
                    reel={reel}
                    creator={creator}
                    language={language}
                    strings={strings}
                    selectedCountry={selectedCountry}
                    trustedDomains={trustedDomains}
                    isLiked={isLiked}
                    isSaved={isSaved}
                    isFollowing={isFollowing}
                    isOwner={isOwner}
                    isAdmin={isAdmin}
                    isMuted={isMuted}
                    isActive={activeReelId === reel.id}
                    onToggleMute={() => setIsMuted((m) => !m)}
                    onToggleLike={() =>
                      userProfile ? toggleLikeReel(userProfile.uid, reel.id) : requireAuth()
                    }
                    onToggleSave={() =>
                      userProfile ? toggleSaveReel(userProfile.uid, reel.id) : requireAuth()
                    }
                    onToggleFollow={() =>
                      userProfile && reel.creatorUid
                        ? toggleFollowCreator(userProfile.uid, reel.creatorUid)
                        : requireAuth()
                    }
                    onOpenComments={() => setCommentsReelId(reel.id)}
                    onShare={() => {
                      incrementReelShare(reel.id).catch(() => {});
                      const shareUrl = `${window.location.origin}${window.location.pathname}`;
                      if (navigator.share) {
                        navigator.share({ title: reel.titleAr || reel.titleEn, url: shareUrl }).catch(() => {});
                      } else {
                        navigator.clipboard.writeText(shareUrl).catch(() => {});
                        showToast(strings.copiedToast);
                      }
                    }}
                    onOpenReport={() => (authUser ? setReportReelId(reel.id) : requireAuth())}
                    onOpenCreator={() => reel.creatorUid && setProfileUid(reel.creatorUid)}
                    onOpenOffer={() =>
                      reel.banner &&
                      setOpenOffer({
                        kind: 'REEL',
                        id: reel.id,
                        targetCountry: reel.targetCountry,
                        banner: reel.banner,
                      })
                    }
                    onQualifiedView={() => {
                      if (authUser) {
                        recordUniqueReelView(authUser.uid, getOrCreateDeviceId(), reel.id).catch(() => {});
                      }
                    }}
                    onEdit={() => setEditingPost({ kind: 'REEL', data: reel })}
                    onDelete={() => setDeletingPost({ kind: 'REEL', data: reel })}
                    onAdminPin={() => adminTogglePinReel(reel.id, !reel.isPinned)}
                    onCopied={showToast}
                  />
                );
              })}
            </div>
          )
        ) : (
          <div className="space-y-6 pb-4">
            <GuidesFeed
              guides={visibleGuides}
              creatorsById={creatorsById}
              language={language}
              strings={strings}
              currentUserId={userProfile?.uid}
              isAdmin={isAdmin}
              onOpenGuide={handleOpenGuide}
              onOpenCreator={(uid) => uid && setProfileUid(uid)}
              onEditGuide={(g) => setEditingPost({ kind: 'GUIDE', data: g })}
              onDeleteGuide={(g) => setDeletingPost({ kind: 'GUIDE', data: g })}
            />
            <footer className="flex flex-wrap justify-center gap-4 border-t border-white/10 px-4 pt-5 text-xs text-[#94A3B8]">
              <button type="button" onClick={() => setLegalSection('PRIVACY_POLICY')} className="hover:text-white">
                {strings.privacyLabel}
              </button>
              <button type="button" onClick={() => setLegalSection('TERMS_OF_SERVICE')} className="hover:text-white">
                {strings.termsLabel}
              </button>
              <button type="button" onClick={() => setLegalSection('AFFILIATE_DISCLAIMER')} className="hover:text-white">
                {strings.disclaimerLabel}
              </button>
            </footer>
          </div>
        )}
      </main>

      {/* Fixed Bottom Navigation Bar (60px + Safe Area) */}
      <BottomNav
        language={language}
        mainTab={mainTab}
        isSignedIn={Boolean(authUser)}
        userAvatarUrl={userProfile?.avatarUrl}
        userInitials={currentCreator?.avatarInitials}
        profileBadgeCount={profileBadgeCount}
        onSelectReels={() => setMainTab('REELS')}
        onSelectGuides={() => setMainTab('GUIDES')}
        onOpenPublish={() => (authUser ? setPostChooserOpen(true) : requireAuth())}
        onOpenProfile={() => (authUser ? setProfileUid(authUser.uid) : requireAuth())}
      />

      {/* Modals */}
      <CountryPicker
        open={countryPickerOpen}
        selectedCode={selectedCountry}
        language={language}
        strings={strings}
        onSelect={setSelectedCountry}
        onClose={() => setCountryPickerOpen(false)}
      />

      <SearchModal
        open={searchOpen}
        language={language}
        strings={strings}
        reels={reels.filter((r) => isAdmin || !r.isUnderReview)}
        guides={guides.filter((g) => isAdmin || !g.isUnderReview)}
        creators={creators}
        onClose={() => setSearchOpen(false)}
        onSelectReel={(r) => {
          setMainTab('REELS');
          setReelsFeedTab('FOR_YOU');
          setSelectedCountry('ALL');
          setSelectedCategory('ALL');
          setActiveReelId(r.id);
        }}
        onSelectGuide={handleOpenGuide}
        onSelectCreator={(uid) => setProfileUid(uid)}
      />

      <GuideReaderModal
        guide={activeGuide}
        creator={activeGuide ? creatorsById.get(activeGuide.creatorUid) : undefined}
        language={language}
        strings={strings}
        selectedCountry={selectedCountry}
        trustedDomains={trustedDomains}
        isAdmin={isAdmin}
        onClose={() => setActiveGuideId(null)}
        onOpenCreator={() => {
          if (activeGuide?.creatorUid) {
            setProfileUid(activeGuide.creatorUid);
            setActiveGuideId(null);
          }
        }}
        onOpenOffer={() =>
          activeGuide?.banner &&
          setOpenOffer({
            kind: 'GUIDE',
            id: activeGuide.id,
            targetCountry: activeGuide.targetCountry,
            banner: activeGuide.banner,
          })
        }
        onShare={() => {
          if (!activeGuide) return;
          incrementGuideShare(activeGuide.id).catch(() => {});
          const url = buildGuideShareUrl(activeGuide.seoSlug);
          navigator.clipboard.writeText(url).catch(() => {});
        }}
        onDelete={
          activeGuide
            ? () => {
                setDeletingPost({ kind: 'GUIDE', data: activeGuide });
                setActiveGuideId(null);
              }
            : undefined
        }
        onCopied={showToast}
      />

      <PostTypeChooser
        open={postChooserOpen}
        strings={strings}
        onChooseReel={() => {
          setPostChooserOpen(false);
          setPublishReelOpen(true);
        }}
        onChooseGuide={() => {
          setPostChooserOpen(false);
          setPublishGuideOpen(true);
        }}
        onClose={() => setPostChooserOpen(false)}
      />

      {userProfile && (
        <>
          <PublishReelModal
            open={publishReelOpen}
            user={userProfile}
            creatorVerified={Boolean(currentCreator?.isVerified)}
            language={language}
            strings={strings}
            trustedDomains={trustedDomains}
            defaultCountry={selectedCountry}
            onClose={() => setPublishReelOpen(false)}
            onPublished={showToast}
          />
          <PublishGuideModal
            open={publishGuideOpen}
            user={userProfile}
            creatorVerified={Boolean(currentCreator?.isVerified)}
            language={language}
            strings={strings}
            trustedDomains={trustedDomains}
            defaultCountry={selectedCountry}
            onClose={() => setPublishGuideOpen(false)}
            onPublished={showToast}
          />
        </>
      )}

      <EditPostModal
        target={editingPost}
        language={language}
        strings={strings}
        trustedDomains={trustedDomains}
        onClose={() => setEditingPost(null)}
        onSaved={showToast}
      />

      <DeleteConfirmModal
        target={deletingPost}
        strings={strings}
        onClose={() => setDeletingPost(null)}
        onDeleted={showToast}
      />

      <CommentsModal
        reelId={commentsReelId}
        language={language}
        strings={strings}
        user={userProfile}
        onRequireSignIn={requireAuth}
        onClose={() => setCommentsReelId(null)}
      />

      <ReportModal
        reelId={reportReelId}
        language={language}
        strings={strings}
        user={userProfile}
        onRequireSignIn={requireAuth}
        onClose={() => setReportReelId(null)}
        onToast={showToast}
      />

      <OfferSheet
        banner={openOffer?.banner || null}
        targetCountry={openOffer?.targetCountry || 'ALL'}
        selectedCountry={selectedCountry}
        language={language}
        strings={strings}
        trustedDomains={trustedDomains}
        onClose={() => setOpenOffer(null)}
        onProceed={(finalUrl) => {
          if (openOffer && authUser) {
            if (openOffer.kind === 'REEL') {
              recordReelUniqueClick(authUser.uid, openOffer.id).catch(() => {});
            } else {
              recordGuideUniqueClick(authUser.uid, openOffer.id).catch(() => {});
            }
          }
          window.open(finalUrl, '_blank', 'noopener,noreferrer');
          setOpenOffer(null);
        }}
        onCopied={showToast}
      />

      <ProfileModal
        open={Boolean(profileUid && viewedCreator)}
        creator={viewedCreator}
        currentUser={userProfile}
        language={language}
        strings={strings}
        reels={reels}
        guides={guides}
        isFollowing={Boolean(viewedCreator && followedUids.has(viewedCreator.uid))}
        onClose={() => setProfileUid(null)}
        onToggleFollow={() =>
          userProfile && viewedCreator
            ? toggleFollowCreator(userProfile.uid, viewedCreator.uid)
            : requireAuth()
        }
        onOpenChatAdmin={() => {
          if (!userProfile) return requireAuth();
          setChatTarget({
            userId: userProfile.uid,
            handle: userProfile.handle,
            displayName: userProfile.displayName || userProfile.handle,
            avatarUrl: userProfile.avatarUrl,
            asAdmin: false,
          });
        }}
        onOpenPackages={() => setPackagesOpen(true)}
        onOpenWithdraw={() => setWithdrawOpen(true)}
        onSignOut={() => {
          signOut(auth).catch(() => {});
          setProfileUid(null);
        }}
        onSelectReel={(r) => {
          setMainTab('REELS');
          setActiveReelId(r.id);
        }}
        onSelectGuide={handleOpenGuide}
        onEditReel={(r) => setEditingPost({ kind: 'REEL', data: r })}
        onDeleteReel={(r) => setDeletingPost({ kind: 'REEL', data: r })}
        onEditGuide={(g) => setEditingPost({ kind: 'GUIDE', data: g })}
        onDeleteGuide={(g) => setDeletingPost({ kind: 'GUIDE', data: g })}
        onOpenNotifications={() => setNotificationsOpen(true)}
        unreadNotifications={unreadNotifications}
        isAdmin={isAdmin}
        onOpenAdmin={() => setAdminPanelOpen(true)}
        unreadAdminChats={unreadAdminChats}
        onToast={showToast}
      />

      <PackagesModal
        open={packagesOpen}
        user={userProfile}
        language={language}
        strings={strings}
        onClose={() => setPackagesOpen(false)}
        onOpenChatAdmin={() => {
          if (!userProfile) return requireAuth();
          setChatTarget({
            userId: userProfile.uid,
            handle: userProfile.handle,
            displayName: userProfile.displayName || userProfile.handle,
            avatarUrl: userProfile.avatarUrl,
            asAdmin: false,
          });
        }}
        onToast={showToast}
      />

      <WithdrawModal
        open={withdrawOpen}
        user={userProfile}
        creator={currentCreator}
        language={language}
        strings={strings}
        onClose={() => setWithdrawOpen(false)}
        onOpenChatAdmin={() => {
          if (!userProfile) return requireAuth();
          setChatTarget({
            userId: userProfile.uid,
            handle: userProfile.handle,
            displayName: userProfile.displayName || userProfile.handle,
            avatarUrl: userProfile.avatarUrl,
            asAdmin: false,
          });
        }}
        onToast={showToast}
      />

      <AdminChatModal
        open={Boolean(chatTarget)}
        chatUserId={chatTarget?.userId || null}
        memberHandle={chatTarget?.handle || ''}
        memberDisplayName={chatTarget?.displayName || ''}
        memberAvatarUrl={chatTarget?.avatarUrl || ''}
        currentUser={userProfile}
        asAdmin={Boolean(chatTarget?.asAdmin)}
        language={language}
        strings={strings}
        onClose={() => setChatTarget(null)}
      />

      <NotificationsModal
        open={notificationsOpen}
        notifications={notifications}
        language={language}
        strings={strings}
        onClose={() => setNotificationsOpen(false)}
      />

      {userProfile && isAdmin && (
        <AdminPanelModal
          open={adminPanelOpen}
          currentUser={userProfile}
          language={language}
          strings={strings}
          reels={reels}
          creators={creators}
          allUsers={allUsers}
          chatThreads={adminChats}
          withdrawals={withdrawals}
          ratePer1000={ratePer1000}
          trustedDomains={trustedDomains}
          onClose={() => setAdminPanelOpen(false)}
          onOpenChatWithUser={(member) =>
            setChatTarget({
              ...member,
              asAdmin: true,
            })
          }
          onToast={showToast}
        />
      )}

      <LegalModal
        section={legalSection}
        language={language}
        strings={strings}
        onClose={() => setLegalSection(null)}
      />

      {/* Google Sign-In Modal */}
      {signInOpen && (
        <div
          className="fixed inset-0 z-[70] flex items-center justify-center bg-black/80 p-4 backdrop-blur-sm"
          onClick={() => setSignInOpen(false)}
        >
          <div
            className="w-full max-w-sm rounded-3xl border border-white/10 bg-[#131722] p-6 text-center shadow-2xl space-y-4"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex justify-end">
              <button type="button" onClick={() => setSignInOpen(false)} className="text-[#94A3B8] hover:text-white">
                <X className="h-5 w-5" />
              </button>
            </div>
            <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-gradient-to-br from-[#FF4D67] to-[#00E5C3] text-lg font-black text-[#090B10]">
              SR
            </div>
            <h2 className="text-xl font-black text-[#F8FAFC]">{strings.signInTitle}</h2>
            <p className="text-xs leading-relaxed text-[#94A3B8]">{strings.signInSubtitle}</p>
            <button
              type="button"
              onClick={handleGoogleSignIn}
              className="w-full rounded-2xl bg-[#F8FAFC] py-3 text-sm font-extrabold text-[#090B10] shadow hover:bg-white"
            >
              {strings.signInWithGoogle}
            </button>
          </div>
        </div>
      )}

      {/* Toast Notification */}
      {toastMsg && (
        <div
          className="fixed left-1/2 z-[80] -translate-x-1/2 rounded-full border border-[#00E5C3]/50 bg-[#0D3327] px-5 py-2.5 text-xs font-extrabold text-[#10B981] shadow-2xl whitespace-nowrap"
          style={{ bottom: 'calc(72px + env(safe-area-inset-bottom, 0px))' }}
        >
          {toastMsg}
        </div>
      )}
    </div>
  );
}
