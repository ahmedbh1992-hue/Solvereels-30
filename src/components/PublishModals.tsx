import React, { useMemo, useState } from 'react';
import { CheckCircle2, ImagePlus, Upload, Video, X } from 'lucide-react';
import {
  ActionType,
  AffiliateBanner,
  AppLanguage,
  REEL_CATEGORIES,
  ReelCategory,
  RewardType,
  REWARD_TYPES,
  TARGET_COUNTRIES,
  TrustedDomainsConfig,
  UserPrivateProfile,
  verifyAffiliateUrl,
} from '../types/models';
import { AppStrings, noticeForStatus } from '../i18n/strings';
import { uploadToCloudinary, validateVideoDuration } from '../services/cloudinary';
import { publishGuide, publishReel } from '../services/firestoreService';

interface PostTypeChooserProps {
  open: boolean;
  strings: AppStrings;
  onChooseReel: () => void;
  onChooseGuide: () => void;
  onClose: () => void;
}

export const PostTypeChooser: React.FC<PostTypeChooserProps> = ({
  open,
  strings,
  onChooseReel,
  onChooseGuide,
  onClose,
}) => {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="w-full max-w-sm rounded-3xl border border-white/10 bg-[#131722] p-5 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-base font-extrabold text-[#F8FAFC]">{strings.choosePostTypeTitle}</h2>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>
        <div className="space-y-3">
          <button
            type="button"
            onClick={onChooseReel}
            className="flex w-full items-center gap-3 rounded-2xl border border-[#FF4D67]/40 bg-[#FF4D67]/10 p-4 text-start text-sm font-bold text-[#F8FAFC] hover:bg-[#FF4D67]/20"
          >
            <Video className="h-5 w-5 text-[#FF4D67]" />
            <span>{strings.postReelOption}</span>
          </button>
          <button
            type="button"
            onClick={onChooseGuide}
            className="flex w-full items-center gap-3 rounded-2xl border border-[#00E5C3]/40 bg-[#00E5C3]/10 p-4 text-start text-sm font-bold text-[#F8FAFC] hover:bg-[#00E5C3]/20"
          >
            <ImagePlus className="h-5 w-5 text-[#00E5C3]" />
            <span>{strings.postGuideOption}</span>
          </button>
        </div>
      </div>
    </div>
  );
};

interface PublishReelModalProps {
  open: boolean;
  user: UserPrivateProfile;
  creatorVerified: boolean;
  language: AppLanguage;
  strings: AppStrings;
  trustedDomains: TrustedDomainsConfig;
  defaultCountry: string;
  onClose: () => void;
  onPublished: (msg: string) => void;
}

export const PublishReelModal: React.FC<PublishReelModalProps> = ({
  open,
  user,
  creatorVerified,
  language,
  strings,
  trustedDomains,
  defaultCountry,
  onClose,
  onPublished,
}) => {
  const [title, setTitle] = useState('');
  const [onVideoText, setOnVideoText] = useState('');
  const [category, setCategory] = useState<ReelCategory>('HACKS');
  const [targetCountry, setTargetCountry] = useState(defaultCountry);
  const [videoFile, setVideoFile] = useState<File | null>(null);
  const [durationSec, setDurationSec] = useState(15);
  const [addBanner, setAddBanner] = useState(false);
  const [actionType, setActionType] = useState<ActionType>('BUY');
  const [bannerTitle, setBannerTitle] = useState('');
  const [priceUsd, setPriceUsd] = useState('');
  const [rewardText, setRewardText] = useState('');
  const [rewardType, setRewardType] = useState<RewardType>('MOBILE_TOPUP');
  const [promoCode, setPromoCode] = useState('');
  const [bannerUrl, setBannerUrl] = useState('');
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [error, setError] = useState('');

  const verificationStatus = useMemo(
    () => verifyAffiliateUrl(bannerUrl, trustedDomains),
    [bannerUrl, trustedDomains]
  );
  const verifyNotice = noticeForStatus(strings, verificationStatus);

  if (!open) return null;

  const handleVideoPick = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const f = e.target.files?.[0];
    if (!f) return;
    setError('');
    try {
      const sec = await validateVideoDuration(f, 30);
      setDurationSec(sec);
      setVideoFile(f);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Invalid video');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim()) {
      setError(language === 'AR' ? 'أدخل عنوان الفيديو' : 'Enter a title');
      return;
    }
    if (!videoFile) {
      setError(language === 'AR' ? 'اختر ملف فيديو (حتى 30 ثانية)' : 'Select a video file (max 30s)');
      return;
    }
    if (addBanner && !bannerUrl.trim().toLowerCase().startsWith('https://')) {
      setError(strings.invalidProtocolBadge);
      return;
    }
    setError('');
    setUploading(true);
    setProgress(5);
    try {
      const videoUrl = await uploadToCloudinary(videoFile, true, setProgress);
      const banner: AffiliateBanner | null = addBanner
        ? {
            actionType,
            productNameAr: bannerTitle.trim() || title.trim(),
            productNameEn: bannerTitle.trim() || title.trim(),
            descriptionAr: '',
            descriptionEn: '',
            priceUsd: Math.max(0, Number(priceUsd) || 0),
            url: bannerUrl.trim(),
            realClicks: 0,
            freeClicksLimit: 25,
            isManuallyVerifiedStore: false,
            isEnabledByAdmin: true,
            rewardText: rewardText.trim(),
            rewardType: actionType === 'PAID_TASK' ? rewardType : undefined,
            advertiserContact: '',
            promoCode: promoCode.trim(),
          }
        : null;
      await publishReel({
        user,
        creatorVerified,
        title: title.trim(),
        onVideoText: onVideoText.trim(),
        category,
        targetCountry,
        durationSeconds: durationSec,
        videoUrl,
        banner,
      });
      setTitle('');
      setOnVideoText('');
      setVideoFile(null);
      setBannerTitle('');
      setBannerUrl('');
      setPromoCode('');
      setPriceUsd('');
      setRewardText('');
      setAddBanner(false);
      onPublished(language === 'AR' ? '✅ تم نشر الفيديو بنجاح!' : '✅ Reel published!');
      onClose();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Upload failed');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-3 backdrop-blur-sm">
      <form
        onSubmit={handleSubmit}
        className="flex max-h-[90vh] w-full max-w-lg flex-col overflow-hidden rounded-3xl border border-white/10 bg-[#131722] shadow-2xl"
      >
        <div className="flex items-center justify-between border-b border-white/10 px-5 py-4">
          <h2 className="text-base font-extrabold text-[#F8FAFC]">{strings.createReelTitle}</h2>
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

          <label className="flex cursor-pointer flex-col items-center justify-center gap-2 rounded-2xl border border-dashed border-[#00E5C3]/50 bg-[#1B2030] p-4 text-center hover:bg-[#1B2030]/80">
            <Upload className="h-6 w-6 text-[#00E5C3]" />
            <span className="text-xs font-bold text-[#F8FAFC]">
              {videoFile ? `${videoFile.name} (${durationSec}s)` : strings.videoUploadLabel}
            </span>
            <input type="file" accept="video/*" className="hidden" onChange={handleVideoPick} />
          </label>

          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder={strings.titleLabel}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3.5 py-2.5 text-sm text-[#F8FAFC] placeholder-[#94A3B8] outline-none focus:border-[#00E5C3]"
          />

          <input
            type="text"
            value={onVideoText}
            onChange={(e) => setOnVideoText(e.target.value)}
            placeholder={strings.onVideoTextLabel}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3.5 py-2.5 text-sm text-[#F8FAFC] placeholder-[#94A3B8] outline-none focus:border-[#00E5C3]"
          />

          <div className="grid grid-cols-2 gap-3">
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

            <select
              value={targetCountry}
              onChange={(e) => setTargetCountry(e.target.value)}
              className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2.5 text-xs font-semibold text-[#F8FAFC] outline-none"
            >
              {TARGET_COUNTRIES.map((c) => (
                <option key={c.code} value={c.code}>
                  {c.flag} {language === 'AR' ? c.nameAr : c.nameEn}
                </option>
              ))}
            </select>
          </div>

          <label className="flex items-center justify-between rounded-2xl border border-white/10 bg-[#1B2030] px-4 py-3 cursor-pointer">
            <span className="text-xs font-bold text-[#F8FAFC]">{strings.addBannerToggle}</span>
            <input
              type="checkbox"
              checked={addBanner}
              onChange={(e) => setAddBanner(e.target.checked)}
              className="h-4 w-4 accent-[#00E5C3]"
            />
          </label>

          {addBanner && (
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
                className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
              />

              <div className="grid grid-cols-2 gap-2">
                <input
                  type="number"
                  step="0.01"
                  value={priceUsd}
                  onChange={(e) => setPriceUsd(e.target.value)}
                  placeholder={strings.priceUsdLabel}
                  className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
                />
                <input
                  type="text"
                  value={rewardText}
                  onChange={(e) => setRewardText(e.target.value)}
                  placeholder={strings.rewardTextLabel}
                  className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
                />
              </div>

              {actionType === 'PAID_TASK' && (
                <select
                  value={rewardType}
                  onChange={(e) => setRewardType(e.target.value as RewardType)}
                  className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] outline-none"
                >
                  {REWARD_TYPES.map((rt) => (
                    <option key={rt.id} value={rt.id}>
                      {language === 'AR' ? rt.labelAr : rt.labelEn}
                    </option>
                  ))}
                </select>
              )}

              <input
                type="text"
                value={promoCode}
                onChange={(e) => setPromoCode(e.target.value)}
                placeholder={strings.promoCodeLabel}
                className="w-full rounded-xl border border-dashed border-[#00E5C3]/50 bg-[#0D3327]/30 px-3 py-2 text-xs font-mono text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
                dir="ltr"
              />

              <input
                type="url"
                value={bannerUrl}
                onChange={(e) => setBannerUrl(e.target.value)}
                placeholder={strings.bannerUrlLabel}
                className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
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

          {uploading && (
            <div className="space-y-1">
              <div className="flex justify-between text-[11px] font-semibold text-[#00E5C3]">
                <span>{strings.uploadingText}</span>
                <span>{progress}%</span>
              </div>
              <div className="h-2 w-full overflow-hidden rounded-full bg-white/10">
                <div
                  className="h-full bg-[#00E5C3] transition-all"
                  style={{ width: `${progress}%` }}
                />
              </div>
            </div>
          )}
        </div>

        <div className="border-t border-white/10 p-4 flex justify-end gap-2">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl bg-white/5 px-4 py-2 text-xs font-bold text-[#94A3B8] hover:text-white"
          >
            {strings.cancelButton}
          </button>
          <button
            type="submit"
            disabled={uploading}
            className="rounded-xl bg-[#FF4D67] px-5 py-2 text-xs font-extrabold text-white hover:bg-[#ff3654] disabled:opacity-50"
          >
            {strings.publishButton}
          </button>
        </div>
      </form>
    </div>
  );
};

interface PublishGuideModalProps {
  open: boolean;
  user: UserPrivateProfile;
  creatorVerified: boolean;
  language: AppLanguage;
  strings: AppStrings;
  trustedDomains: TrustedDomainsConfig;
  defaultCountry: string;
  onClose: () => void;
  onPublished: (msg: string) => void;
}

export const PublishGuideModal: React.FC<PublishGuideModalProps> = ({
  open,
  user,
  creatorVerified,
  language,
  strings,
  trustedDomains,
  defaultCountry,
  onClose,
  onPublished,
}) => {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [targetCountry, setTargetCountry] = useState(defaultCountry);
  const [coverFile, setCoverFile] = useState<File | null>(null);
  const [addBanner, setAddBanner] = useState(false);
  const [actionType, setActionType] = useState<ActionType>('BUY');
  const [bannerTitle, setBannerTitle] = useState('');
  const [priceUsd, setPriceUsd] = useState('');
  const [rewardText, setRewardText] = useState('');
  const [promoCode, setPromoCode] = useState('');
  const [bannerUrl, setBannerUrl] = useState('');
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [error, setError] = useState('');

  const verificationStatus = useMemo(
    () => verifyAffiliateUrl(bannerUrl, trustedDomains),
    [bannerUrl, trustedDomains]
  );
  const verifyNotice = noticeForStatus(strings, verificationStatus);

  if (!open) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !content.trim()) {
      setError(language === 'AR' ? 'أدخل عنوان ونص المقال' : 'Enter title and article content');
      return;
    }
    if (addBanner && !bannerUrl.trim().toLowerCase().startsWith('https://')) {
      setError(strings.invalidProtocolBadge);
      return;
    }
    setError('');
    setUploading(true);
    try {
      let coverUrl = '';
      if (coverFile) {
        coverUrl = await uploadToCloudinary(coverFile, false, setProgress);
      }
      const banner: AffiliateBanner | null = addBanner
        ? {
            actionType,
            productNameAr: bannerTitle.trim() || title.trim(),
            productNameEn: bannerTitle.trim() || title.trim(),
            descriptionAr: '',
            descriptionEn: '',
            priceUsd: Math.max(0, Number(priceUsd) || 0),
            url: bannerUrl.trim(),
            realClicks: 0,
            freeClicksLimit: 25,
            isManuallyVerifiedStore: false,
            isEnabledByAdmin: true,
            rewardText: rewardText.trim(),
            advertiserContact: '',
            promoCode: promoCode.trim(),
          }
        : null;
      await publishGuide({
        user,
        creatorVerified,
        title: title.trim(),
        coverImageUrl: coverUrl,
        content: content.trim(),
        targetCountry,
        banner,
      });
      setTitle('');
      setContent('');
      setCoverFile(null);
      setBannerTitle('');
      setBannerUrl('');
      setPromoCode('');
      setPriceUsd('');
      setRewardText('');
      setAddBanner(false);
      onPublished(language === 'AR' ? '✅ تم نشر المقال بنجاح!' : '✅ Guide published!');
      onClose();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to publish');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-3 backdrop-blur-sm">
      <form
        onSubmit={handleSubmit}
        className="flex max-h-[90vh] w-full max-w-lg flex-col overflow-hidden rounded-3xl border border-white/10 bg-[#131722] shadow-2xl"
      >
        <div className="flex items-center justify-between border-b border-white/10 px-5 py-4">
          <h2 className="text-base font-extrabold text-[#F8FAFC]">{strings.createGuideTitle}</h2>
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

          <label className="flex cursor-pointer items-center justify-center gap-2 rounded-2xl border border-dashed border-[#00E5C3]/50 bg-[#1B2030] p-3 text-xs font-bold text-[#F8FAFC]">
            <ImagePlus className="h-5 w-5 text-[#00E5C3]" />
            <span>{coverFile ? coverFile.name : strings.coverImageLabel}</span>
            <input
              type="file"
              accept="image/*"
              className="hidden"
              onChange={(e) => setCoverFile(e.target.files?.[0] || null)}
            />
          </label>

          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder={strings.titleLabel}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3.5 py-2.5 text-sm text-[#F8FAFC] placeholder-[#94A3B8] outline-none focus:border-[#00E5C3]"
          />

          <textarea
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder={strings.guideBodyLabel}
            rows={6}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3.5 py-2.5 text-sm text-[#F8FAFC] placeholder-[#94A3B8] outline-none focus:border-[#00E5C3]"
          />

          <select
            value={targetCountry}
            onChange={(e) => setTargetCountry(e.target.value)}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2.5 text-xs font-semibold text-[#F8FAFC] outline-none"
          >
            {TARGET_COUNTRIES.map((c) => (
              <option key={c.code} value={c.code}>
                {c.flag} {language === 'AR' ? c.nameAr : c.nameEn}
              </option>
            ))}
          </select>

          <label className="flex items-center justify-between rounded-2xl border border-white/10 bg-[#1B2030] px-4 py-3 cursor-pointer">
            <span className="text-xs font-bold text-[#F8FAFC]">{strings.addBannerToggle}</span>
            <input
              type="checkbox"
              checked={addBanner}
              onChange={(e) => setAddBanner(e.target.checked)}
              className="h-4 w-4 accent-[#00E5C3]"
            />
          </label>

          {addBanner && (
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
                className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
              />
              <div className="grid grid-cols-2 gap-2">
                <input
                  type="number"
                  step="0.01"
                  value={priceUsd}
                  onChange={(e) => setPriceUsd(e.target.value)}
                  placeholder={strings.priceUsdLabel}
                  className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
                />
                <input
                  type="text"
                  value={rewardText}
                  onChange={(e) => setRewardText(e.target.value)}
                  placeholder={strings.rewardTextLabel}
                  className="rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
                />
              </div>
              <input
                type="text"
                value={promoCode}
                onChange={(e) => setPromoCode(e.target.value)}
                placeholder={strings.promoCodeLabel}
                className="w-full rounded-xl border border-dashed border-[#00E5C3]/50 bg-[#0D3327]/30 px-3 py-2 text-xs font-mono text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
                dir="ltr"
              />
              <input
                type="url"
                value={bannerUrl}
                onChange={(e) => setBannerUrl(e.target.value)}
                placeholder={strings.bannerUrlLabel}
                className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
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

          {uploading && (
            <div className="text-xs font-semibold text-[#00E5C3]">
              {strings.uploadingText} ({progress}%)
            </div>
          )}
        </div>

        <div className="border-t border-white/10 p-4 flex justify-end gap-2">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl bg-white/5 px-4 py-2 text-xs font-bold text-[#94A3B8] hover:text-white"
          >
            {strings.cancelButton}
          </button>
          <button
            type="submit"
            disabled={uploading}
            className="rounded-xl bg-[#00E5C3] px-5 py-2 text-xs font-extrabold text-[#090B10] hover:bg-[#00caa9] disabled:opacity-50"
          >
            {strings.publishButton}
          </button>
        </div>
      </form>
    </div>
  );
};
