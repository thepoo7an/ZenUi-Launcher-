import React, { useEffect, useState } from 'react';
import { ChevronUp, Flashlight, Moon, Timer, Wind } from 'lucide-react';
import { FOCUS_PROFILES, LOCK_FOCUS_NOTIFICATIONS } from '../data/iosApps';
import { useFocusActions, useFocusTimer } from '../state/FocusContext';

function formatLockTime(date: Date): string {
  const h = date.getHours() % 12 || 12;
  const m = String(date.getMinutes()).padStart(2, '0');
  return `${h}:${m}`;
}

function formatLockDate(date: Date): string {
  return date.toLocaleDateString([], {
    weekday: 'long',
    month: 'long',
    day: 'numeric'
  });
}

function formatTimerShort(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export const IosLockScreen: React.FC = () => {
  const { isLockScreenOpen } = useFocusActions();
  if (!isLockScreenOpen) return null;
  return <IosLockScreenInner />;
};

const IosLockScreenInner: React.FC = () => {
  const {
    activeProfile,
    stats,
    isTorchOn,
    unlockScreen,
    toggleTorch,
    setFocusProfile,
    openFocusSheet
  } = useFocusActions();
  const timer = useFocusTimer();

  const [now, setNow] = useState(() => new Date());
  const [summaryDismissed, setSummaryDismissed] = useState(false);

  useEffect(() => {
    const id = window.setInterval(() => setNow(new Date()), 15000);
    return () => window.clearInterval(id);
  }, []);

  const profile = FOCUS_PROFILES[activeProfile];

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label="iOS Lock Screen"
      className="animate-ios-pop fixed inset-0 z-40 flex flex-col items-center justify-between px-5 pt-14 pb-5 text-white"
    >
      {/* Top Lock Clock & Circular Complications (matches Screenshot 1 & 2) */}
      <div className="flex w-full max-w-[390px] flex-col items-center text-center">
        <div className="text-[16px] font-semibold tracking-tight text-white/90">
          {formatLockDate(now)}
        </div>

        <div
          className="tabular-nums-ios mt-0.5 text-[78px] leading-[0.95] font-bold tracking-tight text-white/95"
          style={{ textShadow: '0 8px 28px rgba(0,0,0,0.22)' }}
        >
          {formatLockTime(now)}
        </div>

        {/* 4 Circular iOS Lock Screen Complication Widgets */}
        <div className="mt-4 flex items-center justify-center gap-3.5">
          <button
            type="button"
            onClick={() => {
              unlockScreen();
              openFocusSheet('timer');
            }}
            className="ios-clear-squircle flex h-[54px] w-[54px] cursor-pointer flex-col items-center justify-center !rounded-full"
          >
            <Timer size={15} className="text-white/90" />
            <span className="tabular-nums-ios mt-0.5 text-[10px] font-bold">
              {timer.isRunning ? formatTimerShort(timer.remainingSeconds) : `${timer.durationMinutes}m`}
            </span>
          </button>

          <button
            type="button"
            onClick={() => {
              unlockScreen();
              openFocusSheet('breathe');
            }}
            className="ios-clear-squircle flex h-[54px] w-[54px] cursor-pointer flex-col items-center justify-center !rounded-full"
          >
            <Wind size={15} className="text-white/90" />
            <span className="text-[9.5px] font-semibold text-white/85">4·7·8</span>
          </button>

          <div className="ios-clear-squircle flex h-[54px] w-[54px] flex-col items-center justify-center !rounded-full">
            <span className="tabular-nums-ios text-[13px] font-bold">{stats.focusedMinutesToday}</span>
            <span className="text-[9px] font-medium text-white/80">MIN</span>
          </div>

          <button
            type="button"
            onClick={() => {
              unlockScreen();
              openFocusSheet('modes');
            }}
            className="ios-clear-squircle flex h-[54px] w-[54px] cursor-pointer flex-col items-center justify-center !rounded-full"
          >
            <Moon size={15} style={{ color: profile.accentHex }} className="fill-current" />
            <span className="max-w-[44px] truncate text-[9px] font-semibold">
              {profile.shortLabel}
            </span>
          </button>
        </div>
      </div>

      {/* Notification Center / Focus Summary Glass Cards (matches Screenshot 1) */}
      <div className="my-auto flex w-full max-w-[390px] flex-col gap-2.5">
        <div className="flex items-center justify-between px-1">
          <span className="text-[20px] font-semibold tracking-tight text-white">
            Focus Center
          </span>
          <span className="text-[12px] font-medium text-white/75">{profile.label}</span>
        </div>

        {!summaryDismissed && activeProfile !== 'off' ? (
          <>
            {LOCK_FOCUS_NOTIFICATIONS.map((item) => (
              <div key={item.id} className="ios-liquid-glass rounded-[24px] p-3.5 text-left">
                <div className="flex items-center justify-between text-[11.5px] text-white/75">
                  <span className="font-semibold text-white/95">{item.appLabel}</span>
                  <span>{item.timeLabel}</span>
                </div>
                <div className="mt-0.5 text-[13.5px] font-semibold text-white">{item.title}</div>
                <p className="mt-0.5 text-[12px] leading-snug text-white/80">{item.summary}</p>
              </div>
            ))}

            <div className="ios-liquid-glass rounded-[24px] p-3.5 text-left">
              <p className="text-[12.5px] leading-snug text-white/85">
                {profile.silencedSummary}. Continue holding distracting apps quietly?
              </p>
              <div className="mt-3 grid grid-cols-2 gap-2.5">
                <button
                  type="button"
                  onClick={() => setFocusProfile('off')}
                  className="h-10 cursor-pointer rounded-full bg-white/14 text-[13px] font-semibold text-white transition-transform active:scale-95"
                >
                  Turn Off
                </button>
                <button
                  type="button"
                  onClick={() => setSummaryDismissed(true)}
                  className="h-10 cursor-pointer rounded-full bg-white/22 text-[13px] font-semibold text-white transition-transform active:scale-95"
                >
                  Continue
                </button>
              </div>
            </div>
          </>
        ) : (
          <div className="ios-liquid-glass rounded-[24px] p-4 text-center text-[13px] text-white/80">
            {activeProfile === 'off'
              ? 'Focus is currently off. Tap the moon badge below to enable Deep Work.'
              : 'All notifications neatly silenced while Focus is active.'}
          </div>
        )}
      </div>

      {/* Bottom Quick Buttons + Home Indicator Bar */}
      <div className="flex w-full max-w-[390px] flex-col items-center">
        <div className="flex w-full items-center justify-between px-3">
          <button
            type="button"
            onClick={toggleTorch}
            aria-label="Toggle Flashlight"
            className={`flex h-12 w-12 cursor-pointer items-center justify-center rounded-full transition-transform active:scale-90 ${
              isTorchOn ? 'bg-white text-[#0c3158]' : 'ios-clear-squircle text-white'
            }`}
          >
            <Flashlight size={20} />
          </button>

          <button
            type="button"
            onClick={unlockScreen}
            className="flex cursor-pointer flex-col items-center gap-0.5 rounded-full px-5 py-2 text-white/90 active:scale-95"
          >
            <ChevronUp size={16} />
            <span className="text-[12px] font-medium">Tap to open Home</span>
          </button>

          <button
            type="button"
            onClick={() => setFocusProfile(activeProfile === 'off' ? 'deep_work' : 'off')}
            aria-label="Toggle Focus Mode"
            className="ios-clear-squircle flex h-12 w-12 cursor-pointer items-center justify-center !rounded-full text-white transition-transform active:scale-90"
          >
            <Moon
              size={20}
              style={{ color: activeProfile === 'off' ? '#ffffff' : profile.accentHex }}
              className={activeProfile === 'off' ? '' : 'fill-current'}
            />
          </button>
        </div>

        <div className="mt-4 h-1.5 w-32 rounded-full bg-white/85" />
      </div>
    </div>
  );
};
