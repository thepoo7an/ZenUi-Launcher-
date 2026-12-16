import React from 'react';
import { Lock, Moon, Pause, Play, RotateCcw, Search, Wind } from 'lucide-react';
import {
  FOCUS_DURATION_PRESETS,
  FOCUS_PROFILE_LIST,
  FOCUS_PROFILES,
  IOS_DOCK_APPS,
  IOS_MAIN_GRID_APPS,
  IOS_TOP_LEFT_APPS
} from '../data/iosApps';
import { useFocusActions, useFocusTimer } from '../state/FocusContext';
import { IosFocusWidget } from '../components/IosFocusWidget';
import { IosGlassIcon } from '../components/IosGlassIcon';

function formatTimerClock(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export const HomeScreen: React.FC = React.memo(() => {
  const { activeProfile, handleAppPress, openSpotlight } = useFocusActions();
  const focusActive = activeProfile !== 'off';

  return (
    <div className="mx-auto flex h-[calc(100dvh-48px)] w-full max-w-[1040px] flex-col justify-between px-4 pt-2 pb-4 sm:px-6 lg:grid lg:grid-cols-[400px_1fr] lg:items-center lg:gap-10">
      {/* Primary iPhone Home Grid (Matches iOS 26 Clear Liquid Glass Screenshot) */}
      <div className="mx-auto flex h-full w-full max-w-[400px] flex-col justify-between">
        <div className="space-y-3.5 sm:space-y-4">
          {/* Row 1-2: Top-left 2x2 Clear Icons + Top-right 2x2 Focus Rings Glass Widget */}
          <div className="grid grid-cols-4 gap-x-3 gap-y-3.5 sm:gap-x-4">
            <div className="col-span-2 row-span-2 grid grid-cols-2 gap-x-3 gap-y-3.5 sm:gap-x-4">
              {IOS_TOP_LEFT_APPS.map((app) => (
                <IosGlassIcon
                  key={app.id}
                  app={app}
                  silenced={focusActive && Boolean(app.distractingInFocus)}
                  onPress={handleAppPress}
                />
              ))}
            </div>

            <IosFocusWidget />
          </div>

          {/* Rows 3-5: 4-Column Clear Liquid Glass Icons */}
          <div className="grid grid-cols-4 gap-x-3 gap-y-3.5 sm:gap-x-4">
            {IOS_MAIN_GRID_APPS.map((app) => (
              <IosGlassIcon
                key={app.id}
                app={app}
                silenced={focusActive && Boolean(app.distractingInFocus)}
                onPress={handleAppPress}
              />
            ))}
          </div>
        </div>

        {/* Bottom Spotlight Search Pill + Floating Liquid Glass Dock */}
        <div className="flex flex-col items-center gap-3 pt-2">
          <button
            type="button"
            onClick={openSpotlight}
            className="ios-liquid-glass flex h-9 cursor-pointer items-center gap-1.5 rounded-full px-4 text-[13px] font-medium text-white/95 transition-transform active:scale-95"
          >
            <Search size={13} className="text-white/85" />
            <span>Search</span>
          </button>

          <nav
            aria-label="Dock"
            className="ios-liquid-glass grid w-full grid-cols-4 place-items-center rounded-[30px] px-3 py-2.5"
          >
            {IOS_DOCK_APPS.map((app) => (
              <IosGlassIcon
                key={app.id}
                app={app}
                silenced={focusActive && Boolean(app.distractingInFocus)}
                hideLabel
                onPress={handleAppPress}
              />
            ))}
          </nav>
        </div>
      </div>

      {/* Desktop Companion Focus Panel (shown only on lg+ viewports so desktop has full presence) */}
      <DesktopFocusCompanion />
    </div>
  );
});

HomeScreen.displayName = 'HomeScreen';

const DesktopFocusCompanion: React.FC = () => {
  const {
    activeProfile,
    stats,
    setFocusProfile,
    selectDuration,
    toggleTimerRunning,
    resetTimer,
    openFocusSheet,
    openLockScreen
  } = useFocusActions();
  const timer = useFocusTimer();

  const profile = FOCUS_PROFILES[activeProfile];

  return (
    <aside className="hidden lg:flex lg:flex-col lg:gap-4">
      <div className="ios-liquid-glass rounded-[32px] p-6 text-white">
        <div className="flex items-center justify-between">
          <div>
            <div className="flex items-center gap-2">
              <Moon size={16} style={{ color: profile.accentHex }} className="fill-current" />
              <span className="text-[13px] font-semibold tracking-wide text-white/80">
                iOS Focus Session
              </span>
            </div>
            <h1 className="mt-1 text-[28px] font-semibold tracking-tight">{profile.label}</h1>
            <p className="mt-0.5 text-[13.5px] text-white/75">{profile.description}</p>
          </div>

          <button
            type="button"
            onClick={openLockScreen}
            className="flex h-10 cursor-pointer items-center gap-2 rounded-full bg-white/15 px-4 text-[13px] font-semibold text-white transition-transform hover:bg-white/20 active:scale-95"
          >
            <Lock size={14} />
            <span>Lock Screen</span>
          </button>
        </div>

        <div className="mt-6 flex items-center justify-between gap-6 rounded-[24px] bg-black/20 p-5">
          <div>
            <div className="tabular-nums-ios text-[48px] leading-none font-light tracking-tight">
              {formatTimerClock(timer.remainingSeconds)}
            </div>
            <div className="mt-2 flex flex-wrap gap-1.5">
              {FOCUS_DURATION_PRESETS.map((min) => (
                <button
                  key={min}
                  type="button"
                  onClick={() => selectDuration(min)}
                  className={`h-8 cursor-pointer rounded-full px-3 text-[12px] font-semibold transition-colors ${
                    timer.durationMinutes === min
                      ? 'bg-white text-[#0b233d]'
                      : 'bg-white/12 text-white/80 hover:bg-white/18'
                  }`}
                >
                  {min}m
                </button>
              ))}
            </div>
          </div>

          <div className="flex items-center gap-2.5">
            <button
              type="button"
              onClick={toggleTimerRunning}
              className="flex h-12 cursor-pointer items-center gap-2 rounded-full bg-white px-6 text-[14px] font-semibold text-[#0b233d] transition-transform active:scale-95"
            >
              {timer.isRunning ? <Pause size={16} /> : <Play size={16} className="fill-current" />}
              <span>{timer.isRunning ? 'Pause' : 'Start Focus'}</span>
            </button>
            <button
              type="button"
              onClick={resetTimer}
              aria-label="Reset timer"
              className="flex h-12 w-12 cursor-pointer items-center justify-center rounded-full bg-white/15 text-white transition-transform active:scale-90"
            >
              <RotateCcw size={16} />
            </button>
          </div>
        </div>

        {/* Focus Profiles */}
        <div className="mt-5 grid grid-cols-5 gap-2">
          {FOCUS_PROFILE_LIST.map((item) => {
            const selected = item.id === activeProfile;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setFocusProfile(item.id)}
                className={`flex h-11 cursor-pointer items-center justify-center rounded-2xl text-[13px] font-semibold transition-colors ${
                  selected ? 'bg-white text-[#0b233d]' : 'bg-white/10 text-white/85 hover:bg-white/16'
                }`}
              >
                {item.shortLabel}
              </button>
            );
          })}
        </div>

        <div className="mt-5 flex items-center justify-between border-t border-white/15 pt-4 text-[13px] text-white/80">
          <div className="tabular-nums-ios flex items-center gap-4">
            <span>{stats.focusedMinutesToday} min focused</span>
            <span>·</span>
            <span>{stats.completedSessionsToday} sessions</span>
            <span>·</span>
            <span>{stats.breatheMinutesToday} min breathed</span>
          </div>

          <button
            type="button"
            onClick={() => openFocusSheet('breathe')}
            className="flex cursor-pointer items-center gap-1.5 rounded-full bg-white/14 px-3.5 py-1.5 text-[12.5px] font-semibold text-white hover:bg-white/22"
          >
            <Wind size={13} />
            <span>4-7-8 Breathe</span>
          </button>
        </div>
      </div>
    </aside>
  );
};
