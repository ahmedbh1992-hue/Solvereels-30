import React, { useState } from 'react';
import {
  BadgeCheck,
  Bell,
  Edit3,
  Eye,
  Heart,
  LogOut,
  MessageCircle,
  MoreVertical,
  Package,
  Share2,
  Shield,
  Wallet,
  X,
} from 'lucide-react';
import {
  AppLanguage,
  CreatorAccount,
  GuideArticle,
  ReelVideo,
  UserPrivateProfile,
  buildProfileShareUrl,
  formatCompactCount,
  formatShortDate,
  formatUsdEarnings,
} from '../types/models';
import { AppStrings } from '../i18n/strings';
import { uploadToCloudinary } from '../services/cloudinary';
import { updateOwnProfile } from '../services/firestoreService';

interface ProfileModalProps {
  open: boolean;
  creator: CreatorAccount | null;
  currentUser: UserPrivateProfile | null;
  language: AppLanguage;
  strings: AppStrings;
  reels: ReelVideo[];
  guides: GuideArticle[];
  isFollowing: boolean;
  onClose: () => void;
  onToggleFollow: () => void;
  onOpenChatAdmin: () => void;
  onOpenPackages: () => void;
  onOpenWithdraw: () => void;
  onSignOut: () => void;
  onSelectReel: (reel: ReelVideo) => void;
  onSelectGuide: (guide: GuideArticle) => void;
  onEditReel: (reel: ReelVideo) => void;
  onDeleteReel: (reel: ReelVideo) => void;
  onEditGuide: (guide: GuideArticle) => void;
  onDeleteGuide: (guide: GuideArticle) => void;
  onOpenNotifications?: () => void;
  unreadNotifications?: number;
  isAdmin?: boolean;
  onOpenAdmin?: () => void;
  unreadAdminChats?: number;
  onToast: (msg: string) => void;
}

export const ProfileModal: React.FC<ProfileModalProps> = ({
  open,
  creator,
  currentUser,
  language,
  strings,
  reels,
  guides,
  isFollowing,
  onClose,
  onToggleFollow,
  onOpenChatAdmin,
  onOpenPackages,
  onOpenWithdraw,
  onSignOut,
  onSelectReel,
  onSelectGuide,
  onEditReel,
  onDeleteReel,
  onEditGuide,
  onDeleteGuide,
  onOpenNotifications,
  unreadNotifications = 0,
  isAdmin = false,
  onOpenAdmin,
  unreadAdminChats = 0,
  onToast,
}) => {
  const [tab, setTab] = useState<'REELS' | 'GUIDES' | 'SAVED'>('REELS');
  const [menuKey, setMenuKey] = useState<string | null>(null);
  const [editingProfile, setEditingProfile] = useState(false);
  const [editName, setEditName] = useState('');
  const [editHandle, setEditHandle] = useState('');
  const [editAvatarFile, setEditAvatarFile] = useState<File | null>(null);
  const [savingProfile, setSavingProfile] = useState(false);

  if (!open || !creator) return null;

  const isOwn = Boolean(currentUser && currentUser.uid === creator.uid);
  const creatorReels = reels.filter((r) => r.creatorUid === creator.uid);
  const creatorGuides = guides.filter((g) => g.creatorUid === creator.uid);
  const savedReels = isOwn
    ? reels.filter((r) => currentUser?.savedVideoIds.includes(r.id))
    : [];

  const handleShareProfile = async () => {
    const url = buildProfileShareUrl(creator.handle);
    if (navigator.share) {
      try {
        await navigator.share({ title: `${creator.displayName} (${creator.handle})`, url });
        return;
      } catch {
        // Fallback to copy
      }
    }
    try {
      await navigator.clipboard.writeText(url);
    } catch {
      const ta = document.createElement('textarea');
      ta.value = url;
      document.body.appendChild(ta);
      ta.select();
      document.execCommand('copy');
      document.body.removeChild(ta);
    }
    onToast(strings.profileLinkCopied);
  };

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!currentUser) return;
    setSavingProfile(true);
    try {
      let avatarUrl = currentUser.avatarUrl;
      if (editAvatarFile) {
        avatarUrl = await uploadToCloudinary(editAvatarFile, false);
      }
      await updateOwnProfile(currentUser.uid, editName, editHandle, avatarUrl);
      setEditingProfile(false);
      onToast(strings.postUpdatedToast);
    } finally {
      setSavingProfile(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-0 backdrop-blur-sm sm:p-4"
      onClick={onClose}
    >
      <div
        className="flex h-full w-full max-w-2xl flex-col overflow-hidden bg-[#090B10] sm:h-auto sm:max-h-[90vh] sm:rounded-3xl sm:border sm:border-white/10"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="flex items-center justify-between border-b border-white/10 bg-[#131722] px-4 py-3">
          <div className="flex items-center gap-2">
            <span className="text-sm font-extrabold text-[#F8FAFC]" dir="ltr">
              {creator.handle}
            </span>
            {creator.isVerified && <BadgeCheck className="h-4 w-4 text-[#00E5C3]" />}
            {creator.isVip && (
              <span className="rounded-full bg-[#FFB020]/20 px-2 py-0.5 text-[10px] font-bold text-[#FFB020]">
                {strings.vipBadge}
              </span>
            )}
          </div>
          <div className="flex items-center gap-1.5">
            {isOwn && onOpenNotifications && (
              <button
                type="button"
                onClick={onOpenNotifications}
                className="relative flex h-8 w-8 items-center justify-center rounded-full bg-white/5 text-[#F8FAFC] hover:bg-white/10"
                aria-label={strings.notificationsTitle}
                title={strings.notificationsTitle}
              >
                <Bell className="h-4 w-4" />
                {unreadNotifications > 0 && (
                  <span className="absolute -end-0.5 -top-0.5 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-[#FF4D67] px-1 text-[9px] font-bold text-white">
                    {unreadNotifications > 9 ? '9+' : unreadNotifications}
                  </span>
                )}
              </button>
            )}
            {isOwn && isAdmin && onOpenAdmin && (
              <button
                type="button"
                onClick={() => {
                  onClose();
                  onOpenAdmin();
                }}
                className="relative flex h-8 w-8 items-center justify-center rounded-full border border-[#FFB020]/40 bg-[#FFB020]/15 text-[#FFB020] hover:bg-[#FFB020]/25"
                aria-label={strings.adminPanelTitle}
                title={strings.adminPanelTitle}
              >
                <Shield className="h-4 w-4" />
                {unreadAdminChats > 0 && (
                  <span className="absolute -end-0.5 -top-0.5 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-[#FF4D67] px-1 text-[9px] font-bold text-white">
                    {unreadAdminChats > 9 ? '9+' : unreadAdminChats}
                  </span>
                )}
              </button>
            )}
            {isOwn && (
              <button
                type="button"
                onClick={onSignOut}
                className="flex h-8 items-center gap-1 rounded-full bg-white/5 px-3 text-xs font-bold text-[#FF4D67] hover:bg-[#FF4D67]/15"
              >
                <LogOut className="h-3.5 w-3.5" />
                <span className="hidden sm:inline">{strings.signOutLabel}</span>
              </button>
            )}
            <button
              type="button"
              onClick={onClose}
              className="flex h-8 w-8 items-center justify-center rounded-full bg-white/10 text-white"
              aria-label={strings.closeLabel}
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        </div>

        <div className="flex-1 overflow-y-auto p-4 sm:p-5 space-y-5">
          {/* Creator Card */}
          <div className="flex flex-col items-center gap-3 rounded-3xl border border-white/10 bg-[#131722] p-5 text-center sm:flex-row sm:text-start">
            <div className="flex h-20 w-20 shrink-0 items-center justify-center overflow-hidden rounded-full border-2 border-[#00E5C3] bg-[#1B2030] text-2xl font-black text-[#00E5C3]">
              {creator.avatarUrl ? (
                <img src={creator.avatarUrl} alt="" className="h-full w-full object-cover" />
              ) : (
                creator.avatarInitials
              )}
            </div>

            <div className="min-w-0 flex-1 space-y-1">
              <h2 className="text-xl font-black text-[#F8FAFC]">{creator.displayName}</h2>
              <div className="text-xs font-semibold text-[#94A3B8]" dir="ltr">
                {creator.handle}
              </div>
              <div className="flex flex-wrap justify-center gap-4 pt-1 text-xs sm:justify-start">
                <div>
                  <span className="font-black text-[#F8FAFC]">
                    {formatCompactCount(creator.followersCount)}
                  </span>{' '}
                  <span className="text-[#94A3B8]">{strings.followersLabel}</span>
                </div>
                <div>
                  <span className="font-black text-[#F8FAFC]">
                    {formatCompactCount(creator.totalViews)}
                  </span>{' '}
                  <span className="text-[#94A3B8]">{strings.viewsLabel}</span>
                </div>
                <div>
                  <span className="font-black text-[#F8FAFC]">
                    {creatorReels.length + creatorGuides.length}
                  </span>{' '}
                  <span className="text-[#94A3B8]">
                    {language === 'AR' ? 'منشور' : 'Posts'}
                  </span>
                </div>
              </div>
            </div>

            <div className="flex flex-wrap justify-center gap-2">
              {!isOwn ? (
                <button
                  type="button"
                  onClick={onToggleFollow}
                  className={`rounded-xl px-4 py-2 text-xs font-extrabold transition ${
                    isFollowing
                      ? 'border border-[#00E5C3]/50 bg-[#00E5C3]/15 text-[#00E5C3]'
                      : 'bg-[#FF4D67] text-white hover:bg-[#ff3654]'
                  }`}
                >
                  {isFollowing ? strings.followingButton : strings.followButton}
                </button>
              ) : (
                <button
                  type="button"
                  onClick={() => {
                    setEditName(creator.displayName);
                    setEditHandle(creator.handle);
                    setEditingProfile((v) => !v);
                  }}
                  className="flex items-center gap-1 rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs font-bold text-[#F8FAFC] hover:bg-white/10"
                >
                  <Edit3 className="h-3.5 w-3.5" />
                  <span>{strings.editProfileLabel}</span>
                </button>
              )}

              <button
                type="button"
                onClick={handleShareProfile}
                className="flex items-center gap-1.5 rounded-xl border border-[#00E5C3]/40 bg-[#00E5C3]/10 px-3 py-2 text-xs font-bold text-[#00E5C3] hover:bg-[#00E5C3]/20"
              >
                <Share2 className="h-3.5 w-3.5" />
                <span>{strings.shareProfileButton}</span>
              </button>
            </div>
          </div>

          {/* Edit Own Profile Drawer */}
          {isOwn && editingProfile && (
            <form
              onSubmit={handleSaveProfile}
              className="space-y-3 rounded-2xl border border-[#00E5C3]/30 bg-[#131722] p-4"
            >
              <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
                <input
                  type="text"
                  value={editName}
                  onChange={(e) => setEditName(e.target.value)}
                  placeholder={strings.displayNameLabel}
                  className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] outline-none"
                />
                <input
                  type="text"
                  value={editHandle}
                  onChange={(e) => setEditHandle(e.target.value)}
                  placeholder={strings.handleLabel}
                  className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] outline-none"
                  dir="ltr"
                />
              </div>
              <div className="flex flex-wrap items-center justify-between gap-2">
                <label className="cursor-pointer rounded-xl bg-white/5 px-3 py-1.5 text-xs font-semibold text-[#94A3B8] hover:text-white">
                  {editAvatarFile ? editAvatarFile.name : (language === 'AR' ? '📷 تغيير الصورة' : '📷 Change Avatar')}
                  <input
                    type="file"
                    accept="image/*"
                    className="hidden"
                    onChange={(e) => setEditAvatarFile(e.target.files?.[0] || null)}
                  />
                </label>
                <button
                  type="submit"
                  disabled={savingProfile}
                  className="rounded-xl bg-[#00E5C3] px-4 py-1.5 text-xs font-extrabold text-[#090B10]"
                >
                  {strings.saveChangesButton}
                </button>
              </div>
            </form>
          )}

          {/* Own Wallet & Admin Chat Actions */}
          {isOwn && (
            <div className="space-y-3">
              <div className="grid grid-cols-2 gap-3">
                <div className="rounded-2xl border border-[#00E5C3]/25 bg-[#0D3327]/40 p-3.5">
                  <div className="text-[11px] font-bold text-[#94A3B8]">
                    {strings.earningsWalletTitle}
                  </div>
                  <div className="mt-1 text-2xl font-black text-[#00E5C3]">
                    {formatUsdEarnings(creator.viewsEarnings)}
                  </div>
                  <button
                    type="button"
                    onClick={onOpenWithdraw}
                    className="mt-2 inline-flex items-center gap-1 rounded-lg bg-[#00E5C3] px-2.5 py-1 text-[11px] font-extrabold text-[#090B10]"
                  >
                    <Wallet className="h-3.5 w-3.5" />
                    <span>{strings.withdrawButton}</span>
                  </button>
                </div>

                <div className="rounded-2xl border border-[#FFB020]/25 bg-[#131722] p-3.5">
                  <div className="text-[11px] font-bold text-[#94A3B8]">
                    {strings.clicksBalanceLabel}
                  </div>
                  <div className="mt-1 text-2xl font-black text-[#FFB020]">
                    {creator.isVip ? '∞ VIP' : creator.paidClicksBalance}
                  </div>
                  <button
                    type="button"
                    onClick={onOpenPackages}
                    className="mt-2 inline-flex items-center gap-1 rounded-lg bg-[#FFB020] px-2.5 py-1 text-[11px] font-extrabold text-[#090B10]"
                  >
                    <Package className="h-3.5 w-3.5" />
                    <span>{strings.packagesButton}</span>
                  </button>
                </div>
              </div>

              <button
                type="button"
                onClick={onOpenChatAdmin}
                className="flex w-full items-center justify-center gap-2 rounded-2xl border border-[#00E5C3]/45 bg-[#1B2030] py-3 text-sm font-extrabold text-[#00E5C3] hover:bg-[#00E5C3]/10"
              >
                <MessageCircle className="h-4 w-4" />
                <span>{strings.chatWithAdminButton}</span>
              </button>
            </div>
          )}

          {/* Tabs */}
          <div className="flex gap-1 rounded-2xl bg-[#131722] p-1 border border-white/10">
            <button
              type="button"
              onClick={() => setTab('REELS')}
              className={`flex-1 rounded-xl py-2 text-xs font-bold ${
                tab === 'REELS' ? 'bg-[#FF4D67] text-white' : 'text-[#94A3B8]'
              }`}
            >
              {strings.myReelsTab} ({creatorReels.length})
            </button>
            <button
              type="button"
              onClick={() => setTab('GUIDES')}
              className={`flex-1 rounded-xl py-2 text-xs font-bold ${
                tab === 'GUIDES' ? 'bg-[#00E5C3] text-[#090B10]' : 'text-[#94A3B8]'
              }`}
            >
              {strings.myGuidesTab} ({creatorGuides.length})
            </button>
            {isOwn && (
              <button
                type="button"
                onClick={() => setTab('SAVED')}
                className={`flex-1 rounded-xl py-2 text-xs font-bold ${
                  tab === 'SAVED' ? 'bg-white/15 text-white' : 'text-[#94A3B8]'
                }`}
              >
                {strings.savedTab} ({savedReels.length})
              </button>
            )}
          </div>

          {/* Content List */}
          {tab === 'REELS' && (
            <div className="space-y-2.5">
              {creatorReels.length === 0 ? (
                <div className="py-10 text-center text-xs text-[#94A3B8]">{strings.noReelsFound}</div>
              ) : (
                creatorReels.map((r) => (
                  <div
                    key={r.id}
                    className="relative flex items-center justify-between gap-3 rounded-2xl border border-white/10 bg-[#131722] p-3"
                  >
                    <button
                      type="button"
                      onClick={() => {
                        onSelectReel(r);
                        onClose();
                      }}
                      className="min-w-0 flex-1 text-start"
                    >
                      <div className="truncate text-sm font-bold text-[#F8FAFC]">
                        {language === 'AR' ? r.titleAr || r.titleEn : r.titleEn || r.titleAr}
                      </div>
                      <div className="mt-1 flex items-center gap-3 text-[11px] text-[#94A3B8]">
                        <span className="inline-flex items-center gap-1 text-[#00E5C3]">
                          <Eye className="h-3.5 w-3.5" />
                          {formatCompactCount(r.viewsCount)}
                        </span>
                        <span className="inline-flex items-center gap-1 text-[#FF4D67]">
                          <Heart className="h-3.5 w-3.5" />
                          {formatCompactCount(r.likesCount)}
                        </span>
                        <span>{formatShortDate(r.createdAtMillis, language)}</span>
                      </div>
                    </button>
                    {isOwn && (
                      <div className="relative">
                        <button
                          type="button"
                          onClick={() => setMenuKey(menuKey === r.id ? null : r.id)}
                          className="flex h-8 w-8 items-center justify-center rounded-full bg-white/5 text-[#94A3B8] hover:text-white"
                          aria-label="Options"
                        >
                          <MoreVertical className="h-4 w-4" />
                        </button>
                        {menuKey === r.id && (
                          <div className="absolute end-0 top-9 z-20 min-w-[125px] overflow-hidden rounded-2xl border border-white/10 bg-[#1B2030] shadow-xl">
                            <button
                              type="button"
                              onClick={() => {
                                setMenuKey(null);
                                onEditReel(r);
                              }}
                              className="block w-full px-3.5 py-2.5 text-start text-xs font-semibold text-[#F8FAFC] hover:bg-white/5"
                            >
                              {strings.editPostLabel}
                            </button>
                            <button
                              type="button"
                              onClick={() => {
                                setMenuKey(null);
                                onDeleteReel(r);
                              }}
                              className="block w-full px-3.5 py-2.5 text-start text-xs font-semibold text-[#FF4D67] hover:bg-white/5"
                            >
                              {strings.deletePostLabel}
                            </button>
                          </div>
                        )}
                      </div>
                    )}
                  </div>
                ))
              )}
            </div>
          )}

          {tab === 'GUIDES' && (
            <div className="space-y-2.5">
              {creatorGuides.length === 0 ? (
                <div className="py-10 text-center text-xs text-[#94A3B8]">{strings.guidesEmptyTitle}</div>
              ) : (
                creatorGuides.map((g) => (
                  <div
                    key={g.id}
                    className="relative flex items-center justify-between gap-3 rounded-2xl border border-white/10 bg-[#131722] p-3"
                  >
                    <button
                      type="button"
                      onClick={() => {
                        onSelectGuide(g);
                        onClose();
                      }}
                      className="min-w-0 flex-1 text-start"
                    >
                      <div className="truncate text-sm font-bold text-[#F8FAFC]">{g.title}</div>
                      <div className="mt-1 flex items-center gap-3 text-[11px] text-[#94A3B8]">
                        <span className="inline-flex items-center gap-1 text-[#00E5C3]">
                          <Eye className="h-3.5 w-3.5" />
                          {strings.viewsCountFormat.replace('%s', formatCompactCount(g.views))}
                        </span>
                        <span>{formatShortDate(g.createdAtMillis, language)}</span>
                      </div>
                    </button>
                    {isOwn && (
                      <div className="relative">
                        <button
                          type="button"
                          onClick={() => setMenuKey(menuKey === g.id ? null : g.id)}
                          className="flex h-8 w-8 items-center justify-center rounded-full bg-white/5 text-[#94A3B8] hover:text-white"
                          aria-label="Options"
                        >
                          <MoreVertical className="h-4 w-4" />
                        </button>
                        {menuKey === g.id && (
                          <div className="absolute end-0 top-9 z-20 min-w-[125px] overflow-hidden rounded-2xl border border-white/10 bg-[#1B2030] shadow-xl">
                            <button
                              type="button"
                              onClick={() => {
                                setMenuKey(null);
                                onEditGuide(g);
                              }}
                              className="block w-full px-3.5 py-2.5 text-start text-xs font-semibold text-[#F8FAFC] hover:bg-white/5"
                            >
                              {strings.editPostLabel}
                            </button>
                            <button
                              type="button"
                              onClick={() => {
                                setMenuKey(null);
                                onDeleteGuide(g);
                              }}
                              className="block w-full px-3.5 py-2.5 text-start text-xs font-semibold text-[#FF4D67] hover:bg-white/5"
                            >
                              {strings.deletePostLabel}
                            </button>
                          </div>
                        )}
                      </div>
                    )}
                  </div>
                ))
              )}
            </div>
          )}

          {tab === 'SAVED' && (
            <div className="space-y-2.5">
              {savedReels.length === 0 ? (
                <div className="py-10 text-center text-xs text-[#94A3B8]">{strings.noReelsFound}</div>
              ) : (
                savedReels.map((r) => (
                  <button
                    key={r.id}
                    type="button"
                    onClick={() => {
                      onSelectReel(r);
                      onClose();
                    }}
                    className="flex w-full items-center justify-between rounded-2xl border border-white/10 bg-[#131722] p-3 text-start"
                  >
                    <div className="min-w-0">
                      <div className="truncate text-sm font-bold text-[#F8FAFC]">
                        {language === 'AR' ? r.titleAr || r.titleEn : r.titleEn || r.titleAr}
                      </div>
                      <div className="text-[11px] text-[#94A3B8]" dir="ltr">
                        {r.creatorHandle}
                      </div>
                    </div>
                    <span className="inline-flex items-center gap-1 text-xs text-[#00E5C3]">
                      <Eye className="h-3.5 w-3.5" />
                      {formatCompactCount(r.viewsCount)}
                    </span>
                  </button>
                ))
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
