import React, { useEffect, useRef, useState } from 'react';
import { Bell, ImagePlus, MessageCircle, Send, X } from 'lucide-react';
import {
  AdminChatMessage,
  AppLanguage,
  CreatorAccount,
  CreatorNotification,
  DEFAULT_CREDIT_PACKAGES,
  DEFAULT_TRANSFER_METHODS,
  LegalSection,
  MIN_WITHDRAWAL_USD,
  UserPrivateProfile,
  WithdrawalMethod,
  formatShortDate,
  formatUsdEarnings,
} from '../types/models';
import { AppStrings } from '../i18n/strings';
import { uploadToCloudinary } from '../services/cloudinary';
import {
  markAdminChatRead,
  sendAdminChatMessage,
  submitSupportRequest,
  submitWithdrawalRequest,
  subscribeAdminChatMessages,
} from '../services/firestoreService';

interface PackagesModalProps {
  open: boolean;
  user: UserPrivateProfile | null;
  language: AppLanguage;
  strings: AppStrings;
  onClose: () => void;
  onOpenChatAdmin: () => void;
  onToast: (msg: string) => void;
}

export const PackagesModal: React.FC<PackagesModalProps> = ({
  open,
  user,
  language,
  strings,
  onClose,
  onOpenChatAdmin,
  onToast,
}) => {
  const [selectedPkgId, setSelectedPkgId] = useState(DEFAULT_CREDIT_PACKAGES[1].id);
  const [message, setMessage] = useState('');
  const [receiptFile, setReceiptFile] = useState<File | null>(null);
  const [submitting, setSubmitting] = useState(false);

  if (!open) return null;
  const pkg = DEFAULT_CREDIT_PACKAGES.find((p) => p.id === selectedPkgId) || DEFAULT_CREDIT_PACKAGES[0];

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setSubmitting(true);
    try {
      let receiptUrl = '';
      if (receiptFile) {
        receiptUrl = await uploadToCloudinary(receiptFile, false);
      }
      await submitSupportRequest({ user, pkg, message, receiptImageUrl: receiptUrl });
      setMessage('');
      setReceiptFile(null);
      onToast(language === 'AR' ? '✅ تم إرسال طلب الشحن للمراجعة!' : '✅ Request submitted!');
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-3 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="flex max-h-[90vh] w-full max-w-lg flex-col overflow-hidden rounded-3xl border border-white/10 bg-[#131722] shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-white/10 px-5 py-4">
          <h2 className="text-base font-extrabold text-[#F8FAFC]">{strings.packagesButton}</h2>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="flex-1 space-y-4 overflow-y-auto p-5">
          <div className="space-y-2">
            {DEFAULT_CREDIT_PACKAGES.map((p) => (
              <button
                key={p.id}
                type="button"
                onClick={() => setSelectedPkgId(p.id)}
                className={`flex w-full items-center justify-between rounded-2xl border p-3.5 text-start transition ${
                  selectedPkgId === p.id
                    ? 'border-[#00E5C3] bg-[#00E5C3]/10'
                    : 'border-white/10 bg-[#1B2030]'
                }`}
              >
                <div>
                  <div className="text-sm font-extrabold text-[#F8FAFC]">
                    {language === 'AR' ? p.titleAr : p.titleEn}
                  </div>
                  <div className="text-xs text-[#94A3B8]">
                    {language === 'AR' ? p.subtitleAr : p.subtitleEn}
                  </div>
                </div>
                <div className="text-end font-black text-[#FFB020]">
                  <div className="text-sm">{p.priceMad} MAD</div>
                  <div className="text-[11px] text-[#94A3B8]">${p.priceUsd}</div>
                </div>
              </button>
            ))}
          </div>

          <div className="space-y-2 rounded-2xl bg-[#090B10]/60 p-3 border border-white/5">
            <div className="text-xs font-bold text-[#94A3B8]">
              {language === 'AR' ? 'طرق التحويل:' : 'Transfer Methods:'}
            </div>
            {DEFAULT_TRANSFER_METHODS.map((m) => (
              <div key={m.id} className="flex items-center justify-between gap-2 text-xs">
                <span className="font-bold text-[#F8FAFC]">
                  {language === 'AR' ? m.regionTagAr : m.regionTagEn} • {m.providerName}
                </span>
                <span className="truncate font-mono text-[11px] text-[#00E5C3]" dir="ltr">
                  {m.accountDetails}
                </span>
              </div>
            ))}
          </div>

          <textarea
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            placeholder={language === 'AR' ? 'ملاحظة أو رقم العملية (اختياري)' : 'Note or transaction ref'}
            rows={2}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2 text-xs text-[#F8FAFC] outline-none"
          />

          <label className="flex cursor-pointer items-center justify-center gap-2 rounded-xl border border-dashed border-[#00E5C3]/50 bg-[#1B2030] p-3 text-xs font-bold text-[#00E5C3]">
            <ImagePlus className="h-4 w-4" />
            <span>{receiptFile ? receiptFile.name : (language === 'AR' ? 'إرفاق صورة الإيصال' : 'Attach receipt image')}</span>
            <input
              type="file"
              accept="image/*"
              className="hidden"
              onChange={(e) => setReceiptFile(e.target.files?.[0] || null)}
            />
          </label>

          <div className="flex flex-col gap-2 sm:flex-row">
            <button
              type="submit"
              disabled={submitting}
              className="flex-1 rounded-xl bg-[#00E5C3] py-2.5 text-xs font-extrabold text-[#090B10] disabled:opacity-50"
            >
              {language === 'AR' ? 'إرسال طلب التفعيل' : 'Submit Request'}
            </button>
            <button
              type="button"
              onClick={() => {
                onClose();
                onOpenChatAdmin();
              }}
              className="flex items-center justify-center gap-1.5 rounded-xl border border-[#00E5C3]/40 bg-[#1B2030] px-4 py-2.5 text-xs font-bold text-[#00E5C3]"
            >
              <MessageCircle className="h-4 w-4" />
              <span>{strings.chatWithAdminButton}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

interface WithdrawModalProps {
  open: boolean;
  user: UserPrivateProfile | null;
  creator: CreatorAccount | null;
  language: AppLanguage;
  strings: AppStrings;
  onClose: () => void;
  onOpenChatAdmin: () => void;
  onToast: (msg: string) => void;
}

export const WithdrawModal: React.FC<WithdrawModalProps> = ({
  open,
  user,
  creator,
  language,
  strings,
  onClose,
  onOpenChatAdmin,
  onToast,
}) => {
  const [amount, setAmount] = useState('');
  const [method, setMethod] = useState<WithdrawalMethod>('MOROCCO_CIH_CASHPLUS');
  const [fullName, setFullName] = useState('');
  const [account, setAccount] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (!open || !creator) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    const amt = Number(amount);
    if (!Number.isFinite(amt) || amt < MIN_WITHDRAWAL_USD) {
      setError(language === 'AR' ? `الحد الأدنى للسحب $${MIN_WITHDRAWAL_USD.toFixed(2)}` : `Minimum $${MIN_WITHDRAWAL_USD.toFixed(2)}`);
      return;
    }
    if (amt > creator.viewsEarnings) {
      setError(language === 'AR' ? 'المبلغ أكبر من رصيدك المتاح' : 'Insufficient balance');
      return;
    }
    if (!fullName.trim() || !account.trim()) {
      setError(language === 'AR' ? 'أكمل جميع الحقول' : 'Complete all fields');
      return;
    }
    setError('');
    setSubmitting(true);
    try {
      await submitWithdrawalRequest({
        user,
        amountUsd: amt,
        paymentMethod: method,
        fullName,
        accountOrWallet: account,
        attachmentImageUrl: '',
      });
      setAmount('');
      setAccount('');
      onToast(language === 'AR' ? '✅ تم إرسال طلب السحب!' : '✅ Withdrawal requested!');
      onClose();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-3 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded-3xl border border-white/10 bg-[#131722] shadow-2xl overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-white/10 px-5 py-4">
          <h2 className="text-base font-extrabold text-[#F8FAFC]">{strings.withdrawButton}</h2>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-3 p-5">
          <div className="rounded-2xl bg-[#0D3327]/50 p-3 text-center">
            <div className="text-xs text-[#94A3B8]">{strings.earningsWalletTitle}</div>
            <div className="text-2xl font-black text-[#00E5C3]">
              {formatUsdEarnings(creator.viewsEarnings)}
            </div>
          </div>

          {error && (
            <div className="rounded-xl bg-[#FF4D67]/15 px-3 py-2 text-xs font-semibold text-[#FF4D67]">
              {error}
            </div>
          )}

          <div className="grid grid-cols-2 gap-2">
            <button
              type="button"
              onClick={() => setMethod('MOROCCO_CIH_CASHPLUS')}
              className={`rounded-xl border px-2 py-2 text-[11px] font-bold ${
                method === 'MOROCCO_CIH_CASHPLUS'
                  ? 'border-[#00E5C3] bg-[#00E5C3]/15 text-[#00E5C3]'
                  : 'border-white/10 bg-[#1B2030] text-[#94A3B8]'
              }`}
            >
              🇲🇦 CIH / Cash Plus
            </button>
            <button
              type="button"
              onClick={() => setMethod('GLOBAL_USDT_BINANCE')}
              className={`rounded-xl border px-2 py-2 text-[11px] font-bold ${
                method === 'GLOBAL_USDT_BINANCE'
                  ? 'border-[#00E5C3] bg-[#00E5C3]/15 text-[#00E5C3]'
                  : 'border-white/10 bg-[#1B2030] text-[#94A3B8]'
              }`}
            >
              🌍 USDT / Binance
            </button>
          </div>

          <input
            type="number"
            step="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            placeholder="USD (min 1.00)"
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2.5 text-sm text-[#F8FAFC] outline-none"
          />
          <input
            type="text"
            value={fullName}
            onChange={(e) => setFullName(e.target.value)}
            placeholder={language === 'AR' ? 'الاسم الكامل' : 'Full Name'}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2.5 text-sm text-[#F8FAFC] outline-none"
          />
          <input
            type="text"
            value={account}
            onChange={(e) => setAccount(e.target.value)}
            placeholder={method === 'MOROCCO_CIH_CASHPLUS' ? 'RIB / Phone' : 'USDT TRC20 / Binance ID'}
            className="w-full rounded-xl border border-white/10 bg-[#1B2030] px-3 py-2.5 text-sm text-[#F8FAFC] outline-none"
            dir="ltr"
          />

          <div className="flex flex-col gap-2 pt-1">
            <button
              type="submit"
              disabled={submitting}
              className="w-full rounded-xl bg-[#00E5C3] py-2.5 text-sm font-extrabold text-[#090B10] disabled:opacity-50"
            >
              {strings.withdrawButton}
            </button>
            <button
              type="button"
              onClick={() => {
                onClose();
                onOpenChatAdmin();
              }}
              className="flex w-full items-center justify-center gap-1.5 rounded-xl border border-[#00E5C3]/40 bg-[#1B2030] py-2 text-xs font-bold text-[#00E5C3]"
            >
              <MessageCircle className="h-4 w-4" />
              <span>{strings.chatWithAdminButton}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

interface AdminChatModalProps {
  open: boolean;
  chatUserId: string | null;
  memberHandle: string;
  memberDisplayName: string;
  memberAvatarUrl: string;
  currentUser: UserPrivateProfile | null;
  asAdmin: boolean;
  language: AppLanguage;
  strings: AppStrings;
  onClose: () => void;
}

export const AdminChatModal: React.FC<AdminChatModalProps> = ({
  open,
  chatUserId,
  memberHandle,
  memberDisplayName,
  memberAvatarUrl,
  currentUser,
  asAdmin,
  language,
  strings,
  onClose,
}) => {
  const [messages, setMessages] = useState<AdminChatMessage[]>([]);
  const [text, setText] = useState('');
  const [imageFile, setImageFile] = useState<File | null>(null);
  const [sending, setSending] = useState(false);
  const bottomRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (!open || !chatUserId) return;
    markAdminChatRead(chatUserId, asAdmin).catch(() => {});
    return subscribeAdminChatMessages(chatUserId, (msgs) => {
      setMessages(msgs);
      window.setTimeout(() => bottomRef.current?.scrollIntoView({ behavior: 'smooth' }), 80);
    });
  }, [open, chatUserId, asAdmin]);

  if (!open || !chatUserId || !currentUser) return null;

  const handleSend = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!text.trim() && !imageFile) return;
    setSending(true);
    try {
      let imageUrl = '';
      if (imageFile) {
        imageUrl = await uploadToCloudinary(imageFile, false);
      }
      await sendAdminChatMessage({
        chatUserId,
        sender: currentUser,
        memberHandle,
        memberDisplayName,
        memberAvatarUrl,
        text: text.trim(),
        imageUrl,
        asAdmin,
      });
      setText('');
      setImageFile(null);
    } finally {
      setSending(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-[60] flex items-end justify-center bg-black/80 backdrop-blur-sm sm:items-center sm:p-4"
      onClick={onClose}
    >
      <div
        className="flex h-[85vh] w-full max-w-md flex-col overflow-hidden rounded-t-3xl border border-white/10 bg-[#131722] shadow-2xl sm:rounded-3xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-white/10 bg-[#1B2030] px-4 py-3.5">
          <div>
            <h2 className="text-sm font-extrabold text-[#F8FAFC]">
              {asAdmin ? `${memberDisplayName} (${memberHandle})` : strings.chatWithAdminButton}
            </h2>
            <p className="text-[11px] text-[#00E5C3]">
              {language === 'AR' ? 'محادثة مباشرة خاصة مع الإدارة' : 'Private direct chat with Admin'}
            </p>
          </div>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="flex-1 space-y-2.5 overflow-y-auto p-4">
          {messages.length === 0 ? (
            <div className="py-12 text-center text-xs text-[#94A3B8]">{strings.noMessagesYet}</div>
          ) : (
            messages.map((m) => {
              const mine = m.senderUid === currentUser.uid;
              return (
                <div key={m.id} className={`flex ${mine ? 'justify-end' : 'justify-start'}`}>
                  <div
                    className={`max-w-[82%] space-y-1.5 rounded-2xl px-3.5 py-2.5 ${
                      mine
                        ? 'bg-[#00E5C3] text-[#090B10]'
                        : 'border border-white/10 bg-[#1B2030] text-[#F8FAFC]'
                    }`}
                  >
                    {m.imageUrl && (
                      <img
                        src={m.imageUrl}
                        alt="attachment"
                        className="max-h-56 w-full rounded-xl object-cover"
                      />
                    )}
                    {m.text && <p className="whitespace-pre-wrap text-xs font-medium">{m.text}</p>}
                    <div
                      className={`text-[10px] ${
                        mine ? 'text-[#090B10]/70' : 'text-[#94A3B8]'
                      }`}
                    >
                      {formatShortDate(m.createdAtMillis, language)}
                    </div>
                  </div>
                </div>
              );
            })
          )}
          <div ref={bottomRef} />
        </div>

        <form onSubmit={handleSend} className="border-t border-white/10 p-3 space-y-2">
          {imageFile && (
            <div className="flex items-center justify-between rounded-xl bg-[#1B2030] px-3 py-1.5 text-xs text-[#00E5C3]">
              <span className="truncate">{imageFile.name}</span>
              <button type="button" onClick={() => setImageFile(null)}>
                <X className="h-3.5 w-3.5" />
              </button>
            </div>
          )}
          <div className="flex items-center gap-2">
            <label
              className="flex h-10 w-10 shrink-0 cursor-pointer items-center justify-center rounded-full bg-[#1B2030] text-[#00E5C3] hover:bg-white/10"
              title={strings.attachImageLabel}
            >
              <ImagePlus className="h-4 w-4" />
              <input
                type="file"
                accept="image/*"
                className="hidden"
                onChange={(e) => setImageFile(e.target.files?.[0] || null)}
              />
            </label>
            <input
              type="text"
              value={text}
              onChange={(e) => setText(e.target.value)}
              placeholder={strings.sendMessagePlaceholder}
              className="flex-1 rounded-full border border-white/10 bg-[#1B2030] px-4 py-2.5 text-xs text-[#F8FAFC] placeholder-[#94A3B8] outline-none focus:border-[#00E5C3]"
            />
            <button
              type="submit"
              disabled={sending}
              className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-[#00E5C3] text-[#090B10] disabled:opacity-50"
            >
              <Send className="h-4 w-4" />
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

interface NotificationsModalProps {
  open: boolean;
  notifications: CreatorNotification[];
  language: AppLanguage;
  strings: AppStrings;
  onClose: () => void;
}

export const NotificationsModal: React.FC<NotificationsModalProps> = ({
  open,
  notifications,
  language,
  strings,
  onClose,
}) => {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="flex max-h-[75vh] w-full max-w-md flex-col overflow-hidden rounded-3xl border border-white/10 bg-[#131722] shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-white/10 px-5 py-4">
          <div className="flex items-center gap-2 text-[#00E5C3]">
            <Bell className="h-4 w-4" />
            <h2 className="text-base font-extrabold text-[#F8FAFC]">{strings.notificationsTitle}</h2>
          </div>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>
        <div className="flex-1 space-y-2 overflow-y-auto p-4">
          {notifications.length === 0 ? (
            <div className="py-12 text-center text-xs text-[#94A3B8]">{strings.noNotifications}</div>
          ) : (
            notifications.map((n) => (
              <div key={n.id} className="rounded-2xl border border-white/10 bg-[#1B2030] p-3">
                <p className="text-xs font-semibold text-[#F8FAFC]">
                  {language === 'AR' ? n.messageAr : n.messageEn}
                </p>
                <div className="mt-1 text-[10px] text-[#94A3B8]">
                  {formatShortDate(n.createdAtMillis, language)}
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};

interface LegalModalProps {
  section: LegalSection | null;
  language: AppLanguage;
  strings: AppStrings;
  onClose: () => void;
}

export const LegalModal: React.FC<LegalModalProps> = ({ section, language, strings, onClose }) => {
  if (!section) return null;
  const content: Record<LegalSection, { title: string; body: string }> = {
    PRIVACY_POLICY: {
      title: strings.privacyLabel,
      body:
        language === 'AR'
          ? 'تستخدم منصة SolveReels مصادقة Google الآمنة وتخزين Firebase Firestore لحماية حسابات المستخدمين ومحتواهم وبيانات الأرباح والمحادثات الخاصة مع الإدارة.'
          : 'SolveReels uses Google Sign-In and Firebase Firestore to protect user accounts, content, earnings records, and private messages with administration.',
    },
    TERMS_OF_SERVICE: {
      title: strings.termsLabel,
      body:
        language === 'AR'
          ? 'يُمنع نشر أي محتوى مخالف أو روابط احتيالية أو استخدام التعليقات لنشر الروابط. يحق للإدارة مراجعة أو إخفاء أي منشور مخالف.'
          : 'Publishing prohibited content, scam links, or spam links inside comments is not allowed. Administrators may review or hide violating posts.',
    },
    AFFILIATE_DISCLAIMER: {
      title: strings.disclaimerLabel,
      body: strings.affiliateDisclaimer,
    },
  };
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded-3xl border border-white/10 bg-[#131722] p-5 shadow-2xl space-y-3"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between">
          <h3 className="text-base font-extrabold text-[#F8FAFC]">{content[section].title}</h3>
          <button type="button" onClick={onClose} className="text-[#94A3B8] hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>
        <p className="text-sm leading-relaxed text-[#CBD5E1]">{content[section].body}</p>
      </div>
    </div>
  );
};
