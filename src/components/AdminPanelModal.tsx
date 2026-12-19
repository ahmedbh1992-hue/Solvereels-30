import React, { useMemo, useState } from 'react';
import {
  BadgeCheck,
  CheckCircle2,
  Globe,
  MessageCircle,
  Pin,
  Search,
  Shield,
  Users,
  Wallet,
  X,
} from 'lucide-react';
import {
  AdminChatThread,
  AppLanguage,
  CreatorAccount,
  ReelVideo,
  TrustedDomainsConfig,
  UserPrivateProfile,
  WithdrawalRequest,
  formatShortDate,
  normalizeTrustedDomainInput,
} from '../types/models';
import { AppStrings } from '../i18n/strings';
import { uploadToCloudinary } from '../services/cloudinary';
import {
  adminMarkWithdrawalPaid,
  adminRestoreReel,
  adminSaveMonetizationRate,
  adminSaveTrustedDomains,
  adminTogglePinReel,
  adminToggleSubAdmin,
  adminUpdateCreatorModeration,
} from '../services/firestoreService';

interface AdminPanelModalProps {
  open: boolean;
  currentUser: UserPrivateProfile;
  language: AppLanguage;
  strings: AppStrings;
  reels: ReelVideo[];
  creators: CreatorAccount[];
  allUsers: UserPrivateProfile[];
  chatThreads: AdminChatThread[];
  withdrawals: WithdrawalRequest[];
  ratePer1000: number;
  trustedDomains: TrustedDomainsConfig;
  onClose: () => void;
  onOpenChatWithUser: (member: {
    userId: string;
    handle: string;
    displayName: string;
    avatarUrl: string;
  }) => void;
  onToast: (msg: string) => void;
}

type AdminTab = 'INBOX' | 'REVIEW' | 'MEMBERS' | 'PAYOUTS' | 'DOMAINS';

export const AdminPanelModal: React.FC<AdminPanelModalProps> = ({
  open,
  currentUser,
  language,
  strings,
  reels,
  creators,
  allUsers,
  chatThreads,
  withdrawals,
  ratePer1000,
  trustedDomains,
  onClose,
  onOpenChatWithUser,
  onToast,
}) => {
  const [tab, setTab] = useState<AdminTab>('INBOX');
  const [memberSearch, setMemberSearch] = useState('');
  const [rpmInput, setRpmInput] = useState(String(ratePer1000));
  const [storeInput, setStoreInput] = useState(trustedDomains.storeDomains.join(', '));
  const [cpaInput, setCpaInput] = useState(trustedDomains.cpaOfferDomains.join(', '));
  const [appInput, setAppInput] = useState(trustedDomains.officialAppDomains.join(', '));
  const [siteInput, setSiteInput] = useState(trustedDomains.verifiedSiteDomains.join(', '));

  React.useEffect(() => {
    setRpmInput(String(ratePer1000));
  }, [ratePer1000]);

  React.useEffect(() => {
    setStoreInput(trustedDomains.storeDomains.join(', '));
    setCpaInput(trustedDomains.cpaOfferDomains.join(', '));
    setAppInput(trustedDomains.officialAppDomains.join(', '));
    setSiteInput(trustedDomains.verifiedSiteDomains.join(', '));
  }, [trustedDomains]);

  const underReview = useMemo(() => reels.filter((r) => r.isUnderReview || r.reportCount > 0), [reels]);
  const unreadTotal = useMemo(
    () => chatThreads.reduce((acc, t) => acc + t.unreadByAdmin, 0),
    [chatThreads]
  );

  const filteredMembers = useMemo(() => {
    const q = memberSearch.trim().toLowerCase().replace(/^@/, '');
    if (!q) return creators;
    return creators.filter(
      (c) => c.handle.toLowerCase().includes(q) || c.displayName.toLowerCase().includes(q)
    );
  }, [creators, memberSearch]);

  if (!open) return null;

  const parseDomains = (raw: string) =>
    Array.from(
      new Set(
        raw
          .split(/[\n,;]+/)
          .map(normalizeTrustedDomainInput)
          .filter(Boolean)
      )
    );

  const handleSaveConfig = async () => {
    const rpm = Number(rpmInput);
    if (Number.isFinite(rpm)) {
      await adminSaveMonetizationRate(currentUser.uid, rpm);
    }
    await adminSaveTrustedDomains(currentUser.uid, {
      storeDomains: parseDomains(storeInput),
      cpaOfferDomains: parseDomains(cpaInput),
      officialAppDomains: parseDomains(appInput),
      verifiedSiteDomains: parseDomains(siteInput),
    });
    onToast(strings.postUpdatedToast);
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/85 p-0 backdrop-blur-sm sm:p-4"
      onClick={onClose}
    >
      <div
        className="flex h-full w-full max-w-4xl flex-col overflow-hidden bg-[#090B10] sm:h-[88vh] sm:rounded-3xl sm:border sm:border-white/10"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-white/10 bg-[#131722] px-5 py-3.5">
          <div className="flex items-center gap-2 text-[#FFB020]">
            <Shield className="h-5 w-5" />
            <h2 className="text-base font-extrabold text-[#F8FAFC]">{strings.adminPanelTitle}</h2>
          </div>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Tabs */}
        <div className="flex gap-1.5 overflow-x-auto border-b border-white/10 bg-[#131722] px-4 py-2 no-scrollbar">
          {[
            { id: 'INBOX' as AdminTab, label: `${strings.adminInboxTitle}${unreadTotal ? ` (${unreadTotal})` : ''}`, icon: MessageCircle },
            { id: 'REVIEW' as AdminTab, label: `${language === 'AR' ? 'مراجعة البلاغات' : 'Reports'} (${underReview.length})`, icon: Shield },
            { id: 'MEMBERS' as AdminTab, label: `${language === 'AR' ? 'الأعضاء' : 'Members'} (${creators.length})`, icon: Users },
            { id: 'PAYOUTS' as AdminTab, label: `${language === 'AR' ? 'السحوبات' : 'Payouts'} (${withdrawals.length})`, icon: Wallet },
            { id: 'DOMAINS' as AdminTab, label: language === 'AR' ? 'الأرباح والنطاقات' : 'RPM & Domains', icon: Globe },
          ].map((t) => {
            const Icon = t.icon;
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => setTab(t.id)}
                className={`flex shrink-0 items-center gap-1.5 rounded-xl px-3 py-2 text-xs font-bold transition ${
                  tab === t.id
                    ? 'bg-[#FFB020] text-[#090B10]'
                    : 'bg-[#1B2030] text-[#94A3B8] hover:text-white'
                }`}
              >
                <Icon className="h-3.5 w-3.5" />
                <span>{t.label}</span>
              </button>
            );
          })}
        </div>

        <div className="flex-1 overflow-y-auto p-4 space-y-4">
          {tab === 'INBOX' && (
            <div className="space-y-4">
              <div className="flex items-center gap-2 rounded-2xl border border-white/10 bg-[#131722] px-3.5 py-2.5">
                <Search className="h-4 w-4 text-[#00E5C3]" />
                <input
                  type="text"
                  value={memberSearch}
                  onChange={(e) => setMemberSearch(e.target.value)}
                  placeholder={language === 'AR' ? 'ابحث باسم المستخدم (@username) لبدء محادثة جديدة...' : 'Search @username to start a chat...'}
                  className="flex-1 bg-transparent text-xs text-[#F8FAFC] outline-none"
                />
              </div>

              {memberSearch.trim() && (
                <div className="space-y-1.5 rounded-2xl border border-[#00E5C3]/30 bg-[#131722] p-3">
                  <div className="text-[11px] font-bold text-[#00E5C3]">
                    {language === 'AR' ? 'بدء محادثة مع عضو:' : 'Start chat with member:'}
                  </div>
                  {filteredMembers.slice(0, 6).map((c) => (
                    <button
                      key={c.uid}
                      type="button"
                      onClick={() =>
                        onOpenChatWithUser({
                          userId: c.uid,
                          handle: c.handle,
                          displayName: c.displayName,
                          avatarUrl: c.avatarUrl,
                        })
                      }
                      className="flex w-full items-center justify-between rounded-xl bg-[#1B2030] px-3 py-2 text-start text-xs font-bold text-[#F8FAFC] hover:bg-white/10"
                    >
                      <span>
                        {c.displayName} <span className="text-[#94A3B8]" dir="ltr">{c.handle}</span>
                      </span>
                      <MessageCircle className="h-4 w-4 text-[#00E5C3]" />
                    </button>
                  ))}
                </div>
              )}

              <div className="space-y-2">
                {chatThreads.length === 0 ? (
                  <div className="py-12 text-center text-xs text-[#94A3B8]">{strings.noMessagesYet}</div>
                ) : (
                  chatThreads.map((th) => (
                    <button
                      key={th.userId}
                      type="button"
                      onClick={() =>
                        onOpenChatWithUser({
                          userId: th.userId,
                          handle: th.userHandle,
                          displayName: th.userDisplayName,
                          avatarUrl: th.userAvatarUrl,
                        })
                      }
                      className="flex w-full items-center justify-between gap-3 rounded-2xl border border-white/10 bg-[#131722] p-3.5 text-start hover:border-[#00E5C3]/50"
                    >
                      <div className="min-w-0 flex-1">
                        <div className="flex items-center gap-2">
                          <span className="truncate text-sm font-bold text-[#F8FAFC]">
                            {th.userDisplayName}
                          </span>
                          <span className="text-[11px] text-[#94A3B8]" dir="ltr">
                            {th.userHandle}
                          </span>
                        </div>
                        <p className="mt-0.5 truncate text-xs text-[#94A3B8]">
                          {th.lastMessageText}
                        </p>
                      </div>
                      <div className="flex flex-col items-end gap-1">
                        <span className="text-[10px] text-[#94A3B8]">
                          {formatShortDate(th.lastMessageAtMillis, language)}
                        </span>
                        {th.unreadByAdmin > 0 && (
                          <span className="rounded-full bg-[#FF4D67] px-2 py-0.5 text-[10px] font-bold text-white">
                            {th.unreadByAdmin}
                          </span>
                        )}
                      </div>
                    </button>
                  ))
                )}
              </div>
            </div>
          )}

          {tab === 'REVIEW' && (
            <div className="space-y-2.5">
              {underReview.length === 0 ? (
                <div className="py-12 text-center text-xs text-[#94A3B8]">
                  {language === 'AR' ? 'لا توجد بلاغات حالياً.' : 'No flagged reels.'}
                </div>
              ) : (
                underReview.map((r) => (
                  <div
                    key={r.id}
                    className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-white/10 bg-[#131722] p-3.5"
                  >
                    <div>
                      <div className="text-sm font-bold text-[#F8FAFC]">{r.titleAr || r.titleEn}</div>
                      <div className="text-xs text-[#FF4D67]">
                        Reports: {r.reportCount} • {r.isUnderReview ? 'Hidden' : 'Visible'}
                      </div>
                    </div>
                    <div className="flex gap-2">
                      <button
                        type="button"
                        onClick={() => adminTogglePinReel(r.id, !r.isPinned)}
                        className="rounded-xl bg-[#FFB020]/15 px-3 py-1.5 text-xs font-bold text-[#FFB020]"
                      >
                        <Pin className="inline h-3.5 w-3.5" /> {r.isPinned ? 'Unpin' : 'Pin'}
                      </button>
                      <button
                        type="button"
                        onClick={() => adminRestoreReel(r.id)}
                        className="rounded-xl bg-[#0D3327] px-3 py-1.5 text-xs font-bold text-[#10B981]"
                      >
                        Restore
                      </button>
                    </div>
                  </div>
                ))
              )}
            </div>
          )}

          {tab === 'MEMBERS' && (
            <div className="space-y-2.5">
              {creators.map((c) => {
                const userRec = allUsers.find((u) => u.uid === c.uid);
                return (
                  <div
                    key={c.uid}
                    className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-white/10 bg-[#131722] p-3.5"
                  >
                    <div>
                      <div className="flex items-center gap-1.5 text-sm font-bold text-[#F8FAFC]">
                        <span>{c.displayName}</span>
                        {c.isVerified && <BadgeCheck className="h-4 w-4 text-[#00E5C3]" />}
                      </div>
                      <div className="text-xs text-[#94A3B8]" dir="ltr">
                        {c.handle} • {c.paidClicksBalance} clicks • ${c.viewsEarnings.toFixed(3)}
                      </div>
                    </div>
                    <div className="flex flex-wrap gap-1.5">
                      <button
                        type="button"
                        onClick={() =>
                          adminUpdateCreatorModeration(c.uid, {
                            paidClicksBalance: c.paidClicksBalance + 200,
                          })
                        }
                        className="rounded-lg bg-[#00E5C3]/15 px-2.5 py-1 text-[11px] font-bold text-[#00E5C3]"
                      >
                        +200
                      </button>
                      <button
                        type="button"
                        onClick={() => adminUpdateCreatorModeration(c.uid, { vip: !c.isVip })}
                        className="rounded-lg bg-[#FFB020]/15 px-2.5 py-1 text-[11px] font-bold text-[#FFB020]"
                      >
                        {c.isVip ? 'VIP ✓' : 'VIP'}
                      </button>
                      <button
                        type="button"
                        onClick={() => adminUpdateCreatorModeration(c.uid, { verified: !c.isVerified })}
                        className="rounded-lg bg-[#0D3327] px-2.5 py-1 text-[11px] font-bold text-[#10B981]"
                      >
                        {c.isVerified ? 'Unverify' : 'Verify'}
                      </button>
                      <button
                        type="button"
                        onClick={() => adminUpdateCreatorModeration(c.uid, { banned: !c.isBanned })}
                        className="rounded-lg bg-[#FF4D67]/15 px-2.5 py-1 text-[11px] font-bold text-[#FF4D67]"
                      >
                        {c.isBanned ? 'Unban' : 'Ban'}
                      </button>
                      {currentUser.isSuperAdmin && userRec && !userRec.isSuperAdmin && (
                        <button
                          type="button"
                          onClick={() =>
                            adminToggleSubAdmin(userRec.uid, userRec.email, !userRec.isAdmin)
                          }
                          className="rounded-lg bg-white/10 px-2.5 py-1 text-[11px] font-bold text-white"
                        >
                          {userRec.isAdmin ? 'Remove Admin' : 'Make Admin'}
                        </button>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          )}

          {tab === 'PAYOUTS' && (
            <div className="space-y-2.5">
              {withdrawals.length === 0 ? (
                <div className="py-12 text-center text-xs text-[#94A3B8]">
                  {language === 'AR' ? 'لا توجد طلبات سحب.' : 'No withdrawal requests.'}
                </div>
              ) : (
                withdrawals.map((w) => (
                  <div
                    key={w.id}
                    className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-white/10 bg-[#131722] p-3.5"
                  >
                    <div>
                      <div className="text-sm font-bold text-[#F8FAFC]">
                        {w.creatorHandle} — ${w.amountUsd.toFixed(2)}
                      </div>
                      <div className="text-xs text-[#94A3B8]" dir="ltr">
                        {w.paymentMethod} • {w.fullName} • {w.accountOrWallet}
                      </div>
                    </div>
                    {w.status === 'PAID' ? (
                      <span className="inline-flex items-center gap-1 rounded-full bg-[#0D3327] px-3 py-1 text-xs font-bold text-[#10B981]">
                        <CheckCircle2 className="h-3.5 w-3.5" /> PAID
                      </span>
                    ) : (
                      <label className="cursor-pointer rounded-xl bg-[#00E5C3] px-3 py-1.5 text-xs font-extrabold text-[#090B10]">
                        Mark Paid (+Proof)
                        <input
                          type="file"
                          accept="image/*"
                          className="hidden"
                          onChange={async (e) => {
                            const f = e.target.files?.[0];
                            const proofUrl = f ? await uploadToCloudinary(f, false) : '';
                            await adminMarkWithdrawalPaid(w, proofUrl);
                            onToast(strings.postUpdatedToast);
                          }}
                        />
                      </label>
                    )}
                  </div>
                ))
              )}
            </div>
          )}

          {tab === 'DOMAINS' && (
            <div className="space-y-3 rounded-2xl border border-white/10 bg-[#131722] p-4">
              <div>
                <label className="text-xs font-bold text-[#00E5C3]">
                  RPM ($ per 1,000 Views)
                </label>
                <input
                  type="number"
                  step="0.1"
                  value={rpmInput}
                  onChange={(e) => setRpmInput(e.target.value)}
                  className="mt-1 w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-sm text-[#F8FAFC] outline-none"
                />
              </div>
              <div>
                <label className="text-xs font-bold text-[#F8FAFC]">Store Domains</label>
                <textarea
                  value={storeInput}
                  onChange={(e) => setStoreInput(e.target.value)}
                  rows={2}
                  className="mt-1 w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs font-mono text-[#F8FAFC] outline-none"
                  dir="ltr"
                />
              </div>
              <div>
                <label className="text-xs font-bold text-[#F8FAFC]">CPA Offer Domains</label>
                <textarea
                  value={cpaInput}
                  onChange={(e) => setCpaInput(e.target.value)}
                  rows={2}
                  className="mt-1 w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs font-mono text-[#F8FAFC] outline-none"
                  dir="ltr"
                />
              </div>
              <div>
                <label className="text-xs font-bold text-[#F8FAFC]">Official App Domains</label>
                <textarea
                  value={appInput}
                  onChange={(e) => setAppInput(e.target.value)}
                  rows={2}
                  className="mt-1 w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs font-mono text-[#F8FAFC] outline-none"
                  dir="ltr"
                />
              </div>
              <div>
                <label className="text-xs font-bold text-[#F8FAFC]">Verified Site Domains</label>
                <textarea
                  value={siteInput}
                  onChange={(e) => setSiteInput(e.target.value)}
                  rows={2}
                  className="mt-1 w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs font-mono text-[#F8FAFC] outline-none"
                  dir="ltr"
                />
              </div>
              <button
                type="button"
                onClick={handleSaveConfig}
                className="rounded-xl bg-[#00E5C3] px-5 py-2.5 text-xs font-extrabold text-[#090B10]"
              >
                {strings.saveChangesButton}
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
