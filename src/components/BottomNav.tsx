import React from 'react';
import { BookOpen, Film, Plus, User } from 'lucide-react';
import { AppLanguage, MainFeedTab } from '../types/models';

interface BottomNavProps {
  language: AppLanguage;
  mainTab: MainFeedTab;
  isSignedIn: boolean;
  userAvatarUrl?: string;
  userInitials?: string;
  profileBadgeCount: number;
  onSelectReels: () => void;
  onSelectGuides: () => void;
  onOpenPublish: () => void;
  onOpenProfile: () => void;
}

export const BottomNav: React.FC<BottomNavProps> = ({
  language,
  mainTab,
  isSignedIn,
  userAvatarUrl,
  userInitials,
  profileBadgeCount,
  onSelectReels,
  onSelectGuides,
  onOpenPublish,
  onOpenProfile,
}) => {
  const isReels = mainTab === 'REELS';
  const isGuides = mainTab === 'GUIDES';

  return (
    <nav
      className="fixed inset-x-0 bottom-0 z-40 border-t border-white/10 bg-[#090B10]/95 backdrop-blur-xl pb-safe"
      aria-label="Bottom Navigation"
    >
      <div className="mx-auto grid h-[60px] max-w-lg grid-cols-4 items-center px-1">
        {/* Reels */}
        <button
          type="button"
          onClick={onSelectReels}
          className={`flex h-full min-h-[48px] flex-col items-center justify-center gap-1 whitespace-nowrap transition ${
            isReels ? 'text-[#FF4D67]' : 'text-[#94A3B8] hover:text-white'
          }`}
        >
          <Film className={`h-5 w-5 ${isReels ? 'scale-105' : ''}`} />
          <span className="text-[10px] font-bold leading-none">
            {language === 'AR' ? 'ريلز' : 'Reels'}
          </span>
        </button>

        {/* Guides */}
        <button
          type="button"
          onClick={onSelectGuides}
          className={`flex h-full min-h-[48px] flex-col items-center justify-center gap-1 whitespace-nowrap transition ${
            isGuides ? 'text-[#00E5C3]' : 'text-[#94A3B8] hover:text-white'
          }`}
        >
          <BookOpen className={`h-5 w-5 ${isGuides ? 'scale-105' : ''}`} />
          <span className="text-[10px] font-bold leading-none">
            {language === 'AR' ? 'شروحات' : 'Guides'}
          </span>
        </button>

        {/* Publish */}
        <button
          type="button"
          onClick={onOpenPublish}
          className="flex h-full min-h-[48px] flex-col items-center justify-center gap-1 whitespace-nowrap text-[#F8FAFC] transition active:scale-95"
        >
          <span className="flex h-7 w-11 items-center justify-center rounded-xl bg-gradient-to-r from-[#FF4D67] to-[#00E5C3] text-[#090B10] shadow-md">
            <Plus className="h-5 w-5 stroke-[2.8]" />
          </span>
          <span className="text-[10px] font-bold leading-none">
            {language === 'AR' ? 'نشر' : 'Post'}
          </span>
        </button>

        {/* Profile */}
        <button
          type="button"
          onClick={onOpenProfile}
          className="relative flex h-full min-h-[48px] flex-col items-center justify-center gap-1 whitespace-nowrap text-[#94A3B8] transition hover:text-white"
        >
          <span className="relative flex h-6 w-6 items-center justify-center">
            {isSignedIn && userAvatarUrl ? (
              <img
                src={userAvatarUrl}
                alt="profile"
                className="h-6 w-6 rounded-full border border-[#00E5C3]/70 object-cover"
              />
            ) : isSignedIn && userInitials ? (
              <span className="flex h-6 w-6 items-center justify-center rounded-full border border-[#00E5C3]/70 bg-[#1B2030] text-[9px] font-black text-[#00E5C3]">
                {userInitials}
              </span>
            ) : (
              <User className="h-5 w-5" />
            )}
            {profileBadgeCount > 0 && (
              <span className="absolute -end-1.5 -top-1 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-[#FF4D67] px-1 text-[9px] font-bold text-white">
                {profileBadgeCount > 9 ? '9+' : profileBadgeCount}
              </span>
            )}
          </span>
          <span className="text-[10px] font-bold leading-none">
            {language === 'AR' ? 'حسابي' : 'Profile'}
          </span>
        </button>
      </div>
    </nav>
  );
};
