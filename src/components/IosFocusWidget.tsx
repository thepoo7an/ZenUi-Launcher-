import React from 'react';
import { Moon } from 'lucide-react';
import { FOCUS_PROFILES } from '../data/iosApps';
import { useFocusActions, useFocusTimer } from '../state/FocusContext';

function formatRemaining(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export const IosFocusWidget: React.FC = React.memo(() => {
  const { activeProfile, stats, openFocusSheet } = useFocusActions();
  const timer = useFocusTimer();

  const profile = FOCUS_PROFILES[activeProfile];
  const minProgress = Math.min(1, stats.focusedMinutesToday / 45);
  const sessProgress = Math.min(1, stats.completedSessionsToday / 4);
  const breatheProgress = Math.min(1, stats.breatheMinutesToday / 10);

  const ringCirc1 = 2 * Math.PI * 22;
  const ringCirc2 = 2 * Math.PI * 16;
  const ringCirc3 = 2 * Math.PI * 10;

  return (
    <div className="col-span-2 row-span-2 flex flex-col items-center">
      <button
        type="button"
        onClick={() => openFocusSheet('timer')}
        aria-label="Open iOS Focus Widget"
        className="ios-liquid-glass flex h-[148px] w-full cursor-pointer flex-col justify-between rounded-[26px] p-4 text-left transition-transform duration-150 active:scale-[0.97] sm:h-[156px]"
      >
        <div className="flex items-start justify-between">
          {/* Concentric iOS Focus Rings matching Fitness 2x2 Clear Glass Widget */}
          <svg className="h-[52px] w-[52px] -rotate-90" viewBox="0 0 56 56" aria-hidden="true">
            <circle cx="28" cy="28" r="22" stroke="rgba(255,255,255,0.20)" strokeWidth="4.4" fill="none" />
            <circle
              cx="28"
              cy="28"
              r="22"
              stroke="rgba(255,255,255,0.95)"
              strokeWidth="4.4"
              strokeLinecap="round"
              fill="none"
              strokeDasharray={ringCirc1}
              strokeDashoffset={ringCirc1 * (1 - minProgress)}
            />

            <circle cx="28" cy="28" r="16" stroke="rgba(255,255,255,0.18)" strokeWidth="4.2" fill="none" />
            <circle
              cx="28"
              cy="28"
              r="16"
              stroke={profile.accentHex}
              strokeWidth="4.2"
              strokeLinecap="round"
              fill="none"
              strokeDasharray={ringCirc2}
              strokeDashoffset={ringCirc2 * (1 - sessProgress)}
            />

            <circle cx="28" cy="28" r="10" stroke="rgba(255,255,255,0.16)" strokeWidth="4" fill="none" />
            <circle
              cx="28"
              cy="28"
              r="10"
              stroke={profile.ringSecondaryHex}
              strokeWidth="4"
              strokeLinecap="round"
              fill="none"
              strokeDasharray={ringCirc3}
              strokeDashoffset={ringCirc3 * (1 - breatheProgress)}
            />
          </svg>

          <span className="flex items-center gap-1 rounded-full bg-white/15 px-2.5 py-1 text-[10.5px] font-semibold text-white/95">
            <Moon size={10} className="fill-current" style={{ color: profile.accentHex }} />
            <span>{profile.shortLabel}</span>
          </span>
        </div>

        {/* Crisp Tabular Readouts matching screenshot */}
        <div className="space-y-0.5 leading-tight text-white">
          <div className="tabular-nums-ios flex items-baseline gap-1">
            <span className="text-[17px] font-bold">
              {timer.isRunning
                ? formatRemaining(timer.remainingSeconds)
                : `${stats.focusedMinutesToday}/45`}
            </span>
            <span className="text-[11px] font-semibold tracking-wide text-white/80">
              {timer.isRunning ? 'LEFT' : 'MIN'}
            </span>
          </div>

          <div className="tabular-nums-ios flex items-baseline gap-1">
            <span className="text-[16px] font-bold">{stats.completedSessionsToday}/4</span>
            <span className="text-[11px] font-semibold tracking-wide text-white/80">SESS</span>
          </div>

          <div className="tabular-nums-ios flex items-baseline gap-1">
            <span className="text-[15px] font-bold">{stats.breatheMinutesToday}/10</span>
            <span className="text-[11px] font-semibold tracking-wide text-white/80">BREATHE</span>
          </div>
        </div>
      </button>

      <span
        className="mt-1.5 text-[11.5px] font-medium tracking-tight text-white/95"
        style={{ textShadow: '0 1px 4px rgba(0,0,0,0.45)' }}
      >
        Focus
      </span>
    </div>
  );
});

IosFocusWidget.displayName = 'IosFocusWidget';
