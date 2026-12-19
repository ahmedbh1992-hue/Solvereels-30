import React, { useEffect, useRef, useState } from 'react';
import {
  BadgeCheck,
  Bookmark,
  ExternalLink,
  Eye,
  Flag,
  Heart,
  MessageCircle,
  MoreVertical,
  Pin,
  Play,
  Share2,
  Volume2,
  VolumeX,
} from 'lucide-react';
import {
  ACTION_EMOJI,
  AppLanguage,
  CreatorAccount,
  ReelVideo,
  TrustedDomainsConfig,
  VIEW_QUALIFYING_MILLIS,
  formatCompactCount,
  formatLocalPrice,
  isBannerAvailableToViewers,
  isVerifiedStatus,
  resolveBannerVerificationStatus,
} from '../types/models';
import { AppStrings, badgeForStatus, ctaForAction } from '../i18n/strings';
import { PromoCodeBox } from './PromoCodeBox';

interface ReelCardProps {
  reel: ReelVideo;
  creator?: CreatorAccount;
  language: AppLanguage;
  strings: AppStrings;
  selectedCountry: string;
  trustedDomains: TrustedDomainsConfig;
  isLiked: boolean;
  isSaved: boolean;
  isFollowing: boolean;
  isOwner: boolean;
  isAdmin: boolean;
  isMuted: boolean;
  isActive: boolean;
  onToggleMute: () => void;
  onToggleLike: () => void;
  onToggleSave: () => void;
  onToggleFollow: () => void;
  onOpenComments: () => void;
  onShare: () => void;
  onOpenReport: () => void;
  onOpenCreator: () => void;
  onOpenOffer: () => void;
  onQualifiedView: () => void;
  onEdit?: () => void;
  onDelete?: () => void;
  onAdminPin?: () => void;
  onCopied?: (msg: string) => void;
}

export const ReelCard: React.FC<ReelCardProps> = ({
  reel,
  creator,
  language,
  strings,
  selectedCountry,
  trustedDomains,
  isLiked,
  isSaved,
  isFollowing,
  isOwner,
  isAdmin,
  isMuted,
  isActive,
  onToggleMute,
  onToggleLike,
  onToggleSave,
  onToggleFollow,
  onOpenComments,
  onShare,
  onOpenReport,
  onOpenCreator,
  onOpenOffer,
  onQualifiedView,
  onEdit,
  onDelete,
  onAdminPin,
  onCopied,
}) => {
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const [paused, setPaused] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const viewReportedRef = useRef(false);

  useEffect(() => {
    const vid = videoRef.current;
    if (!vid) return;
    if (isActive && !paused) {
      vid.play().catch(() => {
        // Autoplay might be blocked until user interaction
      });
    } else {
      vid.pause();
    }
  }, [isActive, paused]);

  useEffect(() => {
    if (!isActive || paused || viewReportedRef.current) return;
    const timer = window.setTimeout(() => {
      if (!viewReportedRef.current) {
        viewReportedRef.current = true;
        onQualifiedView();
      }
    }, VIEW_QUALIFYING_MILLIS);
    return () => window.clearTimeout(timer);
  }, [isActive, paused, onQualifiedView]);

  const title = language === 'AR' ? reel.titleAr || reel.titleEn : reel.titleEn || reel.titleAr;
  const tagText = language === 'AR' ? reel.problemTagAr : reel.problemTagEn;
  const showBanner = reel.banner && isBannerAvailableToViewers(reel.banner, creator);
  const bannerStatus = reel.banner
    ? resolveBannerVerificationStatus(reel.banner, trustedDomains, tagText)
    : 'EXTERNAL_LINK';
  const isCpa = bannerStatus === 'VERIFIED_CPA_OFFER';
  const bannerTitle = reel.banner
    ? language === 'AR'
      ? reel.banner.productNameAr || reel.banner.productNameEn
      : reel.banner.productNameEn || reel.banner.productNameAr
    : '';
  const verified = creator?.isVerified || reel.isCreatorVerified;

  return (
    <div className="relative mx-auto flex h-full w-full max-w-[440px] snap-start snap-always flex-col overflow-hidden rounded-none border-0 bg-[#090B10] shadow-2xl sm:my-2 sm:h-[calc(100%-16px)] sm:rounded-3xl sm:border sm:border-white/10">
      {/* Video Surface */}
      <div
        className="relative flex-1 min-h-0 cursor-pointer overflow-hidden bg-[#131722]"
        onClick={() => setPaused((p) => !p)}
      >
        {reel.videoUrl ? (
          <video
            ref={videoRef}
            src={reel.videoUrl}
            className="h-full w-full object-cover"
            loop
            playsInline
            muted={isMuted}
            preload="metadata"
          />
        ) : (
          <div
            className="flex h-full w-full items-center justify-center p-6 text-center"
            style={{
              background: `radial-gradient(circle at 30% 25%, ${reel.accentHex}33, #090B10 70%)`,
            }}
          >
            <div className="space-y-2">
              <div className="text-4xl">🎬</div>
              <p className="text-lg font-extrabold text-[#F8FAFC]">{title}</p>
            </div>
          </div>
        )}

        {/* Top gradient & status pills */}
        <div className="pointer-events-none absolute inset-x-0 top-0 h-28 bg-gradient-to-b from-black/70 to-transparent" />
        <div className="absolute inset-x-3 top-3 flex items-center justify-between gap-2">
          <div className="flex flex-wrap items-center gap-1.5">
            {reel.isPinned && (
              <span className="inline-flex items-center gap-1 rounded-full bg-[#FFB020] px-2.5 py-0.5 text-[11px] font-bold text-[#090B10]">
                <Pin className="h-3 w-3" />
                {strings.pinnedBadge}
              </span>
            )}
            <span className="inline-flex items-center gap-1 rounded-full border border-white/15 bg-black/55 px-2.5 py-0.5 text-[11px] font-semibold text-white backdrop-blur">
              <Eye className="h-3 w-3 text-[#00E5C3]" />
              {formatCompactCount(reel.viewsCount)}
            </span>
            {reel.isUnderReview && (
              <span className="rounded-full bg-[#FF4D67] px-2 py-0.5 text-[10px] font-bold text-white">
                Under Review
              </span>
            )}
          </div>

          <div className="flex items-center gap-1.5" onClick={(e) => e.stopPropagation()}>
            <button
              type="button"
              onClick={onToggleMute}
              className="flex h-8 w-8 items-center justify-center rounded-full bg-black/55 text-white backdrop-blur hover:bg-black/75"
              aria-label="Toggle Mute"
            >
              {isMuted ? <VolumeX className="h-4 w-4" /> : <Volume2 className="h-4 w-4" />}
            </button>
            {(isOwner || isAdmin) && (
              <div className="relative">
                <button
                  type="button"
                  onClick={() => setMenuOpen((v) => !v)}
                  className="flex h-8 w-8 items-center justify-center rounded-full bg-black/55 text-white backdrop-blur hover:bg-black/75"
                  aria-label="More options"
                >
                  <MoreVertical className="h-4 w-4" />
                </button>
                {menuOpen && (
                  <div className="absolute end-0 top-9 z-20 min-w-[150px] overflow-hidden rounded-2xl border border-white/10 bg-[#1B2030] shadow-xl">
                    {isAdmin && onAdminPin && (
                      <button
                        type="button"
                        onClick={() => {
                          setMenuOpen(false);
                          onAdminPin();
                        }}
                        className="flex w-full items-center gap-2 px-3.5 py-2.5 text-start text-xs font-semibold text-[#FFB020] hover:bg-white/5"
                      >
                        <Pin className="h-3.5 w-3.5" />
                        <span>{reel.isPinned ? (language === 'AR' ? 'إلغاء التثبيت' : 'Unpin') : (language === 'AR' ? 'تثبيت الفيديو' : 'Pin Reel')}</span>
                      </button>
                    )}
                    {isOwner && onEdit && (
                      <button
                        type="button"
                        onClick={() => {
                          setMenuOpen(false);
                          onEdit();
                        }}
                        className="flex w-full items-center gap-2 px-3.5 py-2.5 text-start text-xs font-semibold text-[#F8FAFC] hover:bg-white/5"
                      >
                        {strings.editPostLabel}
                      </button>
                    )}
                    {(isOwner || isAdmin) && onDelete && (
                      <button
                        type="button"
                        onClick={() => {
                          setMenuOpen(false);
                          onDelete();
                        }}
                        className="flex w-full items-center gap-2 px-3.5 py-2.5 text-start text-xs font-semibold text-[#FF4D67] hover:bg-white/5"
                      >
                        {strings.deletePostLabel}
                      </button>
                    )}
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Highlight on-video text */}
        {reel.onVideoText.trim() && (
          <div className="pointer-events-none absolute inset-x-6 top-16 flex justify-center">
            <div className="rounded-xl bg-black/55 px-4 py-1.5 text-center text-sm font-extrabold text-[#FFB020] shadow-lg backdrop-blur-sm border border-[#FFB020]/30">
              {reel.onVideoText}
            </div>
          </div>
        )}

        {/* Pause indicator */}
        {paused && (
          <div className="pointer-events-none absolute inset-0 flex items-center justify-center bg-black/25">
            <div className="flex h-16 w-16 items-center justify-center rounded-full bg-black/60 text-white backdrop-blur">
              <Play className="h-8 w-8 fill-white" />
            </div>
          </div>
        )}

        {/* Bottom gradient */}
        <div className="pointer-events-none absolute inset-x-0 bottom-0 h-56 bg-gradient-to-t from-[#090B10] via-[#090B10]/70 to-transparent" />

        {/* Right Action Rail */}
        <div
          className="absolute bottom-4 end-3 flex flex-col items-center gap-3.5"
          onClick={(e) => e.stopPropagation()}
        >
          <button type="button" onClick={onToggleLike} className="flex flex-col items-center gap-0.5">
            <span
              className={`flex h-10 w-10 items-center justify-center rounded-full backdrop-blur transition ${
                isLiked ? 'bg-[#FF4D67]/25 text-[#FF4D67]' : 'bg-black/45 text-white hover:bg-black/70'
              }`}
            >
              <Heart className={`h-5 w-5 ${isLiked ? 'fill-[#FF4D67]' : ''}`} />
            </span>
            <span className="text-[11px] font-bold text-white drop-shadow">
              {formatCompactCount(reel.likesCount)}
            </span>
          </button>

          <button type="button" onClick={onOpenComments} className="flex flex-col items-center gap-0.5">
            <span className="flex h-10 w-10 items-center justify-center rounded-full bg-black/45 text-white backdrop-blur hover:bg-black/70">
              <MessageCircle className="h-5 w-5" />
            </span>
            <span className="text-[11px] font-bold text-white drop-shadow">
              {formatCompactCount(reel.commentsCount)}
            </span>
          </button>

          <button type="button" onClick={onShare} className="flex flex-col items-center gap-0.5">
            <span className="flex h-10 w-10 items-center justify-center rounded-full bg-black/45 text-white backdrop-blur hover:bg-black/70">
              <Share2 className="h-5 w-5" />
            </span>
            <span className="text-[11px] font-bold text-white drop-shadow">
              {formatCompactCount(reel.sharesCount)}
            </span>
          </button>

          <button type="button" onClick={onToggleSave} className="flex flex-col items-center gap-0.5">
            <span
              className={`flex h-10 w-10 items-center justify-center rounded-full backdrop-blur transition ${
                isSaved ? 'bg-[#00E5C3]/25 text-[#00E5C3]' : 'bg-black/45 text-white hover:bg-black/70'
              }`}
            >
              <Bookmark className={`h-5 w-5 ${isSaved ? 'fill-[#00E5C3]' : ''}`} />
            </span>
            <span className="text-[10px] font-semibold text-white drop-shadow">
              {isSaved ? strings.savedLabel : strings.saveLabel}
            </span>
          </button>

          <button
            type="button"
            onClick={onOpenReport}
            className="flex h-9 w-9 items-center justify-center rounded-full bg-black/45 text-[#94A3B8] backdrop-blur hover:text-[#FF4D67]"
            aria-label={strings.reportTitle}
          >
            <Flag className="h-4 w-4" />
          </button>
        </div>

        {/* Bottom-left Creator Info + Title */}
        <div
          className="absolute bottom-3 end-16 start-3 space-y-2"
          onClick={(e) => e.stopPropagation()}
        >
          <div className="flex items-center gap-2">
            <button type="button" onClick={onOpenCreator} className="flex min-w-0 items-center gap-2">
              <div className="flex h-9 w-9 shrink-0 items-center justify-center overflow-hidden rounded-full border border-[#00E5C3]/60 bg-[#1B2030] text-xs font-bold text-[#00E5C3]">
                {creator?.avatarUrl || reel.creatorAvatarUrl ? (
                  <img
                    src={creator?.avatarUrl || reel.creatorAvatarUrl}
                    alt={reel.creatorHandle}
                    className="h-full w-full object-cover"
                  />
                ) : (
                  reel.creatorAvatarInitials
                )}
              </div>
              <div className="min-w-0 text-start">
                <div className="flex items-center gap-1">
                  <span className="truncate text-xs font-extrabold text-white" dir="ltr">
                    {creator?.handle || reel.creatorHandle}
                  </span>
                  {verified && <BadgeCheck className="h-3.5 w-3.5 shrink-0 text-[#00E5C3]" />}
                </div>
                {creator?.isVip && (
                  <span className="text-[10px] font-bold text-[#FFB020]">VIP</span>
                )}
              </div>
            </button>

            {!isOwner && reel.creatorUid && (
              <button
                type="button"
                onClick={onToggleFollow}
                className={`shrink-0 rounded-full px-2.5 py-1 text-[11px] font-bold transition ${
                  isFollowing
                    ? 'border border-[#00E5C3]/50 bg-[#00E5C3]/15 text-[#00E5C3]'
                    : 'bg-[#FF4D67] text-white hover:bg-[#ff3654]'
                }`}
              >
                {isFollowing ? strings.followingButton : strings.followButton}
              </button>
            )}
          </div>

          <p className="line-clamp-2 text-sm font-bold leading-snug text-white drop-shadow">
            {title}
          </p>
        </div>
      </div>

      {/* Smart Affiliate / CPA Banner */}
      {showBanner && reel.banner && (
        <div className="shrink-0 border-t border-white/10 bg-[#131722] px-2.5 py-2 space-y-1.5 sm:p-3 sm:space-y-2">
          {isCpa && (
            <div className="rounded-lg bg-[#0D3327] px-2.5 py-1 text-[10px] font-bold text-[#10B981] sm:text-[11px]">
              {strings.verifiedCpaBannerPill}
            </div>
          )}

          <div
            className="flex cursor-pointer items-center justify-between gap-2 rounded-2xl border border-white/10 bg-[#1B2030] p-2 transition hover:border-[#00E5C3]/50 sm:gap-2.5 sm:p-2.5"
            onClick={onOpenOffer}
          >
            <div className="flex min-w-0 items-center gap-2.5">
              {reel.banner.productImageUrl ? (
                <img
                  src={reel.banner.productImageUrl}
                  alt={bannerTitle}
                  className="h-12 w-12 shrink-0 rounded-xl object-cover border border-white/10"
                />
              ) : (
                <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-[#00E5C3]/15 text-xl">
                  {ACTION_EMOJI[reel.banner.actionType]}
                </div>
              )}

              <div className="min-w-0">
                <div className="flex items-center gap-1.5">
                  <span
                    className={`rounded-md px-1.5 py-0.5 text-[10px] font-bold ${
                      isVerifiedStatus(bannerStatus)
                        ? 'bg-[#0D3327] text-[#10B981]'
                        : 'bg-white/10 text-[#94A3B8]'
                    }`}
                  >
                    {badgeForStatus(strings, bannerStatus)}
                  </span>
                </div>
                <div className="mt-0.5 truncate text-xs font-bold text-[#F8FAFC]">
                  {bannerTitle}
                </div>
                <div className="flex items-center gap-2 text-[11px] text-[#94A3B8]">
                  {reel.banner.priceUsd > 0 && (
                    <span className="font-bold text-[#00E5C3]">
                      {formatLocalPrice(reel.banner.priceUsd, selectedCountry, reel.targetCountry)}
                    </span>
                  )}
                  {reel.banner.rewardText && (
                    <span className="truncate text-[#FFB020]">{reel.banner.rewardText}</span>
                  )}
                  <span>
                    {strings.bannerClicksFormat.replace('%s', formatCompactCount(reel.banner.realClicks))}
                  </span>
                </div>
              </div>
            </div>

            <button
              type="button"
              className="flex shrink-0 items-center gap-1 rounded-xl bg-[#00E5C3] px-3 py-2 text-xs font-extrabold text-[#090B10] shadow hover:bg-[#00caa9]"
            >
              <span>{ctaForAction(strings, reel.banner.actionType)}</span>
              <ExternalLink className="h-3.5 w-3.5" />
            </button>
          </div>

          {reel.banner.promoCode?.trim() && (
            <PromoCodeBox
              code={reel.banner.promoCode}
              strings={strings}
              onCopied={onCopied}
              compact
            />
          )}
        </div>
      )}
    </div>
  );
};
