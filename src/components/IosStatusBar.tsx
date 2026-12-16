import React, { useEffect, useState } from 'react';
import { Moon, Pause, Sparkles } from 'lucide-react';
import { FOCUS_PROFILES } from '../data/iosApps';
import { useFocusActions, useFocusTimer } from '../state/FocusContext';

function formatClock(date: Date): string {
  const h = date.getHours() % 12 || 12;
  const m = String(date.getMinutes()).padStart(2, '0');
  return `${h}:${m}`;
}

function formatTimerShort(totalSeconds: number): string {
  const m = Math.floor(totalSeconds / 60);
  const s = totalSeconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export const IosStatusBar: React.FC = React.memo(() => {
  const {
    activeProfile,
    batteryPercent,
    isCharging,
    openFocusSheet,
    openLockScreen,
    isLockScreenOpen
  } = useFocusActions();
  const timer = useFocusTimer();

  const [clockText, setClockText] = useState(() => formatClock(new Date()));

  useEffect(() => {
    const id = window.setInterval(() => {
      setClockText(formatClock(new Date()));
    }, 15000);
    return () => window.clearInterval(id);
  }, []);

  const profile = FOCUS_PROFILES[activeProfile];
  const hasActiveCountdown =
    timer.isRunning || timer.remainingSeconds < timer.durationMinutes * 60;
  const showLiveIsland =
    !isLockScreenOpen && (hasActiveCountdown || activeProfile !== 'off');

  const progress =
    timer.durationMinutes > 0
      ? Math.max(0, Math.min(1, timer.remainingSeconds / (timer.durationMinutes * 60)))
      : 0;

  return (
    <header className="relative z-30 flex h-12 w-full items-center justify-between px-5 pt-1 select-none">
      {/* Left: Time + subtle Focus crescent when active */}
      <button
        type="button"
        onClick={openLockScreen}
        aria-label="Open Lock Screen and Focus Digest"
        className="flex min-h-[36px] min-w-[72px] cursor-pointer items-center gap-1.5 text-left"
      >
        <span className="tabular-nums-ios text-[15px] font-semibold tracking-tight text-white">
          {clockText}
        </span>
        {activeProfile !== 'off' && (
          <Moon size={12} className="fill-white/90 text-white/90" aria-hidden="true" />
        )}
      </button>

      {/* Center: Interactive iOS Dynamic Island */}
      <button
        type="button"
        onClick={() => openFocusSheet(hasActiveCountdown ? 'timer' : 'modes')}
        aria-label="Focus Live Activity"
        className="flex h-[32px] cursor-pointer items-center justify-center rounded-full bg-black px-3 shadow-lg transition-[transform,padding] duration-200 active:scale-95"
        style={{
          minWidth: showLiveIsland ? 148 : 96,
          boxShadow: '0 4px 14px rgba(0,0,0,0.45), inset 0 0 0 1px rgba(255,255,255,0.08)'
        }}
      >
        {showLiveIsland ? (
          <div className="flex w-full items-center justify-between gap-2.5">
            <span className="flex items-center gap-1.5">
              {activeProfile === 'mindfulness' ? (
                <Sparkles size={13} style={{ color: profile.accentHex }} />
              ) : (
                <Moon size={13} style={{ color: profile.accentHex, fill: profile.accentHex }} />
              )}
              <span className="max-w-[72px] truncate text-[11px] font-semibold text-white/95">
                {profile.shortLabel}
              </span>
            </span>

            {hasActiveCountdown ? (
              <span className="flex items-center gap-1.5">
                {!timer.isRunning && <Pause size={10} className="text-white/70" />}
                <span
                  className="tabular-nums-ios text-[12px] font-semibold"
                  style={{ color: profile.accentHex }}
                >
                  {formatTimerShort(timer.remainingSeconds)}
                </span>
                <svg className="h-3.5 w-3.5 -rotate-90" viewBox="0 0 16 16" aria-hidden="true">
                  <circle
                    cx="8"
                    cy="8"
                    r="6"
                    stroke="rgba(255,255,255,0.22)"
                    strokeWidth="2"
                    fill="none"
                  />
                  <circle
                    cx="8"
                    cy="8"
                    r="6"
                    stroke={profile.accentHex}
                    strokeWidth="2"
                    strokeLinecap="round"
                    fill="none"
                    strokeDasharray={37.7}
                    strokeDashoffset={37.7 * (1 - progress)}
                  />
                </svg>
              </span>
            ) : (
              <span
                className="text-[10px] font-medium"
                style={{ color: profile.accentHex }}
              >
                Active
              </span>
            )}
          </div>
        ) : (
          <span className="h-2.5 w-2.5 rounded-full bg-neutral-900 ring-1 ring-white/10" />
        )}
      </button>

      {/* Right: Signal, Wi-Fi, Battery (matches iOS 26 status bar) */}
      <button
        type="button"
        onClick={openLockScreen}
        aria-label="Open Notification Center"
        className="flex min-h-[36px] min-w-[72px] cursor-pointer items-center justify-end gap-1.5 text-white"
      >
        {/* Cellular bars */}
        <svg width="15" height="11" viewBox="0 0 15 11" fill="currentColor" aria-hidden="true">
          <rect x="0.5" y="7" width="2.4" height="3.5" rx="0.8" />
          <rect x="4.2" y="5" width="2.4" height="5.5" rx="0.8" />
          <rect x="7.9" y="2.8" width="2.4" height="7.7" rx="0.8" />
          <rect x="11.6" y="0.5" width="2.4" height="10" rx="0.8" opacity="0.4" />
        </svg>

        {/* Wi-Fi */}
        <svg width="14" height="11" viewBox="0 0 16 12" fill="none" aria-hidden="true">
          <path
            d="M1.5 4.2C5.2 0.8 10.8 0.8 14.5 4.2"
            stroke="currentColor"
            strokeWidth="1.7"
            strokeLinecap="round"
          />
          <path
            d="M4.2 7.1C6.4 5.1 9.6 5.1 11.8 7.1"
            stroke="currentColor"
            strokeWidth="1.7"
            strokeLinecap="round"
          />
          <circle cx="8" cy="10.2" r="1.35" fill="currentColor" />
        </svg>

        {/* iOS Battery pill */}
        <div className="flex items-center gap-0.5">
          <div className="relative flex h-[12px] w-[23px] items-center rounded-[3.5px] border border-white/60 p-[1.5px]">
            <div
              className="h-full rounded-[1.5px]"
              style={{
                width: `${Math.max(12, Math.min(100, batteryPercent))}%`,
                backgroundColor: isCharging
                  ? '#34D399'
                  : batteryPercent <= 20
                    ? '#FB7185'
                    : '#FBBF24'
              }}
            />
          </div>
          <div className="h-[4.5px] w-[1.8px] rounded-r-sm bg-white/60" />
        </div>
      </button>
    </header>
  );
});

IosStatusBar.displayName = 'IosStatusBar';
