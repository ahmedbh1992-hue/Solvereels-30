import React, { useMemo, useState } from 'react';
import { CheckCircle2, Trash2, X } from 'lucide-react';
import {
  ActionType,
  AffiliateBanner,
  AppLanguage,
  GuideArticle,
  REEL_CATEGORIES,
  ReelCategory,
  ReelVideo,
  TARGET_COUNTRIES,
  TrustedDomainsConfig,
  verifyAffiliateUrl,
} from '../types/models';
import { AppStrings, noticeForStatus } from '../i18n/strings';
import {
  deleteGuideDoc,
  deleteReelDoc,
  updateGuideContentAndBanner,
  updateReelContentAndBanner,
} from '../services/firestoreService';

export type EditablePost =
  | { kind: 'REEL'; data: ReelVideo }
  | { kind: 'GUIDE'; data: GuideArticle };

interface EditPostModalProps {
  target: EditablePost | null;
  language: AppLanguage;
  strings: AppStrings;
  trustedDomains: TrustedDomainsConfig;
  onClose: () => void;
  onSaved: (msg: string) => void;
}

export const EditPostModal: React.FC<EditPostModalProps> = ({
  target,
  language,
  strings,
  trustedDomains,
  onClose,
  onSaved,
}) => {
  const isReel = target?.kind === 'REEL';
  const existingBanner = target?.data.banner || null;

  const [title, setTitle] = useState(
    target ? (target.kind === 'REEL' ? target.data.titleAr || target.data.titleEn : target.data.title) : ''
  );
  const [onVideoText, setOnVideoText] = useState(target?.kind === 'REEL' ? target.data.onVideoText : '');
  const [guideBody, setGuideBody] = useState(target?.kind === 'GUIDE' ? target.data.content : '');
  const [category, setCategory] = useState<ReelCategory>(target?.kind === 'REEL' ? target.data.category : 'HACKS');
  const [targetCountry, setTargetCountry] = useState(target?.data.targetCountry || 'ALL');
  const [hasBanner, setHasBanner] = useState(Boolean(existingBanner));
  const [actionType, setActionType] = useState<ActionType>(existingBanner?.actionType || 'BUY');
  const [bannerTitle, setBannerTitle] = useState(
    existingBanner ? existingBanner.productNameAr || existingBanner.productNameEn : ''
  );
  const [priceUsd, setPriceUsd] = useState(existingBanner && existingBanner.priceUsd > 0 ? String(existingBanner.priceUsd) : '');
  const [rewardText, setRewardText] = useState(existingBanner?.rewardText || '');
  const [promoCode, setPromoCode] = useState(existingBanner?.promoCode || '');
  const [bannerUrl, setBannerUrl] = useState(existingBanner?.url || '');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  React.useEffect(() => {
    if (!target) return;
    const b = target.data.banner;
    setTitle(target.kind === 'REEL' ? target.data.titleAr || target.data.titleEn : target.data.title);
    setOnVideoText(target.kind === 'REEL' ? target.data.onVideoText : '');
    setGuideBody(target.kind === 'GUIDE' ? target.data.content : '');
    setCategory(target.kind === 'REEL' ? target.data.category : 'HACKS');
    setTargetCountry(target.data.targetCountry);
    setHasBanner(Boolean(b));
    setActionType(b?.actionType || 'BUY');
    setBannerTitle(b ? b.productNameAr || b.productNameEn : '');
    setPriceUsd(b && b.priceUsd > 0 ? String(b.priceUsd) : '');
    setRewardText(b?.rewardText || '');
    setPromoCode(b?.promoCode || '');
    setBannerUrl(b?.url || '');
    setError('');
  }, [target]);

  const verificationStatus = useMemo(
    () => verifyAffiliateUrl(bannerUrl, trustedDomains),
    [bannerUrl, trustedDomains]
  );
  const verifyNotice = noticeForStatus(strings, verificationStatus);

  if (!target) return null;

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim()) {
      setError(language === 'AR' ? 'أدخل العنوان' : 'Enter title');
      return;
    }
    if (hasBanner && !bannerUrl.trim().toLowerCase().startsWith('https://')) {
      setError(strings.invalidProtocolBadge);
      return;
    }
    setSaving(true);
    setError('');
    try {
      const banner: AffiliateBanner | null = hasBanner
        ? {
            actionType,
            productNameAr: bannerTitle.trim() || title.trim(),
            productNameEn: bannerTitle.trim() || title.trim(),
            descriptionAr: existingBanner?.descriptionAr || '',
            descriptionEn: existingBanner?.descriptionEn || '',
            priceUsd: Math.max(0, Number(priceUsd) || 0),
            url: bannerUrl.trim(),
            realClicks: existingBanner?.realClicks || 0,
            productImageUrl: existingBanner?.productImageUrl,
            freeClicksLimit: existingBanner?.freeClicksLimit || 25,
            isManuallyVerifiedStore: existingBanner?.isManuallyVerifiedStore || false,
            isEnabledByAdmin: existingBanner ? existingBanner.isEnabledByAdmin : true,
            rewardText: rewardText.trim(),
            rewardType: existingBanner?.rewardType,
            advertiserContact: existingBanner?.advertiserContact || '',
            promoCode: promoCode.trim(),
          }
        : null;

      if (target.kind === 'REEL') {
        await updateReelContentAndBanner({
          reelId: target.data.id,
          title: title.trim(),
          onVideoText: onVideoText.trim(),
          category,
          targetCountry,
          banner,
        });
      } else {
        await updateGuideContentAndBanner({
          guideId: target.data.id,
          title: title.trim(),
          content: guideBody.trim(),
          targetCountry,
          banner,
        });
      }
      onSaved(strings.postUpdatedToast);
      onClose();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Update failed');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-3 backdrop-blur-sm">
      <form
        onSubmit={handleSave}
        className="flex max-h-[90vh] w-full max-w-lg flex-col overflow-hidden rounded-3xl border border-white/10 bg-[#131722] shadow-2xl"
      >
        <div className="flex items-center justify-between border-b border-white/10 px-5 py-4">
          <h2 className="text-base font-extrabold text-[#F8FAFC]">
            {isReel ? strings.editReelTitle : strings.editGuideTitle}
          </h2>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="flex-1 space-y-3 overflow-y-auto p-5">
          {error && (
            <div className="rounded-xl border border-[#FF4D67]/40 bg-[#FF4D67]/15 px-3 py-2 text-xs font-semibold text-[#FF4D67]">
              {error}
            </div>
          )}

          {existingBanner && (
            <div className="rounded-xl bg-[#0D3327] px-3 py-2 text-xs font-bold text-[#10B981]">
              {strings.preservedClicksNotice.replace('%s', String(existingBanner.realClicks))}
            </div>
          )}

          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder={strings.titleLabel}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3.5 py-2.5 text-sm text-[#F8FAFC] outline-none focus:border-[#00E5C3]"
          />

          {isReel ? (
            <input
              type="text"
              value={onVideoText}
              onChange={(e) => setOnVideoText(e.target.value)}
              placeholder={strings.onVideoTextLabel}
              className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3.5 py-2.5 text-sm text-[#F8FAFC] outline-none focus:border-[#00E5C3]"
            />
          ) : (
            <textarea
              value={guideBody}
              onChange={(e) => setGuideBody(e.target.value)}
              placeholder={strings.guideBodyLabel}
              rows={5}
              className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3.5 py-2.5 text-sm text-[#F8FAFC] outline-none focus:border-[#00E5C3]"
            />
          )}

          <div className="grid grid-cols-2 gap-3">
            {isReel && (
              <select
                value={category}
                onChange={(e) => setCategory(e.target.value as ReelCategory)}
                className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2.5 text-xs font-semibold text-[#F8FAFC] outline-none"
              >
                {REEL_CATEGORIES.filter((c) => c.id !== 'ALL').map((c) => (
                  <option key={c.id} value={c.id}>
                    {language === 'AR' ? c.labelAr : c.labelEn}
                  </option>
                ))}
              </select>
            )}
            <select
              value={targetCountry}
              onChange={(e) => setTargetCountry(e.target.value)}
              className={`rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2.5 text-xs font-semibold text-[#F8FAFC] outline-none ${
                isReel ? '' : 'col-span-2'
              }`}
            >
              {TARGET_COUNTRIES.map((c) => (
                <option key={c.code} value={c.code}>
                  {c.flag} {language === 'AR' ? c.nameAr : c.nameEn}
                </option>
              ))}
            </select>
          </div>

          <label className="flex cursor-pointer items-center justify-between rounded-2xl border border-white/10 bg-[#1B2030] px-4 py-3">
            <span className="text-xs font-bold text-[#F8FAFC]">{strings.addBannerToggle}</span>
            <input
              type="checkbox"
              checked={hasBanner}
              onChange={(e) => setHasBanner(e.target.checked)}
              className="h-4 w-4 accent-[#00E5C3]"
            />
          </label>

          {hasBanner && (
            <div className="space-y-3 rounded-2xl border border-[#00E5C3]/25 bg-[#090B10]/50 p-3.5">
              <div className="grid grid-cols-2 gap-2">
                {(['BUY', 'REGISTER', 'DOWNLOAD', 'PAID_TASK'] as ActionType[]).map((at) => (
                  <button
                    key={at}
                    type="button"
                    onClick={() => setActionType(at)}
                    className={`rounded-xl border px-2 py-1.5 text-[11px] font-bold ${
                      actionType === at
                        ? 'border-[#00E5C3] bg-[#00E5C3]/15 text-[#00E5C3]'
                        : 'border-white/10 bg-[#1B2030] text-[#94A3B8]'
                    }`}
                  >
                    {at}
                  </button>
                ))}
              </div>
              <input
                type="text"
                value={bannerTitle}
                onChange={(e) => setBannerTitle(e.target.value)}
                placeholder={strings.bannerTitleLabel}
                className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] outline-none"
              />
              <div className="grid grid-cols-2 gap-2">
                <input
                  type="number"
                  step="0.01"
                  value={priceUsd}
                  onChange={(e) => setPriceUsd(e.target.value)}
                  placeholder={strings.priceUsdLabel}
                  className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] outline-none"
                />
                <input
                  type="text"
                  value={rewardText}
                  onChange={(e) => setRewardText(e.target.value)}
                  placeholder={strings.rewardTextLabel}
                  className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] outline-none"
                />
              </div>
              <input
                type="text"
                value={promoCode}
                onChange={(e) => setPromoCode(e.target.value)}
                placeholder={strings.promoCodeLabel}
                className="w-full rounded-xl border border-dashed border-[#00E5C3]/50 bg-[#0D3327]/30 px-3 py-2 text-xs font-mono text-[#F8FAFC] outline-none"
                dir="ltr"
              />
              <input
                type="url"
                value={bannerUrl}
                onChange={(e) => setBannerUrl(e.target.value)}
                placeholder={strings.bannerUrlLabel}
                className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] outline-none"
                dir="ltr"
              />
              {verifyNotice && (
                <div className="flex items-center gap-1.5 rounded-xl bg-[#0D3327] px-3 py-2 text-xs font-bold text-[#10B981]">
                  <CheckCircle2 className="h-4 w-4 shrink-0" />
                  <span>{verifyNotice}</span>
                </div>
              )}
            </div>
          )}
        </div>

        <div className="flex justify-end gap-2 border-t border-white/10 p-4">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl bg-white/5 px-4 py-2 text-xs font-bold text-[#94A3B8] hover:text-white"
          >
            {strings.cancelButton}
          </button>
          <button
            type="submit"
            disabled={saving}
            className="rounded-xl bg-[#00E5C3] px-5 py-2 text-xs font-extrabold text-[#090B10] hover:bg-[#00caa9] disabled:opacity-50"
          >
            {strings.saveChangesButton}
          </button>
        </div>
      </form>
    </div>
  );
};

interface DeleteConfirmModalProps {
  target: EditablePost | null;
  strings: AppStrings;
  onClose: () => void;
  onDeleted: (msg: string) => void;
}

export const DeleteConfirmModal: React.FC<DeleteConfirmModalProps> = ({
  target,
  strings,
  onClose,
  onDeleted,
}) => {
  const [deleting, setDeleting] = useState(false);
  if (!target) return null;

  const handleConfirm = async () => {
    setDeleting(true);
    try {
      if (target.kind === 'REEL') {
        await deleteReelDoc(target.data.id);
      } else {
        await deleteGuideDoc(target.data.id);
      }
      onDeleted(strings.postDeletedToast);
      onClose();
    } finally {
      setDeleting(false);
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
        <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-2xl bg-[#FF4D67]/15 text-[#FF4D67]">
          <Trash2 className="h-6 w-6" />
        </div>
        <h3 className="text-base font-extrabold text-[#F8FAFC]">{strings.deleteConfirmTitle}</h3>
        <p className="mt-1 text-sm text-[#94A3B8]">{strings.deleteConfirmBody}</p>
        <div className="mt-5 flex justify-end gap-2">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl bg-white/5 px-4 py-2 text-xs font-bold text-[#94A3B8] hover:text-white"
          >
            {strings.cancelButton}
          </button>
          <button
            type="button"
            disabled={deleting}
            onClick={handleConfirm}
            className="rounded-xl bg-[#FF4D67] px-4 py-2 text-xs font-extrabold text-white hover:bg-[#ff3654] disabled:opacity-50"
          >
            {strings.confirmDeleteButton}
          </button>
        </div>
      </div>
    </div>
  );
};
