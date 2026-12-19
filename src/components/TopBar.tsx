import React from 'react';
import { Bell, Globe, Plus, Search, Shield, User } from 'lucide-react';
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
  unreadNotifications: number;
  unreadAdminChats: number;
  isAdmin: boolean;
  userAvatarUrl?: string;
  userInitials?: string;
  isSignedIn: boolean;
  onMainTabChange: (tab: MainFeedTab) => void;
  onReelsFeedTabChange: (tab: ReelsFeedTab) => void;
  onOpenCountryPicker: () => void;
  onCategoryChange: (cat: ReelCategory) => void;
  onOpenSearch: () => void;
  onOpenNotifications: () => void;
  onOpenProfile: () => void;
  onOpenPublish: () => void;
  onToggleLanguage: () => void;
  onOpenAdmin: () => void;
}

export const TopBar: React.FC<TopBarProps> = ({
  language,
  strings,
  mainTab,
  reelsFeedTab,
  selectedCountry,
  selectedCategory,
  unreadNotifications,
  unreadAdminChats,
  isAdmin,
  userAvatarUrl,
  userInitials,
  isSignedIn,
  onMainTabChange,
  onReelsFeedTabChange,
  onOpenCountryPicker,
  onCategoryChange,
  onOpenSearch,
  onOpenNotifications,
  onOpenProfile,
  onOpenPublish,
  onToggleLanguage,
  onOpenAdmin,
}) => {
  const country = getCountryByCode(selectedCountry);

  return (
    <header className="sticky top-0 z-30 border-b border-white/10 bg-[#090B10]/90 backdrop-blur-xl">
      <div className="mx-auto max-w-5xl px-3 py-2 sm:px-4">
        <div className="flex items-center justify-between gap-2">
          {/* Brand + Main Tabs */}
          <div className="flex items-center gap-2 sm:gap-3">
            <button
              type="button"
              onClick={() => onMainTabChange('REELS')}
              className="flex shrink-0 items-center gap-1.5 text-start"
            >
              <span className="flex h-8 w-8 items-center justify-center rounded-xl bg-gradient-to-br from-[#FF4D67] to-[#00E5C3] text-xs font-black text-[#090B10] shadow-lg">
                SR
              </span>
              <span className="hidden text-sm font-extrabold tracking-tight text-[#F8FAFC] sm:inline">
                SolveReels
              </span>
            </button>

            <div className="flex items-center rounded-xl bg-[#131722] p-0.5 border border-white/10">
              <button
                type="button"
                onClick={() => onMainTabChange('REELS')}
                className={`rounded-lg px-2.5 py-1 text-xs font-bold transition sm:px-3 ${
                  mainTab === 'REELS'
                    ? 'bg-[#FF4D67] text-white shadow'
                    : 'text-[#94A3B8] hover:text-white'
                }`}
              >
                {strings.reelsTab}
              </button>
              <button
                type="button"
                onClick={() => onMainTabChange('GUIDES')}
                className={`rounded-lg px-2.5 py-1 text-xs font-bold transition sm:px-3 ${
                  mainTab === 'GUIDES'
                    ? 'bg-[#00E5C3] text-[#090B10] shadow'
                    : 'text-[#94A3B8] hover:text-white'
                }`}
              >
                {strings.guidesTab}
              </button>
            </div>
          </div>

          {/* Right Action Controls */}
          <div className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={onOpenCountryPicker}
              className="flex items-center gap-1 rounded-full border border-white/10 bg-[#131722] px-2.5 py-1.5 text-xs font-semibold text-[#F8FAFC] hover:border-[#00E5C3]/50"
              title={strings.selectCountryTitle}
            >
              <span>{country.flag}</span>
              <span className="hidden sm:inline">
                {language === 'AR' ? country.nameAr : country.nameEn}
              </span>
            </button>

            <button
              type="button"
              onClick={onOpenSearch}
              className="flex h-8 w-8 items-center justify-center rounded-full border border-white/10 bg-[#131722] text-[#F8FAFC] hover:border-[#00E5C3]/50"
              aria-label="Search"
            >
              <Search className="h-4 w-4" />
            </button>

            <button
              type="button"
              onClick={onOpenNotifications}
              className="relative flex h-8 w-8 items-center justify-center rounded-full border border-white/10 bg-[#131722] text-[#F8FAFC] hover:border-[#00E5C3]/50"
              aria-label={strings.notificationsTitle}
            >
              <Bell className="h-4 w-4" />
              {unreadNotifications > 0 && (
                <span className="absolute -right-0.5 -top-0.5 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-[#FF4D67] px-1 text-[9px] font-bold text-white">
                  {unreadNotifications > 9 ? '9+' : unreadNotifications}
                </span>
              )}
            </button>

            <button
              type="button"
              onClick={onToggleLanguage}
              className="flex h-8 items-center gap-1 rounded-full border border-white/10 bg-[#131722] px-2 text-[11px] font-bold text-[#94A3B8] hover:text-white"
              title="Language"
            >
              <Globe className="h-3.5 w-3.5" />
              <span>{strings.switchLangLabel}</span>
            </button>

            {isAdmin && (
              <button
                type="button"
                onClick={onOpenAdmin}
                className="relative flex h-8 w-8 items-center justify-center rounded-full border border-[#FFB020]/50 bg-[#FFB020]/15 text-[#FFB020] hover:bg-[#FFB020]/25"
                title={strings.adminPanelTitle}
              >
                <Shield className="h-4 w-4" />
                {unreadAdminChats > 0 && (
                  <span className="absolute -right-0.5 -top-0.5 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-[#FF4D67] px-1 text-[9px] font-bold text-white">
                    {unreadAdminChats > 9 ? '9+' : unreadAdminChats}
                  </span>
                )}
              </button>
            )}

            <button
              type="button"
              onClick={onOpenPublish}
              className="flex h-8 items-center gap-1 rounded-full bg-[#FF4D67] px-2.5 text-xs font-bold text-white shadow hover:bg-[#ff3654]"
              title={strings.publishButton}
            >
              <Plus className="h-4 w-4" />
              <span className="hidden sm:inline">{strings.publishButton}</span>
            </button>

            <button
              type="button"
              onClick={onOpenProfile}
              className="flex h-8 w-8 items-center justify-center overflow-hidden rounded-full border border-[#00E5C3]/50 bg-[#1B2030] text-[11px] font-bold text-[#00E5C3]"
              aria-label="Profile"
            >
              {isSignedIn && userAvatarUrl ? (
                <img src={userAvatarUrl} alt="avatar" className="h-full w-full object-cover" />
              ) : isSignedIn && userInitials ? (
                <span>{userInitials}</span>
              ) : (
                <User className="h-4 w-4" />
              )}
            </button>
          </div>
        </div>

        {/* Sub-bar for Reels: For You / Following + Categories */}
        {mainTab === 'REELS' && (
          <div className="mt-2 flex items-center gap-2 overflow-x-auto pb-0.5 no-scrollbar">
            <div className="flex shrink-0 items-center gap-1 rounded-full border border-white/10 bg-[#131722] p-0.5">
              <button
                type="button"
                onClick={() => onReelsFeedTabChange('FOR_YOU')}
                className={`rounded-full px-2.5 py-1 text-[11px] font-bold transition ${
                  reelsFeedTab === 'FOR_YOU'
                    ? 'bg-white/15 text-[#F8FAFC]'
                    : 'text-[#94A3B8] hover:text-white'
                }`}
              >
                {strings.forYouTab}
              </button>
              <button
                type="button"
                onClick={() => onReelsFeedTabChange('FOLLOWING')}
                className={`rounded-full px-2.5 py-1 text-[11px] font-bold transition ${
                  reelsFeedTab === 'FOLLOWING'
                    ? 'bg-white/15 text-[#F8FAFC]'
                    : 'text-[#94A3B8] hover:text-white'
                }`}
              >
                {strings.followingTab}
              </button>
            </div>

            <div className="h-4 w-px shrink-0 bg-white/10" />

            {REEL_CATEGORIES.map((cat) => {
              const active = selectedCategory === cat.id;
              return (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => onCategoryChange(cat.id)}
                  className={`shrink-0 rounded-full border px-2.5 py-1 text-[11px] font-semibold transition ${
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
