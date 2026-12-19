import React, { useEffect } from 'react';
import {
  BadgeCheck,
  ExternalLink,
  Eye,
  MoreVertical,
  Share2,
  X,
} from 'lucide-react';
import {
  ACTION_EMOJI,
  AppLanguage,
  CreatorAccount,
  GuideArticle,
  SOLVEREELS_GUIDES_BASE_URL,
  TrustedDomainsConfig,
  buildGuideShareUrl,
  formatCompactCount,
  formatLocalPrice,
  formatShortDate,
  isBannerAvailableToViewers,
  isVerifiedStatus,
  resolveBannerVerificationStatus,
  splitGuideParagraphs,
} from '../types/models';
import { AppStrings, badgeForStatus, ctaForAction } from '../i18n/strings';
import { PromoCodeBox } from './PromoCodeBox';

interface GuidesFeedProps {
  guides: GuideArticle[];
  creatorsById: Map<string, CreatorAccount>;
  language: AppLanguage;
  strings: AppStrings;
  currentUserId?: string;
  isAdmin: boolean;
  onOpenGuide: (guide: GuideArticle) => void;
  onOpenCreator: (uid: string) => void;
  onEditGuide: (guide: GuideArticle) => void;
  onDeleteGuide: (guide: GuideArticle) => void;
}

export const GuidesFeed: React.FC<GuidesFeedProps> = ({
  guides,
  creatorsById,
  language,
  strings,
  currentUserId,
  isAdmin,
  onOpenGuide,
  onOpenCreator,
  onEditGuide,
  onDeleteGuide,
}) => {
  const [openMenuId, setOpenMenuId] = React.useState<string | null>(null);

  if (guides.length === 0) {
    return (
      <div className="mx-auto max-w-md px-6 py-20 text-center">
        <div className="mb-3 text-5xl">📰</div>
        <h3 className="text-lg font-extrabold text-[#F8FAFC]">{strings.guidesEmptyTitle}</h3>
        <p className="mt-1 text-sm text-[#94A3B8]">{strings.guidesEmptyBody}</p>
      </div>
    );
  }

  return (
    <div className="mx-auto grid max-w-5xl grid-cols-1 gap-4 px-3 py-4 sm:grid-cols-2 lg:grid-cols-3 sm:px-4">
      {guides.map((guide) => {
        const creator = creatorsById.get(guide.creatorUid);
        const isOwner = Boolean(currentUserId && guide.creatorUid === currentUserId);
        const verified = creator?.isVerified || guide.isCreatorVerified;
        return (
          <article
            key={guide.id}
            onClick={() => onOpenGuide(guide)}
            className="group relative flex cursor-pointer flex-col overflow-hidden rounded-3xl border border-white/10 bg-[#131722] transition hover:border-[#00E5C3]/50"
          >
            <div className="relative aspect-[16/10] w-full overflow-hidden bg-[#1B2030]">
              {guide.coverImageUrl ? (
                <img
                  src={guide.coverImageUrl}
                  alt={guide.title}
                  className="h-full w-full object-cover transition duration-300 group-hover:scale-105"
                />
              ) : (
                <div className="flex h-full w-full items-center justify-center text-4xl">📰</div>
              )}

              {(isOwner || isAdmin) && (
                <div
                  className="absolute end-2 top-2"
                  onClick={(e) => e.stopPropagation()}
                >
                  <button
                    type="button"
                    onClick={() => setOpenMenuId(openMenuId === guide.id ? null : guide.id)}
                    className="flex h-8 w-8 items-center justify-center rounded-full bg-black/60 text-white backdrop-blur hover:bg-black/80"
                    aria-label="Options"
                  >
                    <MoreVertical className="h-4 w-4" />
                  </button>
                  {openMenuId === guide.id && (
                    <div className="absolute end-0 top-9 z-20 min-w-[130px] overflow-hidden rounded-2xl border border-white/10 bg-[#1B2030] shadow-xl">
                      {isOwner && (
                        <button
                          type="button"
                          onClick={() => {
                            setOpenMenuId(null);
                            onEditGuide(guide);
                          }}
                          className="block w-full px-3.5 py-2.5 text-start text-xs font-semibold text-[#F8FAFC] hover:bg-white/5"
                        >
                          {strings.editPostLabel}
                        </button>
                      )}
                      <button
                        type="button"
                        onClick={() => {
                          setOpenMenuId(null);
                          onDeleteGuide(guide);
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

            <div className="flex flex-1 flex-col p-4">
              <h3 className="line-clamp-2 text-base font-extrabold leading-snug text-[#F8FAFC]">
                {guide.title}
              </h3>
              <p className="mt-1.5 line-clamp-2 text-xs text-[#94A3B8]">
                {guide.seoMetaDescription}
              </p>

              <div className="mt-auto pt-3 flex items-center justify-between gap-2 border-t border-white/5">
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    onOpenCreator(guide.creatorUid);
                  }}
                  className="flex min-w-0 items-center gap-2"
                >
                  <div className="flex h-6 w-6 shrink-0 items-center justify-center overflow-hidden rounded-full bg-[#1B2030] text-[10px] font-bold text-[#00E5C3]">
                    {creator?.avatarUrl || guide.creatorAvatarUrl ? (
                      <img
                        src={creator?.avatarUrl || guide.creatorAvatarUrl}
                        alt=""
                        className="h-full w-full object-cover"
                      />
                    ) : (
                      guide.creatorAvatarInitials
                    )}
                  </div>
                  <div className="min-w-0 text-start">
                    <div className="flex items-center gap-1">
                      <span className="truncate text-[11px] font-bold text-[#F8FAFC]" dir="ltr">
                        {creator?.handle || guide.creatorHandle}
                      </span>
                      {verified && <BadgeCheck className="h-3 w-3 shrink-0 text-[#00E5C3]" />}
                    </div>
                    <div className="text-[10px] text-[#94A3B8]">
                      {formatShortDate(guide.createdAtMillis, language)}
                    </div>
                  </div>
                </button>

                <div className="flex shrink-0 items-center gap-1 rounded-full bg-white/5 px-2.5 py-1 text-[11px] font-semibold text-[#00E5C3]">
                  <Eye className="h-3.5 w-3.5" />
                  <span>{formatCompactCount(guide.views)}</span>
                </div>
              </div>
            </div>
          </article>
        );
      })}
    </div>
  );
};

interface GuideReaderModalProps {
  guide: GuideArticle | null;
  creator?: CreatorAccount;
  language: AppLanguage;
  strings: AppStrings;
  selectedCountry: string;
  trustedDomains: TrustedDomainsConfig;
  isAdmin: boolean;
  onClose: () => void;
  onOpenCreator: () => void;
  onOpenOffer: () => void;
  onShare: () => void;
  onDelete?: () => void;
  onCopied?: (msg: string) => void;
}

export const GuideReaderModal: React.FC<GuideReaderModalProps> = ({
  guide,
  creator,
  language,
  strings,
  selectedCountry,
  trustedDomains,
  isAdmin,
  onClose,
  onOpenCreator,
  onOpenOffer,
  onShare,
  onDelete,
  onCopied,
}) => {
  useEffect(() => {
    if (!guide) return;
    const prevTitle = document.title;
    document.title = `${guide.title} | SolveReels`;
    let meta = document.querySelector('meta[name="description"]') as HTMLMetaElement | null;
    if (!meta) {
      meta = document.createElement('meta');
      meta.name = 'description';
      document.head.appendChild(meta);
    }
    const prevDesc = meta.content;
    meta.content = guide.seoMetaDescription;
    return () => {
      document.title = prevTitle;
      if (meta) meta.content = prevDesc;
    };
  }, [guide]);

  if (!guide) return null;

  const paragraphs = splitGuideParagraphs(guide.content);
  const midIdx = Math.max(1, Math.floor(paragraphs.length / 2));
  const showBanner = guide.banner && isBannerAvailableToViewers(guide.banner, creator);
  const bannerStatus = guide.banner
    ? resolveBannerVerificationStatus(guide.banner, trustedDomains)
    : 'EXTERNAL_LINK';
  const bannerTitle = guide.banner
    ? language === 'AR'
      ? guide.banner.productNameAr || guide.banner.productNameEn
      : guide.banner.productNameEn || guide.banner.productNameAr
    : '';
  const canonicalPreview = `${SOLVEREELS_GUIDES_BASE_URL}${guide.seoSlug}`;

  const renderBanner = () =>
    showBanner &&
    guide.banner && (
      <div className="my-5 rounded-2xl border border-[#00E5C3]/35 bg-[#1B2030] p-3.5 space-y-2.5">
        <div className="flex items-center justify-between gap-3">
          <div className="flex min-w-0 items-center gap-3">
            <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-[#00E5C3]/15 text-xl">
              {ACTION_EMOJI[guide.banner.actionType]}
            </div>
            <div className="min-w-0">
              <span
                className={`inline-block rounded-md px-2 py-0.5 text-[10px] font-bold ${
                  isVerifiedStatus(bannerStatus)
                    ? 'bg-[#0D3327] text-[#10B981]'
                    : 'bg-white/10 text-[#94A3B8]'
                }`}
              >
                {badgeForStatus(strings, bannerStatus)}
              </span>
              <h4 className="mt-0.5 truncate text-sm font-extrabold text-[#F8FAFC]">
                {bannerTitle}
              </h4>
              <div className="flex items-center gap-2 text-xs text-[#94A3B8]">
                {guide.banner.priceUsd > 0 && (
                  <span className="font-bold text-[#00E5C3]">
                    {formatLocalPrice(guide.banner.priceUsd, selectedCountry, guide.targetCountry)}
                  </span>
                )}
                {guide.banner.rewardText && (
                  <span className="text-[#FFB020]">{guide.banner.rewardText}</span>
                )}
              </div>
            </div>
          </div>
          <button
            type="button"
            onClick={onOpenOffer}
            className="flex shrink-0 items-center gap-1.5 rounded-xl bg-[#00E5C3] px-3.5 py-2 text-xs font-extrabold text-[#090B10] hover:bg-[#00caa9]"
          >
            <span>{ctaForAction(strings, guide.banner.actionType)}</span>
            <ExternalLink className="h-3.5 w-3.5" />
          </button>
        </div>

        {guide.banner.promoCode?.trim() && (
          <PromoCodeBox
            code={guide.banner.promoCode}
            strings={strings}
            onCopied={onCopied}
          />
        )}
      </div>
    );

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-0 backdrop-blur-sm sm:p-4"
      onClick={onClose}
    >
      <div
        className="flex h-full w-full max-w-2xl flex-col overflow-hidden bg-[#090B10] sm:h-auto sm:max-h-[90vh] sm:rounded-3xl sm:border sm:border-white/10"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-white/10 bg-[#131722] px-4 py-3">
          <div className="flex min-w-0 items-center gap-2">
            <span className="rounded-lg bg-[#00E5C3]/15 px-2.5 py-1 text-xs font-bold text-[#00E5C3]">
              {strings.guidesTab}
            </span>
            <span className="inline-flex items-center gap-1 rounded-full bg-white/5 px-2.5 py-1 text-xs font-semibold text-[#F8FAFC]">
              <Eye className="h-3.5 w-3.5 text-[#00E5C3]" />
              {strings.viewsCountFormat.replace('%s', formatCompactCount(guide.views))}
            </span>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => {
                onShare();
                const url = buildGuideShareUrl(guide.seoSlug);
                if (navigator.share) {
                  navigator.share({ title: guide.title, url }).catch(() => {});
                } else {
                  navigator.clipboard.writeText(url).catch(() => {});
                  onCopied?.(strings.copiedToast);
                }
              }}
              className="flex h-9 items-center gap-1 rounded-full bg-white/10 px-3 text-xs font-bold text-white hover:bg-white/20"
            >
              <Share2 className="h-3.5 w-3.5" />
              <span>{strings.shareLabel}</span>
            </button>
            {isAdmin && onDelete && (
              <button
                type="button"
                onClick={onDelete}
                className="flex h-9 items-center rounded-full bg-[#FF4D67]/20 px-3 text-xs font-bold text-[#FF4D67] hover:bg-[#FF4D67]/30"
              >
                {strings.deletePostLabel}
              </button>
            )}
            <button
              type="button"
              onClick={onClose}
              className="flex h-9 w-9 items-center justify-center rounded-full bg-white/10 text-white hover:bg-white/20"
              aria-label={strings.closeLabel}
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        </div>

        <article className="flex-1 overflow-y-auto p-4 sm:p-6">
          {guide.coverImageUrl && (
            <img
              src={guide.coverImageUrl}
              alt={guide.title}
              className="mb-5 aspect-[16/9] w-full rounded-2xl object-cover border border-white/10"
            />
          )}

          <h1 className="text-2xl font-black leading-tight text-[#F8FAFC] sm:text-3xl">
            {guide.title}
          </h1>

          <div className="mt-3 flex flex-wrap items-center gap-3 text-xs text-[#94A3B8]">
            <button
              type="button"
              onClick={onOpenCreator}
              className="flex items-center gap-1.5 font-bold text-[#F8FAFC] hover:text-[#00E5C3]"
              dir="ltr"
            >
              <span>{creator?.handle || guide.creatorHandle}</span>
              {(creator?.isVerified || guide.isCreatorVerified) && (
                <BadgeCheck className="h-3.5 w-3.5 text-[#00E5C3]" />
              )}
            </button>
            <span>•</span>
            <span>{formatShortDate(guide.createdAtMillis, language)}</span>
            <span>•</span>
            <span className="inline-flex items-center gap-1 font-semibold text-[#00E5C3]">
              <Eye className="h-3.5 w-3.5" />
              {strings.viewsCountFormat.replace('%s', formatCompactCount(guide.views))}
            </span>
          </div>

          <div
            className="mt-2 truncate rounded-lg bg-[#131722] px-3 py-1.5 font-mono text-[11px] text-[#94A3B8]"
            dir="ltr"
          >
            {canonicalPreview}
          </div>

          <div className="mt-5 space-y-4 text-[15px] leading-relaxed text-[#E2E8F0]">
            {paragraphs.map((p, idx) => (
              <React.Fragment key={idx}>
                <p className="whitespace-pre-wrap">{p}</p>
                {idx === midIdx - 1 && paragraphs.length >= 2 && renderBanner()}
              </React.Fragment>
            ))}
          </div>

          {renderBanner()}
        </article>
      </div>
    </div>
  );
};
