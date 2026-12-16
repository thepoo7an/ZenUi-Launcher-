import React, { useEffect, useState } from 'react';
import { Check, Moon, Pause, Play, RotateCcw, Sparkles, Wind, X } from 'lucide-react';
import { FOCUS_DURATION_PRESETS, FOCUS_PROFILE_LIST, FOCUS_PROFILES } from '../data/iosApps';
import { useFocusActions, useFocusTimer } from '../state/FocusContext';
import { FocusSheetTab } from '../types/iosFocus';

const BREATHE_STEPS = [
  { phase: 'INHALE' as const, label: 'Breathe In', seconds: 4 },
  { phase: 'HOLD' as const, label: 'Hold', seconds: 7 },
  { phase: 'EXHALE' as const, label: 'Breathe Out', seconds: 8 }
];

function formatTime(totalSeconds: number): string {
  const m = Math.floor(totalSeconds / 60);
  const s = totalSeconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export const IosFocusSheet: React.FC = () => {
  const { isFocusSheetOpen, closeFocusSheet } = useFocusActions();
  if (!isFocusSheetOpen) return null;
  return <IosFocusSheetInner onClose={closeFocusSheet} />;
};

const IosFocusSheetInner: React.FC<{ onClose: () => void }> = ({ onClose }) => {
  const {
    activeProfile,
    focusSheetTab,
    stats,
    setFocusProfile,
    selectDuration,
    toggleTimerRunning,
    resetTimer,
    recordBreatheCycle
  } = useFocusActions();
  const timer = useFocusTimer();
  const [tab, setTab] = useState<FocusSheetTab>(focusSheetTab);

  const profile = FOCUS_PROFILES[activeProfile];
  const totalSeconds = Math.max(1, timer.durationMinutes * 60);
  const progress = Math.max(0, Math.min(1, timer.remainingSeconds / totalSeconds));
  const ringCircumference = 2 * Math.PI * 86;

  return (
    <div
      className="fixed inset-0 z-40 flex items-end justify-center bg-black/45 p-3 sm:items-center sm:p-6"
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label="iOS Focus"
        onClick={(e) => e.stopPropagation()}
        className="animate-ios-sheet ios-liquid-glass-dark w-full max-w-[410px] rounded-[34px] p-5 text-white"
      >
        {/* iOS grab handle */}
        <div className="mx-auto mb-3 h-1 w-10 rounded-full bg-white/25 sm:hidden" />

        {/* Header */}
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <span
              className="flex h-9 w-9 items-center justify-center rounded-full bg-white/12"
              style={{ color: profile.accentHex }}
            >
              {activeProfile === 'mindfulness' ? (
                <Sparkles size={17} />
              ) : (
                <Moon size={17} className="fill-current" />
              )}
            </span>
            <div>
              <h2 className="text-[16px] font-semibold leading-tight">{profile.label}</h2>
              <p className="text-[12px] text-white/65">{profile.untilLabel}</p>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="Close Focus"
            className="flex h-9 w-9 cursor-pointer items-center justify-center rounded-full bg-white/12 text-white/85 transition-transform active:scale-90"
          >
            <X size={17} />
          </button>
        </div>

        {/* iOS Segmented Control */}
        <div className="mt-4 grid grid-cols-3 rounded-full bg-white/10 p-1">
          {(
            [
              { id: 'timer', label: 'Timer' },
              { id: 'breathe', label: 'Breathe' },
              { id: 'modes', label: 'Focus Mode' }
            ] as const
          ).map((item) => {
            const active = tab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setTab(item.id)}
                className={`h-9 cursor-pointer rounded-full text-[13px] font-semibold transition-colors ${
                  active ? 'bg-white text-[#0b233d] shadow-sm' : 'text-white/75'
                }`}
              >
                {item.label}
              </button>
            );
          })}
        </div>

        {/* Content */}
        <div className="mt-5">
          {tab === 'timer' && (
            <div className="flex flex-col items-center">
              {/* Circular iOS Countdown Ring */}
              <div className="relative flex h-[200px] w-[200px] items-center justify-center">
                <svg className="h-full w-full -rotate-90" viewBox="0 0 200 200" aria-hidden="true">
                  <circle
                    cx="100"
                    cy="100"
                    r="86"
                    stroke="rgba(255,255,255,0.14)"
                    strokeWidth="9"
                    fill="none"
                  />
                  <circle
                    cx="100"
                    cy="100"
                    r="86"
                    stroke={profile.accentHex}
                    strokeWidth="9"
                    strokeLinecap="round"
                    fill="none"
                    strokeDasharray={ringCircumference}
                    strokeDashoffset={ringCircumference * (1 - progress)}
                  />
                </svg>
                <div className="absolute flex flex-col items-center text-center">
                  <span className="tabular-nums-ios text-[44px] font-light tracking-tight">
                    {formatTime(timer.remainingSeconds)}
                  </span>
                  <span className="text-[12px] font-medium text-white/65">
                    {timer.isCompleted
                      ? 'Session Complete'
                      : timer.isRunning
                        ? `${profile.label} Active`
                        : `${stats.focusedMinutesToday} min focused today`}
                  </span>
                </div>
              </div>

              {/* Duration Presets */}
              <div className="mt-4 flex w-full justify-between gap-1.5">
                {FOCUS_DURATION_PRESETS.map((min) => {
                  const selected = timer.durationMinutes === min;
                  return (
                    <button
                      key={min}
                      type="button"
                      onClick={() => selectDuration(min)}
                      className={`h-9 flex-1 cursor-pointer rounded-full text-[12.5px] font-semibold transition-colors ${
                        selected
                          ? 'bg-white text-[#0b233d]'
                          : 'bg-white/10 text-white/80 hover:bg-white/16'
                      }`}
                    >
                      {min}m
                    </button>
                  );
                })}
              </div>

              {/* Action Controls */}
              <div className="mt-5 flex w-full items-center gap-3">
                <button
                  type="button"
                  onClick={toggleTimerRunning}
                  className="flex h-12 flex-1 cursor-pointer items-center justify-center gap-2 rounded-full bg-white text-[15px] font-semibold text-[#0b233d] transition-transform active:scale-[0.97]"
                >
                  {timer.isRunning ? <Pause size={17} /> : <Play size={17} className="fill-current" />}
                  <span>
                    {timer.isCompleted ? 'Start Again' : timer.isRunning ? 'Pause' : 'Start Focus'}
                  </span>
                </button>

                <button
                  type="button"
                  onClick={resetTimer}
                  aria-label="Reset Focus timer"
                  className="flex h-12 w-12 cursor-pointer items-center justify-center rounded-full bg-white/12 text-white transition-transform active:scale-90"
                >
                  <RotateCcw size={17} />
                </button>
              </div>
            </div>
          )}

          {tab === 'breathe' && (
            <IosBreatheSection accentHex={profile.accentHex} onCompleteCycle={recordBreatheCycle} />
          )}

          {tab === 'modes' && (
            <div className="space-y-2">
              {FOCUS_PROFILE_LIST.map((item) => {
                const selected = item.id === activeProfile;
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => setFocusProfile(item.id)}
                    className={`flex w-full cursor-pointer items-center gap-3 rounded-2xl px-3.5 py-3 text-left transition-colors ${
                      selected ? 'bg-white/20' : 'bg-white/8 hover:bg-white/12'
                    }`}
                  >
                    <span
                      className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-white/12"
                      style={{ color: item.accentHex }}
                    >
                      {item.id === 'mindfulness' ? (
                        <Wind size={16} />
                      ) : (
                        <Moon size={16} className={item.id === 'off' ? '' : 'fill-current'} />
                      )}
                    </span>
                    <div className="min-w-0 flex-1">
                      <div className="text-[14px] font-semibold text-white">{item.label}</div>
                      <div className="truncate text-[12px] text-white/65">{item.description}</div>
                    </div>
                    {selected && <Check size={17} style={{ color: item.accentHex }} />}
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

const IosBreatheSection: React.FC<{ accentHex: string; onCompleteCycle: () => void }> = ({
  accentHex,
  onCompleteCycle
}) => {
  const [active, setActive] = useState(false);
  const [step, setStep] = useState({ idx: 0, remaining: BREATHE_STEPS[0].seconds });

  useEffect(() => {
    if (!active) return;
    const id = window.setInterval(() => {
      setStep((prev) => {
        if (prev.remaining > 1) {
          return { ...prev, remaining: prev.remaining - 1 };
        }
        const nextIdx = (prev.idx + 1) % BREATHE_STEPS.length;
        if (nextIdx === 0) onCompleteCycle();
        return { idx: nextIdx, remaining: BREATHE_STEPS[nextIdx].seconds };
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [active, onCompleteCycle]);

  const current = BREATHE_STEPS[step.idx];
  const scale = !active
    ? 0.62
    : current.phase === 'INHALE' || current.phase === 'HOLD'
      ? 1.0
      : 0.56;
  const durationMs = !active
    ? 400
    : current.phase === 'INHALE'
      ? 4000
      : current.phase === 'HOLD'
        ? 300
        : 8000;

  return (
    <div className="flex flex-col items-center">
      <div className="relative my-2 flex h-[200px] w-[200px] items-center justify-center">
        <div
          className="absolute inset-2 rounded-full"
          style={{
            backgroundColor: `${accentHex}24`,
            transform: `scale(${scale}) translateZ(0)`,
            transition: `transform ${durationMs}ms ease-in-out`,
            willChange: 'transform'
          }}
        />
        <div
          className="absolute inset-8 rounded-full"
          style={{
            backgroundColor: `${accentHex}38`,
            border: `2px solid ${accentHex}aa`,
            transform: `scale(${scale}) translateZ(0)`,
            transition: `transform ${durationMs}ms ease-in-out`,
            willChange: 'transform'
          }}
        />
        <div className="relative text-center">
          <div className="text-[20px] font-semibold">
            {active ? current.label : '4 · 7 · 8'}
          </div>
          <div className="tabular-nums-ios mt-0.5 text-[13px] font-medium text-white/75">
            {active ? `${step.remaining}s` : 'Calm Breathing'}
          </div>
        </div>
      </div>

      <button
        type="button"
        onClick={() => {
          setStep({ idx: 0, remaining: BREATHE_STEPS[0].seconds });
          setActive((v) => !v);
        }}
        className="mt-4 flex h-12 w-full cursor-pointer items-center justify-center rounded-full bg-white text-[15px] font-semibold text-[#0b233d] transition-transform active:scale-[0.97]"
      >
        {active ? 'Stop Breathing' : 'Begin Breathing'}
      </button>
    </div>
  );
};
