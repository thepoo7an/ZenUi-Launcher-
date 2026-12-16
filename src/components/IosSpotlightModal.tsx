import React, { useMemo, useState } from 'react';
import { Calculator, Moon, Search, Wind, X } from 'lucide-react';
import { ALL_IOS_APPS, FOCUS_PROFILES } from '../data/iosApps';
import { useFocusActions } from '../state/FocusContext';
import { IosGlassIcon } from './IosGlassIcon';

function evaluateSimpleMath(raw: string): string | null {
  const expr = raw.trim().replace(/×/g, '*').replace(/÷/g, '/');
  if (!/^[0-9+\-*/().\s]{3,}$/.test(expr) || !/[+\-*/]/.test(expr)) return null;
  try {
    const fn = new Function(`"use strict"; return (${expr});`) as () => unknown;
    const value = fn();
    if (typeof value !== 'number' || !Number.isFinite(value)) return null;
    return Number.isInteger(value) ? String(value) : String(Number(value.toFixed(4)));
  } catch {
    return null;
  }
}

export const IosSpotlightModal: React.FC = () => {
  const { isSpotlightOpen, closeSpotlight } = useFocusActions();
  if (!isSpotlightOpen) return null;
  return <IosSpotlightInner onClose={closeSpotlight} />;
};

const IosSpotlightInner: React.FC<{ onClose: () => void }> = ({ onClose }) => {
  const { activeProfile, handleAppPress, openFocusSheet, setFocusProfile } = useFocusActions();
  const [query, setQuery] = useState('');

  const mathResult = useMemo(() => evaluateSimpleMath(query), [query]);

  const filteredApps = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return ALL_IOS_APPS.slice(0, 8);
    return ALL_IOS_APPS.filter(
      (a) => a.label.toLowerCase().includes(q) || a.category.toLowerCase().includes(q)
    );
  }, [query]);

  return (
    <div
      className="fixed inset-0 z-40 flex flex-col items-center bg-black/50 px-4 pt-16 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label="iOS Spotlight Search"
        onClick={(e) => e.stopPropagation()}
        className="animate-ios-pop ios-liquid-glass-dark w-full max-w-[400px] rounded-[28px] p-4 text-white"
      >
        <div className="flex items-center gap-2.5 rounded-2xl bg-white/12 px-3.5 py-2.5">
          <Search size={17} className="shrink-0 text-white/70" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search apps or quick math"
            autoFocus
            className="w-full bg-transparent text-[15px] text-white placeholder-white/50 outline-none"
          />
          {query && (
            <button
              type="button"
              onClick={() => setQuery('')}
              aria-label="Clear search"
              className="flex h-6 w-6 cursor-pointer items-center justify-center rounded-full bg-white/20 text-white"
            >
              <X size={13} />
            </button>
          )}
        </div>

        {mathResult !== null && (
          <div className="mt-3 flex items-center justify-between rounded-2xl bg-white/12 px-4 py-3">
            <div className="flex items-center gap-2.5 text-white/80">
              <Calculator size={17} />
              <span className="text-[13px]">{query.trim()}</span>
            </div>
            <span className="tabular-nums-ios text-[20px] font-semibold text-white">
              = {mathResult}
            </span>
          </div>
        )}

        {/* Quick Focus Actions */}
        <div className="mt-3 flex gap-2">
          <button
            type="button"
            onClick={() => openFocusSheet('timer')}
            className="flex flex-1 cursor-pointer items-center justify-center gap-1.5 rounded-xl bg-white/12 py-2.5 text-[12.5px] font-semibold text-white"
          >
            <Moon size={14} style={{ color: FOCUS_PROFILES[activeProfile].accentHex }} />
            <span>Focus Timer</span>
          </button>
          <button
            type="button"
            onClick={() => openFocusSheet('breathe')}
            className="flex flex-1 cursor-pointer items-center justify-center gap-1.5 rounded-xl bg-white/12 py-2.5 text-[12.5px] font-semibold text-white"
          >
            <Wind size={14} />
            <span>4-7-8 Breathe</span>
          </button>
          <button
            type="button"
            onClick={() => {
              setFocusProfile(activeProfile === 'off' ? 'deep_work' : 'off');
              onClose();
            }}
            className="flex cursor-pointer items-center justify-center rounded-xl bg-white/12 px-3 py-2.5 text-[12.5px] font-semibold text-white"
          >
            {activeProfile === 'off' ? 'Enable Focus' : 'Focus Off'}
          </button>
        </div>

        {/* App Results */}
        <div className="mt-4 grid grid-cols-4 gap-3">
          {filteredApps.map((app) => (
            <IosGlassIcon
              key={app.id}
              app={app}
              silenced={activeProfile !== 'off' && Boolean(app.distractingInFocus)}
              onPress={handleAppPress}
            />
          ))}
        </div>

        {filteredApps.length === 0 && mathResult === null && (
          <p className="py-6 text-center text-[13px] text-white/60">No matching apps</p>
        )}
      </div>
    </div>
  );
};
