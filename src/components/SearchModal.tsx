import React, { useMemo, useState } from 'react';
import { BadgeCheck, Eye, Search, X } from 'lucide-react';
import {
  AppLanguage,
  CreatorAccount,
  GuideArticle,
  ReelVideo,
  formatCompactCount,
} from '../types/models';
import { AppStrings } from '../i18n/strings';

interface SearchModalProps {
  open: boolean;
  language: AppLanguage;
  strings: AppStrings;
  reels: ReelVideo[];
  guides: GuideArticle[];
  creators: CreatorAccount[];
  onClose: () => void;
  onSelectReel: (reel: ReelVideo) => void;
  onSelectGuide: (guide: GuideArticle) => void;
  onSelectCreator: (uid: string) => void;
}

export const SearchModal: React.FC<SearchModalProps> = ({
  open,
  language,
  strings,
  reels,
  guides,
  creators,
  onClose,
  onSelectReel,
  onSelectGuide,
  onSelectCreator,
}) => {
  const [query, setQuery] = useState('');

  const results = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return { reels: reels.slice(0, 5), guides: guides.slice(0, 4), creators: creators.slice(0, 5) };
    return {
      reels: reels.filter(
        (r) =>
          r.titleAr.toLowerCase().includes(q) ||
          r.titleEn.toLowerCase().includes(q) ||
          r.creatorHandle.toLowerCase().includes(q) ||
          r.onVideoText.toLowerCase().includes(q)
      ),
      guides: guides.filter(
        (g) =>
          g.title.toLowerCase().includes(q) ||
          g.content.toLowerCase().includes(q) ||
          g.creatorHandle.toLowerCase().includes(q)
      ),
      creators: creators.filter(
        (c) =>
          c.handle.toLowerCase().includes(q) ||
          c.displayName.toLowerCase().includes(q)
      ),
    };
  }, [query, reels, guides, creators]);

  if (!open) return null;

  const isEmpty =
    results.reels.length === 0 && results.guides.length === 0 && results.creators.length === 0;

  return (
    <div
      className="fixed inset-0 z-50 flex items-start justify-center bg-black/75 p-3 pt-14 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="flex max-h-[80vh] w-full max-w-lg flex-col overflow-hidden rounded-3xl border border-white/10 bg-[#131722] shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center gap-2 border-b border-white/10 px-4 py-3">
          <Search className="h-4 w-4 text-[#00E5C3]" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={strings.searchPlaceholder}
            className="flex-1 bg-transparent text-sm text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
            autoFocus
          />
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto p-4 space-y-5">
          {isEmpty && (
            <div className="py-12 text-center text-sm text-[#94A3B8]">{strings.noSearchResults}</div>
          )}

          {results.creators.length > 0 && (
            <div>
              <h4 className="mb-2 text-[11px] font-bold uppercase tracking-wider text-[#94A3B8]">
                {language === 'AR' ? 'الصناع' : 'Creators'}
              </h4>
              <div className="space-y-1.5">
                {results.creators.slice(0, 6).map((c) => (
                  <button
                    key={c.uid}
                    type="button"
                    onClick={() => {
                      onSelectCreator(c.uid);
                      onClose();
                    }}
                    className="flex w-full items-center gap-3 rounded-2xl bg-[#1B2030] p-2.5 text-start hover:bg-white/10"
                  >
                    <div className="flex h-9 w-9 items-center justify-center overflow-hidden rounded-full bg-[#090B10] text-xs font-bold text-[#00E5C3]">
                      {c.avatarUrl ? (
                        <img src={c.avatarUrl} alt="" className="h-full w-full object-cover" />
                      ) : (
                        c.avatarInitials
                      )}
                    </div>
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center gap-1">
                        <span className="truncate text-xs font-bold text-[#F8FAFC]">
                          {c.displayName}
                        </span>
                        {c.isVerified && <BadgeCheck className="h-3.5 w-3.5 text-[#00E5C3]" />}
                      </div>
                      <div className="text-[11px] text-[#94A3B8]" dir="ltr">
                        {c.handle} • {formatCompactCount(c.followersCount)} {strings.followersLabel}
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            </div>
          )}

          {results.reels.length > 0 && (
            <div>
              <h4 className="mb-2 text-[11px] font-bold uppercase tracking-wider text-[#94A3B8]">
                {strings.reelsTab}
              </h4>
              <div className="space-y-1.5">
                {results.reels.slice(0, 8).map((r) => (
                  <button
                    key={r.id}
                    type="button"
                    onClick={() => {
                      onSelectReel(r);
                      onClose();
                    }}
                    className="flex w-full items-center justify-between gap-2 rounded-2xl bg-[#1B2030] p-3 text-start hover:bg-white/10"
                  >
                    <div className="min-w-0">
                      <div className="truncate text-xs font-bold text-[#F8FAFC]">
                        {language === 'AR' ? r.titleAr || r.titleEn : r.titleEn || r.titleAr}
                      </div>
                      <div className="text-[11px] text-[#94A3B8]" dir="ltr">
                        {r.creatorHandle}
                      </div>
                    </div>
                    <span className="inline-flex shrink-0 items-center gap-1 text-[11px] text-[#00E5C3]">
                      <Eye className="h-3.5 w-3.5" />
                      {formatCompactCount(r.viewsCount)}
                    </span>
                  </button>
                ))}
              </div>
            </div>
          )}

          {results.guides.length > 0 && (
            <div>
              <h4 className="mb-2 text-[11px] font-bold uppercase tracking-wider text-[#94A3B8]">
                {strings.guidesTab}
              </h4>
              <div className="space-y-1.5">
                {results.guides.slice(0, 8).map((g) => (
                  <button
                    key={g.id}
                    type="button"
                    onClick={() => {
                      onSelectGuide(g);
                      onClose();
                    }}
                    className="flex w-full items-center justify-between gap-2 rounded-2xl bg-[#1B2030] p-3 text-start hover:bg-white/10"
                  >
                    <div className="min-w-0">
                      <div className="truncate text-xs font-bold text-[#F8FAFC]">{g.title}</div>
                      <div className="text-[11px] text-[#94A3B8]" dir="ltr">
                        {g.creatorHandle}
                      </div>
                    </div>
                    <span className="inline-flex shrink-0 items-center gap-1 text-[11px] text-[#00E5C3]">
                      <Eye className="h-3.5 w-3.5" />
                      {formatCompactCount(g.views)}
                    </span>
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
