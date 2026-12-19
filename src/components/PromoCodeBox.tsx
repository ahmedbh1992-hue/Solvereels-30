import React, { useState } from 'react';
import { Check, Copy, Ticket } from 'lucide-react';
import { AppStrings } from '../i18n/strings';

interface PromoCodeBoxProps {
  code: string;
  strings: AppStrings;
  onCopied?: (msg: string) => void;
  compact?: boolean;
}

export const PromoCodeBox: React.FC<PromoCodeBoxProps> = ({
  code,
  strings,
  onCopied,
  compact = false,
}) => {
  const [copied, setCopied] = useState(false);
  const trimmed = code.trim();
  if (!trimmed) return null;

  const handleCopy = async (e: React.MouseEvent) => {
    e.stopPropagation();
    try {
      await navigator.clipboard.writeText(trimmed);
    } catch {
      const ta = document.createElement('textarea');
      ta.value = trimmed;
      ta.style.position = 'fixed';
      ta.style.opacity = '0';
      document.body.appendChild(ta);
      ta.select();
      document.execCommand('copy');
      document.body.removeChild(ta);
    }
    setCopied(true);
    onCopied?.(strings.copiedToast);
    window.setTimeout(() => setCopied(false), 1800);
  };

  return (
    <div
      className={`flex items-center justify-between gap-2 rounded-xl border border-dashed border-[#00E5C3]/70 bg-[#0D3327]/55 ${
        compact ? 'px-2.5 py-1.5' : 'px-3 py-2'
      }`}
      onClick={(e) => e.stopPropagation()}
    >
      <div className="flex min-w-0 items-center gap-2">
        <Ticket className="h-4 w-4 shrink-0 text-[#00E5C3]" />
        <span
          className={`truncate font-mono font-bold tracking-wider text-[#F8FAFC] ${
            compact ? 'text-xs' : 'text-sm'
          }`}
          dir="ltr"
        >
          {trimmed}
        </span>
      </div>
      <button
        type="button"
        onClick={handleCopy}
        className={`flex shrink-0 items-center gap-1 rounded-lg font-semibold transition ${
          copied
            ? 'bg-[#10B981] text-[#090B10]'
            : 'bg-[#00E5C3]/20 text-[#00E5C3] hover:bg-[#00E5C3]/30'
        } ${compact ? 'px-2.5 py-1 text-[11px]' : 'px-3 py-1.5 text-xs'}`}
      >
        {copied ? (
          <>
            <Check className="h-3.5 w-3.5" />
            <span>{strings.copiedToast}</span>
          </>
        ) : (
          <>
            <Copy className="h-3.5 w-3.5" />
            <span>{strings.copyLabel}</span>
          </>
        )}
      </button>
    </div>
  );
};
