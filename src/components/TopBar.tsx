import React from 'react';
import { Globe, Search } from 'lucide-react';
import {
  AppLanguage,
  MainFeedTab,
  REEL_CATEGORIES,
  ReelCategory,
  ReelsFeedTab,
  getCountryByCode,
} from '../types/models';
import { AppStrings } from '../i18n/strings';

interface TopBarProps {
  language: AppLanguage;
  strings: AppStrings;
  mainTab: MainFeedTab;
  reelsFeedTab: ReelsFeedTab;
  selectedCountry: string;
  selectedCategory: ReelCategory;
  onMainTabChange: (tab: MainFeedTab) => void;
  onReelsFeedTabChange: (tab: ReelsFeedTab) => void;
  onOpenCountryPicker: () => void;
  onCategoryChange: (cat: ReelCategory) => void;
  onOpenSearch: () => void;
  onToggleLanguage: () => void;
}

export const TopBar: React.FC<TopBarProps> = ({
  language,
  strings,
  mainTab,
  reelsFeedTab,
  selectedCountry,
  selectedCategory,
  onMainTabChange,
  onReelsFeedTabChange,
  onOpenCountryPicker,
  onCategoryChange,
  onOpenSearch,
  onToggleLanguage,
}) => {
  const country = getCountryByCode(selectedCountry);

  return (
    <header className="sticky top-0 z-30 shrink-0 border-b border-white/10 bg-[#090B10]/92 backdrop-blur-xl pt-safe">
      <div className="mx-auto max-w-5xl px-3 sm:px-4">
        {/* Ultra-compact single-row header: Logo, Search, Country Filter, EN/AR */}
        <div className="flex h-12 flex-nowrap items-center justify-between gap-2">
          <button
            type="button"
            onClick={() => onMainTabChange('REELS')}
            className="flex shrink-0 items-center gap-2 whitespace-nowrap text-start"
          >
            <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-lg bg-gradient-to-br from-[#FF4D67] to-[#00E5C3] text-[11px] font-black text-[#090B10] shadow">
              SR
            </span>
            <span className="text-[15px] font-extrabold tracking-tight text-[#F8FAFC] whitespace-nowrap">
              SolveReels
            </span>
          </button>

          <div className="flex shrink-0 flex-nowrap items-center gap-1.5">
            <button
              type="button"
              onClick={onOpenSearch}
              className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full border border-white/10 bg-[#131722] text-[#F8FAFC] transition hover:border-[#00E5C3]/50"
              aria-label="Search"
              title="Search"
            >
              <Search className="h-4 w-4" />
            </button>

            <button
              type="button"
              onClick={onOpenCountryPicker}
              className="flex h-8 shrink-0 items-center gap-1 whitespace-nowrap rounded-full border border-white/10 bg-[#131722] px-2.5 text-xs font-semibold text-[#F8FAFC] transition hover:border-[#00E5C3]/50"
              aria-label={strings.selectCountryTitle}
              title={strings.selectCountryTitle}
            >
              {selectedCountry === 'ALL' ? (
                <Globe className="h-3.5 w-3.5 shrink-0 text-[#00E5C3]" />
              ) : (
                <span className="text-sm leading-none">{country.flag}</span>
              )}
              <span className="hidden text-[11px] sm:inline">
                {language === 'AR' ? country.nameAr : country.nameEn}
              </span>
            </button>

            <button
              type="button"
              onClick={onToggleLanguage}
              className="flex h-8 shrink-0 items-center justify-center whitespace-nowrap rounded-full border border-white/10 bg-[#131722] px-2.5 text-[11px] font-extrabold text-[#00E5C3] transition hover:border-[#00E5C3]/50"
              aria-label="Switch Language"
              title="Switch Language"
            >
              {strings.switchLangLabel}
            </button>
          </div>
        </div>

        {/* Single-line horizontally scrollable categories & feed strip (Reels) */}
        {mainTab === 'REELS' && (
          <div className="flex flex-nowrap items-center gap-1.5 overflow-x-auto whitespace-nowrap pb-2 pt-0.5 no-scrollbar scroll-smooth">
            <button
              type="button"
              onClick={() => onReelsFeedTabChange('FOR_YOU')}
              className={`shrink-0 whitespace-nowrap rounded-full border px-3 py-1 text-[11px] font-bold transition ${
                reelsFeedTab === 'FOR_YOU'
                  ? 'border-[#FF4D67] bg-[#FF4D67]/20 text-[#FF4D67]'
                  : 'border-white/10 bg-[#131722] text-[#94A3B8] hover:text-white'
              }`}
            >
              {strings.forYouTab}
            </button>

            <button
              type="button"
              onClick={() => onReelsFeedTabChange('FOLLOWING')}
              className={`shrink-0 whitespace-nowrap rounded-full border px-3 py-1 text-[11px] font-bold transition ${
                reelsFeedTab === 'FOLLOWING'
                  ? 'border-[#FF4D67] bg-[#FF4D67]/20 text-[#FF4D67]'
                  : 'border-white/10 bg-[#131722] text-[#94A3B8] hover:text-white'
              }`}
            >
              {strings.followingTab}
            </button>

            <div className="mx-0.5 h-4 w-px shrink-0 bg-white/15" />

            {REEL_CATEGORIES.map((cat) => {
              const active = selectedCategory === cat.id;
              return (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => onCategoryChange(cat.id)}
                  className={`shrink-0 whitespace-nowrap rounded-full border px-3 py-1 text-[11px] font-semibold transition ${
                    active
                      ? 'border-[#00E5C3] bg-[#00E5C3]/15 text-[#00E5C3]'
                      : 'border-white/10 bg-[#131722] text-[#94A3B8] hover:text-white'
                  }`}
                >
                  {language === 'AR' ? cat.labelAr : cat.labelEn}
                </button>
              );
            })}
          </div>
        )}
      </div>
    </header>
  );
};
