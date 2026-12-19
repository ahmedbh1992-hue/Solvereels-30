import React, { useMemo, useState } from 'react';
import { Check, Search, X } from 'lucide-react';
import { AppLanguage, TARGET_COUNTRIES, TargetCountry } from '../types/models';
import { AppStrings } from '../i18n/strings';

interface CountryPickerProps {
  open: boolean;
  selectedCode: string;
  language: AppLanguage;
  strings: AppStrings;
  onSelect: (code: string) => void;
  onClose: () => void;
}

export const CountryPicker: React.FC<CountryPickerProps> = ({
  open,
  selectedCode,
  language,
  strings,
  onSelect,
  onClose,
}) => {
  const [query, setQuery] = useState('');

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return TARGET_COUNTRIES;
    return TARGET_COUNTRIES.filter(
      (c) =>
        c.nameAr.toLowerCase().includes(q) ||
        c.nameEn.toLowerCase().includes(q) ||
        c.code.toLowerCase().includes(q) ||
        c.currencyCode.toLowerCase().includes(q)
    );
  }, [query]);

  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center bg-black/70 p-0 backdrop-blur-sm sm:items-center sm:p-4"
      onClick={onClose}
    >
      <div
        className="flex max-h-[82vh] w-full max-w-md flex-col overflow-hidden rounded-t-3xl border border-white/10 bg-[#131722] shadow-2xl sm:rounded-3xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-white/10 px-5 py-4">
          <h2 className="text-base font-bold text-[#F8FAFC]">{strings.selectCountryTitle}</h2>
          <button
            type="button"
            onClick={onClose}
            className="flex h-9 w-9 items-center justify-center rounded-full bg-white/5 text-[#94A3B8] hover:bg-white/10 hover:text-white"
            aria-label={strings.closeLabel}
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <div className="px-4 py-3">
          <div className="flex items-center gap-2 rounded-2xl border border-white/10 bg-[#1B2030] px-3.5 py-2.5">
            <Search className="h-4 w-4 shrink-0 text-[#94A3B8]" />
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder={strings.searchCountryPlaceholder}
              className="w-full bg-transparent text-sm text-[#F8FAFC] placeholder-[#94A3B8] outline-none"
              autoFocus
            />
            {query && (
              <button type="button" onClick={() => setQuery('')} className="text-[#94A3B8] hover:text-white">
                <X className="h-4 w-4" />
              </button>
            )}
          </div>
        </div>

        <div className="flex-1 overflow-y-auto px-3 pb-4">
          {filtered.length === 0 ? (
            <div className="py-10 text-center text-sm text-[#94A3B8]">{strings.noCountriesFound}</div>
          ) : (
            <div className="space-y-1">
              {filtered.map((c: TargetCountry) => {
                const isSelected = c.code === selectedCode;
                return (
                  <button
                    key={c.code}
                    type="button"
                    onClick={() => {
                      onSelect(c.code);
                      setQuery('');
                      onClose();
                    }}
                    className={`flex w-full items-center justify-between rounded-2xl px-3.5 py-2.5 text-start transition ${
                      isSelected
                        ? 'border border-[#00E5C3]/50 bg-[#00E5C3]/10 text-[#00E5C3]'
                        : 'text-[#F8FAFC] hover:bg-white/5'
                    }`}
                  >
                    <div className="flex items-center gap-3">
                      <span className="text-xl">{c.flag}</span>
                      <div>
                        <div className="text-sm font-semibold">
                          {language === 'AR' ? c.nameAr : c.nameEn}
                        </div>
                        <div className="text-[11px] text-[#94A3B8]">
                          {language === 'AR' ? c.nameEn : c.nameAr} • {c.currencyCode}
                        </div>
                      </div>
                    </div>
                    {isSelected && <Check className="h-4 w-4 shrink-0 text-[#00E5C3]" />}
                  </button>
                );
              })}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
