import React, { useEffect, useState } from 'react';
import { Moon, X } from 'lucide-react';
import { FOCUS_PROFILES } from '../data/iosApps';
import { useFocusActions } from '../state/FocusContext';
import { IosGlassIcon } from './IosGlassIcon';

export const IosMindfulPause: React.FC = () => {
  const { mindfulGateApp } = useFocusActions();
  if (!mindfulGateApp) return null;
  return <IosMindfulPauseInner key={mindfulGateApp.id} />;
};

const IosMindfulPauseInner: React.FC = () => {
  const { mindfulGateApp, activeProfile, dismissMindfulGate, proceedPastMindfulGate } =
    useFocusActions();
  const [secondsLeft, setSecondsLeft] = useState(5);

  useEffect(() => {
    const id = window.setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          window.clearInterval(id);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, []);

  if (!mindfulGateApp) return null;
  const profile = FOCUS_PROFILES[activeProfile];

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label={`Mindful pause for ${mindfulGateApp.label}`}
      className="animate-ios-pop fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-5 backdrop-blur-md"
    >
      <div className="ios-liquid-glass-dark w-full max-w-[360px] rounded-[32px] p-6 text-center text-white">
        <span
          className="inline-flex items-center gap-1.5 rounded-full bg-white/12 px-3 py-1 text-[11px] font-semibold"
          style={{ color: profile.accentHex }}
        >
          <Moon size={12} className="fill-current" />
          <span>{profile.label} Active</span>
        </span>

        <h2 className="mt-4 text-[21px] leading-snug font-semibold">
          Take a breath before opening {mindfulGateApp.label}
        </h2>

        <div className="relative mx-auto my-6 flex h-28 w-28 items-center justify-center">
          <div
            className="absolute inset-0 rounded-full transition-transform duration-1000"
            style={{
              backgroundColor: `${profile.accentHex}24`,
              border: `2px solid ${profile.accentHex}88`,
              transform: secondsLeft >= 3 ? 'scale(1)' : 'scale(0.84)'
            }}
          />
          <span
            className="tabular-nums-ios relative text-[38px] font-light"
            style={{ color: profile.accentHex }}
          >
            {secondsLeft > 0 ? secondsLeft : '✓'}
          </span>
        </div>

        <button
          type="button"
          onClick={dismissMindfulGate}
          className="flex h-12 w-full cursor-pointer items-center justify-center rounded-full bg-white text-[15px] font-semibold text-[#0b233d] transition-transform active:scale-[0.97]"
        >
          Stay in {profile.label}
        </button>

        <button
          type="button"
          disabled={secondsLeft > 0}
          onClick={() => proceedPastMindfulGate(mindfulGateApp)}
          className="mt-2.5 flex h-11 w-full cursor-pointer items-center justify-center rounded-full bg-white/10 text-[14px] font-medium text-white/90 transition-opacity disabled:cursor-not-allowed disabled:opacity-45"
        >
          {secondsLeft > 0 ? `Wait ${secondsLeft}s` : `Open ${mindfulGateApp.label}`}
        </button>
      </div>
    </div>
  );
};

export const IosAppPreviewModal: React.FC = () => {
  const { activeAppPreview, dismissAppPreview } = useFocusActions();
  if (!activeAppPreview) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/55 p-5 backdrop-blur-sm"
      onClick={dismissAppPreview}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label={activeAppPreview.label}
        onClick={(e) => e.stopPropagation()}
        className="animate-ios-pop ios-liquid-glass-dark w-full max-w-[340px] rounded-[30px] p-6 text-center text-white"
      >
        <div className="flex justify-end">
          <button
            type="button"
            onClick={dismissAppPreview}
            aria-label="Close"
            className="flex h-8 w-8 cursor-pointer items-center justify-center rounded-full bg-white/12 text-white/80"
          >
            <X size={15} />
          </button>
        </div>

        <div className="-mt-2 flex justify-center">
          <IosGlassIcon
            app={activeAppPreview}
            silenced={false}
            hideLabel
            onPress={() => {}}
          />
        </div>

        <h3 className="mt-3 text-[19px] font-semibold">{activeAppPreview.label}</h3>
        <p className="mt-1.5 text-[13px] leading-relaxed text-white/70">
          {activeAppPreview.label} stays distraction-free inside iOS Focus mode. Native device apps are represented here as lightweight previews.
        </p>

        <button
          type="button"
          onClick={dismissAppPreview}
          className="mt-5 flex h-11 w-full cursor-pointer items-center justify-center rounded-full bg-white text-[14px] font-semibold text-[#0b233d] transition-transform active:scale-[0.97]"
        >
          Return Home
        </button>
      </div>
    </div>
  );
};
