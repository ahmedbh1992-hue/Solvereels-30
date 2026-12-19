import React, { useEffect, useMemo, useState } from 'react';
import { ExternalLink, Flag, Heart, Send, X } from 'lucide-react';
import {
  ACTION_EMOJI,
  AffiliateBanner,
  AppLanguage,
  CommentSort,
  REPORT_REASONS,
  ReelComment,
  ReportReason,
  TrustedDomainsConfig,
  UserPrivateProfile,
  formatCompactCount,
  formatLocalPrice,
  formatShortDate,
  isVerifiedStatus,
  resolveBannerVerificationStatus,
  resolveSmartAmazonUrl,
  validateCommentText,
} from '../types/models';
import { AppStrings, badgeForStatus, ctaForAction } from '../i18n/strings';
import {
  addReelComment,
  submitVideoReport,
  subscribeComments,
  toggleCommentLike,
} from '../services/firestoreService';
import { PromoCodeBox } from './PromoCodeBox';

interface CommentsModalProps {
  reelId: string | null;
  language: AppLanguage;
  strings: AppStrings;
  user: UserPrivateProfile | null;
  onRequireSignIn: () => void;
  onClose: () => void;
}

export const CommentsModal: React.FC<CommentsModalProps> = ({
  reelId,
  language,
  strings,
  user,
  onRequireSignIn,
  onClose,
}) => {
  const [comments, setComments] = useState<ReelComment[]>([]);
  const [sort, setSort] = useState<CommentSort>('NEWEST');
  const [text, setText] = useState('');
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  useEffect(() => {
    if (!reelId) return;
    return subscribeComments(reelId, setComments);
  }, [reelId]);

  const sorted = useMemo(() => {
    const copy = [...comments];
    if (sort === 'TOP') {
      copy.sort((a, b) => b.likesCount - a.likesCount || b.createdAtMillis - a.createdAtMillis);
    } else {
      copy.sort((a, b) => b.createdAtMillis - a.createdAtMillis);
    }
    return copy;
  }, [comments, sort]);

  if (!reelId) return null;

  const handleSend = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) {
      onRequireSignIn();
      return;
    }
    const validation = validateCommentText(text);
    if (validation === 'EMPTY') return;
    if (validation === 'BLOCKED_LINK') {
      setError(strings.commentLinkBlocked);
      return;
    }
    if (validation === 'BLOCKED_PROFANITY') {
      setError(strings.commentProfanityBlocked);
      return;
    }
    setSending(true);
    setError('');
    try {
      await addReelComment(reelId, user, text.trim());
      setText('');
    } finally {
      setSending(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center bg-black/70 backdrop-blur-sm sm:items-center sm:p-4"
      onClick={onClose}
    >
      <div
        className="flex h-[75vh] w-full max-w-md flex-col overflow-hidden rounded-t-3xl border border-white/10 bg-[#131722] shadow-2xl sm:rounded-3xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-white/10 px-5 py-3.5">
          <div className="flex items-center gap-3">
            <h2 className="text-base font-extrabold text-[#F8FAFC]">
              {strings.commentsTitle} ({comments.length})
            </h2>
            <div className="flex rounded-full bg-[#1B2030] p-0.5 text-[11px] font-bold">
              <button
                type="button"
                onClick={() => setSort('NEWEST')}
                className={`rounded-full px-2 py-0.5 ${
                  sort === 'NEWEST' ? 'bg-white/15 text-white' : 'text-[#94A3B8]'
                }`}
              >
                {strings.sortNewest}
              </button>
              <button
                type="button"
                onClick={() => setSort('TOP')}
                className={`rounded-full px-2 py-0.5 ${
                  sort === 'TOP' ? 'bg-white/15 text-white' : 'text-[#94A3B8]'
                }`}
              >
                {strings.sortTop}
              </button>
            </div>
          </div>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="flex-1 space-y-3 overflow-y-auto p-4">
          {sorted.length === 0 ? (
            <div className="py-12 text-center text-sm text-[#94A3B8]">{strings.noCommentsYet}</div>
          ) : (
            sorted.map((c) => {
              const liked = Boolean(user && c.likedByUids.includes(user.uid));
              return (
                <div key={c.id} className="flex items-start gap-2.5 rounded-2xl bg-[#1B2030] p-3">
                  <div className="flex h-8 w-8 shrink-0 items-center justify-center overflow-hidden rounded-full bg-[#090B10] text-xs font-bold text-[#00E5C3]">
                    {c.authorAvatarUrl ? (
                      <img src={c.authorAvatarUrl} alt="" className="h-full w-full object-cover" />
                    ) : (
                      c.authorInitials
                    )}
                  </div>
                  <div className="min-w-0 flex-1">
                    <div className="flex items-center gap-2 text-[11px]">
                      <span className="font-bold text-[#F8FAFC]" dir="ltr">
                        {c.authorHandle}
                      </span>
                      <span className="text-[#94A3B8]">
                        {formatShortDate(c.createdAtMillis, language)}
                      </span>
                    </div>
                    <p className="mt-1 text-xs leading-relaxed text-[#E2E8F0]">
                      {language === 'AR' ? c.textAr : c.textEn}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      if (!user) return onRequireSignIn();
                      toggleCommentLike(reelId, c.id, user.uid);
                    }}
                    className={`flex flex-col items-center text-[10px] font-bold ${
                      liked ? 'text-[#FF4D67]' : 'text-[#94A3B8]'
                    }`}
                  >
                    <Heart className={`h-4 w-4 ${liked ? 'fill-[#FF4D67]' : ''}`} />
                    <span>{c.likesCount}</span>
                  </button>
                </div>
              );
            })
          )}
        </div>

        <form onSubmit={handleSend} className="border-t border-white/10 p-3 space-y-2">
          {error && <p className="text-xs font-semibold text-[#FF4D67]">{error}</p>}
          <div className="flex items-center gap-2">
            <input
              type="text"
              value={text}
              onChange={(e) => setText(e.target.value)}
              placeholder={strings.writeCommentPlaceholder}
              className="flex-1 rounded-full border border-white/10 bg-[#1B2030] px-4 py-2.5 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none focus:border-[#00E5C3]"
            />
            <button
              type="submit"
              disabled={sending}
              className="flex h-10 w-10 items-center justify-center rounded-full bg-[#00E5C3] text-[#090B10] disabled:opacity-50"
            >
              <Send className="h-4 w-4" />
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

interface ReportModalProps {
  reelId: string | null;
  language: AppLanguage;
  strings: AppStrings;
  user: UserPrivateProfile | null;
  onRequireSignIn: () => void;
  onClose: () => void;
  onToast: (msg: string) => void;
}

export const ReportModal: React.FC<ReportModalProps> = ({
  reelId,
  language,
  strings,
  user,
  onRequireSignIn,
  onClose,
  onToast,
}) => {
  const [reason, setReason] = useState<ReportReason>('INAPPROPRIATE_CONTENT');
  const [submitting, setSubmitting] = useState(false);

  if (!reelId) return null;

  const handleSubmit = async () => {
    if (!user) return onRequireSignIn();
    setSubmitting(true);
    try {
      const res = await submitVideoReport(user.uid, reelId, reason);
      onToast(res === 'ALREADY' ? strings.alreadyReportedToast : strings.reportSuccessToast);
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="w-full max-w-sm rounded-3xl border border-white/10 bg-[#131722] p-5 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mb-3 flex items-center justify-between">
          <div className="flex items-center gap-2 text-[#FF4D67]">
            <Flag className="h-5 w-5" />
            <h3 className="text-base font-extrabold text-[#F8FAFC]">{strings.reportTitle}</h3>
          </div>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="space-y-2">
          {REPORT_REASONS.map((r) => (
            <button
              key={r.id}
              type="button"
              onClick={() => setReason(r.id)}
              className={`w-full rounded-xl border px-3.5 py-2.5 text-start text-xs font-semibold transition ${
                reason === r.id
                  ? 'border-[#FF4D67] bg-[#FF4D67]/15 text-[#F8FAFC]'
                  : 'border-white/10 bg-[#1B2030] text-[#94A3B8]'
              }`}
            >
              {language === 'AR' ? r.labelAr : r.labelEn}
            </button>
          ))}
        </div>

        <div className="mt-4 flex justify-end gap-2">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl bg-white/5 px-4 py-2 text-xs font-bold text-[#94A3B8]"
          >
            {strings.cancelButton}
          </button>
          <button
            type="button"
            disabled={submitting}
            onClick={handleSubmit}
            className="rounded-xl bg-[#FF4D67] px-4 py-2 text-xs font-extrabold text-white disabled:opacity-50"
          >
            {strings.submitReportButton}
          </button>
        </div>
      </div>
    </div>
  );
};

interface OfferSheetProps {
  banner: AffiliateBanner | null;
  targetCountry: string;
  selectedCountry: string;
  language: AppLanguage;
  strings: AppStrings;
  trustedDomains: TrustedDomainsConfig;
  onClose: () => void;
  onProceed: (finalUrl: string) => void;
  onCopied: (msg: string) => void;
}

export const OfferSheet: React.FC<OfferSheetProps> = ({
  banner,
  targetCountry,
  selectedCountry,
  language,
  strings,
  trustedDomains,
  onClose,
  onProceed,
  onCopied,
}) => {
  if (!banner) return null;
  const status = resolveBannerVerificationStatus(banner, trustedDomains);
  const finalUrl = resolveSmartAmazonUrl(banner.url, selectedCountry);
  const title =
    language === 'AR'
      ? banner.productNameAr || banner.productNameEn
      : banner.productNameEn || banner.productNameAr;

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center bg-black/75 backdrop-blur-sm sm:items-center sm:p-4"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded-t-3xl border border-white/10 bg-[#131722] p-5 shadow-2xl sm:rounded-3xl space-y-4"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-center gap-3">
            {banner.productImageUrl ? (
              <img
                src={banner.productImageUrl}
                alt={title}
                className="h-14 w-14 rounded-2xl object-cover border border-white/10"
              />
            ) : (
              <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-[#00E5C3]/15 text-2xl">
                {ACTION_EMOJI[banner.actionType]}
              </div>
            )}
            <div>
              <span
                className={`inline-block rounded-md px-2 py-0.5 text-[10px] font-bold ${
                  isVerifiedStatus(status)
                    ? 'bg-[#0D3327] text-[#10B981]'
                    : 'bg-white/10 text-[#94A3B8]'
                }`}
              >
                {badgeForStatus(strings, status)}
              </span>
              <h3 className="mt-1 text-base font-extrabold text-[#F8FAFC]">{title}</h3>
            </div>
          </div>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="flex items-center gap-3 text-sm">
          {banner.priceUsd > 0 && (
            <span className="font-black text-[#00E5C3]">
              {formatLocalPrice(banner.priceUsd, selectedCountry, targetCountry)}
            </span>
          )}
          {banner.rewardText && (
            <span className="rounded-lg bg-[#FFB020]/15 px-2 py-0.5 text-xs font-bold text-[#FFB020]">
              {banner.rewardText}
            </span>
          )}
          <span className="text-xs text-[#94A3B8]">
            {strings.bannerClicksFormat.replace('%s', formatCompactCount(banner.realClicks))}
          </span>
        </div>

        {banner.promoCode?.trim() && (
          <PromoCodeBox code={banner.promoCode} strings={strings} onCopied={onCopied} />
        )}

        <p className="rounded-xl bg-[#1B2030] p-3 text-[11px] leading-relaxed text-[#94A3B8]">
          {strings.affiliateDisclaimer}
        </p>

        <button
          type="button"
          onClick={() => onProceed(finalUrl)}
          className="flex w-full items-center justify-center gap-2 rounded-2xl bg-[#00E5C3] py-3 text-sm font-extrabold text-[#090B10] hover:bg-[#00caa9]"
        >
          <span>{ctaForAction(strings, banner.actionType)}</span>
          <ExternalLink className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
};
