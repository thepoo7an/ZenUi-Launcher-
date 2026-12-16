import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { FOCUS_PROFILES } from '../data/iosApps';
import {
  FocusProfileId,
  FocusSheetTab,
  FocusStats,
  FocusTimerState,
  IosAppItem
} from '../types/iosFocus';

const STORAGE_KEY = 'ios_focus_state_v1';

interface PersistedFocusData {
  activeProfile: FocusProfileId;
  durationMinutes: number;
  stats: FocusStats;
}

function getTodayKey(): string {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

function createEmptyStats(): FocusStats {
  return {
    dateKey: getTodayKey(),
    focusedMinutesToday: 25,
    completedSessionsToday: 1,
    breatheMinutesToday: 4
  };
}

function loadPersistedState(): PersistedFocusData {
  const today = getTodayKey();
  const fallback: PersistedFocusData = {
    activeProfile: 'deep_work',
    durationMinutes: 25,
    stats: createEmptyStats()
  };

  if (typeof window === 'undefined') return fallback;
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return fallback;
    const parsed = JSON.parse(raw) as Partial<PersistedFocusData>;
    const validProfile =
      parsed.activeProfile && parsed.activeProfile in FOCUS_PROFILES
        ? parsed.activeProfile
        : 'deep_work';
    const validDuration =
      typeof parsed.durationMinutes === 'number' && parsed.durationMinutes >= 5 && parsed.durationMinutes <= 90
        ? parsed.durationMinutes
        : 25;

    const stats =
      parsed.stats && parsed.stats.dateKey === today
        ? {
            dateKey: today,
            focusedMinutesToday: Math.max(0, Number(parsed.stats.focusedMinutesToday) || 0),
            completedSessionsToday: Math.max(0, Number(parsed.stats.completedSessionsToday) || 0),
            breatheMinutesToday: Math.max(0, Number(parsed.stats.breatheMinutesToday) || 0)
          }
        : createEmptyStats();

    return {
      activeProfile: validProfile,
      durationMinutes: validDuration,
      stats
    };
  } catch {
    return fallback;
  }
}

interface FocusActionsContextValue {
  activeProfile: FocusProfileId;
  stats: FocusStats;
  isFocusSheetOpen: boolean;
  focusSheetTab: FocusSheetTab;
  isLockScreenOpen: boolean;
  isSpotlightOpen: boolean;
  isTorchOn: boolean;
  mindfulGateApp: IosAppItem | null;
  activeAppPreview: IosAppItem | null;
  batteryPercent: number;
  isCharging: boolean;

  setFocusProfile: (id: FocusProfileId) => void;
  openFocusSheet: (tab?: FocusSheetTab) => void;
  closeFocusSheet: () => void;
  openLockScreen: () => void;
  unlockScreen: () => void;
  openSpotlight: () => void;
  closeSpotlight: () => void;
  toggleTorch: () => void;

  handleAppPress: (app: IosAppItem) => void;
  dismissMindfulGate: () => void;
  proceedPastMindfulGate: (app: IosAppItem) => void;
  dismissAppPreview: () => void;
  recordBreatheCycle: () => void;

  selectDuration: (minutes: number) => void;
  toggleTimerRunning: () => void;
  resetTimer: () => void;
}

const FocusActionsContext = createContext<FocusActionsContextValue | null>(null);
const FocusTimerContext = createContext<FocusTimerState | null>(null);

export const FocusProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [initial] = useState<PersistedFocusData>(() => loadPersistedState());

  const [activeProfile, setActiveProfileState] = useState<FocusProfileId>(initial.activeProfile);
  const [stats, setStats] = useState<FocusStats>(initial.stats);
  const [timer, setTimer] = useState<FocusTimerState>({
    durationMinutes: initial.durationMinutes,
    remainingSeconds: initial.durationMinutes * 60,
    isRunning: false,
    isCompleted: false
  });

  const [isFocusSheetOpen, setIsFocusSheetOpen] = useState(false);
  const [focusSheetTab, setFocusSheetTab] = useState<FocusSheetTab>('timer');
  const [isLockScreenOpen, setIsLockScreenOpen] = useState(false);
  const [isSpotlightOpen, setIsSpotlightOpen] = useState(false);
  const [isTorchOn, setIsTorchOn] = useState(false);
  const [mindfulGateApp, setMindfulGateApp] = useState<IosAppItem | null>(null);
  const [activeAppPreview, setActiveAppPreview] = useState<IosAppItem | null>(null);

  const [batteryPercent, setBatteryPercent] = useState(92);
  const [isCharging, setIsCharging] = useState(false);

  // Persist compact Focus state without thrashing
  useEffect(() => {
    try {
      const payload: PersistedFocusData = {
        activeProfile,
        durationMinutes: timer.durationMinutes,
        stats
      };
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
    } catch {
      // Ignore private-browsing storage limits
    }
  }, [activeProfile, timer.durationMinutes, stats]);

  // Event-driven battery monitor (zero polling)
  useEffect(() => {
    interface BatteryLike extends EventTarget {
      level: number;
      charging: boolean;
    }
    const nav = navigator as Navigator & { getBattery?: () => Promise<BatteryLike> };
    if (!nav.getBattery) return;

    let batteryRef: BatteryLike | null = null;
    let active = true;

    const syncBattery = () => {
      if (!active || !batteryRef) return;
      setBatteryPercent(Math.round(batteryRef.level * 100));
      setIsCharging(batteryRef.charging);
    };

    nav
      .getBattery()
      .then((b) => {
        if (!active) return;
        batteryRef = b;
        syncBattery();
        b.addEventListener('levelchange', syncBattery);
        b.addEventListener('chargingchange', syncBattery);
      })
      .catch(() => {});

    return () => {
      active = false;
      if (batteryRef) {
        batteryRef.removeEventListener('levelchange', syncBattery);
        batteryRef.removeEventListener('chargingchange', syncBattery);
      }
    };
  }, []);

  // Isolated 1-second timer tick ONLY when timer is running
  useEffect(() => {
    if (!timer.isRunning) return;
    const id = window.setInterval(() => {
      setTimer((prev) => {
        if (!prev.isRunning) return prev;
        if (prev.remainingSeconds <= 1) {
          setStats((s) => ({
            dateKey: getTodayKey(),
            focusedMinutesToday: s.focusedMinutesToday + prev.durationMinutes,
            completedSessionsToday: s.completedSessionsToday + 1,
            breatheMinutesToday: s.breatheMinutesToday
          }));
          return {
            ...prev,
            remainingSeconds: 0,
            isRunning: false,
            isCompleted: true
          };
        }
        return {
          ...prev,
          remainingSeconds: prev.remainingSeconds - 1
        };
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [timer.isRunning]);

  const setFocusProfile = useCallback((id: FocusProfileId) => {
    setActiveProfileState(id);
    if (id !== 'off') {
      const defaultMin = FOCUS_PROFILES[id].defaultMinutes;
      setTimer((prev) =>
        prev.isRunning
          ? prev
          : {
              durationMinutes: defaultMin,
              remainingSeconds: defaultMin * 60,
              isRunning: false,
              isCompleted: false
            }
      );
    }
  }, []);

  const openFocusSheet = useCallback((tab: FocusSheetTab = 'timer') => {
    setFocusSheetTab(tab);
    setIsSpotlightOpen(false);
    setIsFocusSheetOpen(true);
  }, []);

  const closeFocusSheet = useCallback(() => setIsFocusSheetOpen(false), []);
  const openLockScreen = useCallback(() => {
    setIsFocusSheetOpen(false);
    setIsSpotlightOpen(false);
    setIsLockScreenOpen(true);
  }, []);
  const unlockScreen = useCallback(() => setIsLockScreenOpen(false), []);
  const openSpotlight = useCallback(() => setIsSpotlightOpen(true), []);
  const closeSpotlight = useCallback(() => setIsSpotlightOpen(false), []);
  const toggleTorch = useCallback(() => setIsTorchOn((v) => !v), []);

  const handleAppPress = useCallback(
    (app: IosAppItem) => {
      setIsSpotlightOpen(false);
      if (app.iconKey === 'focus') {
        openFocusSheet('timer');
        return;
      }
      if (app.iconKey === 'breathe') {
        openFocusSheet('breathe');
        return;
      }
      if (activeProfile !== 'off' && app.distractingInFocus) {
        setMindfulGateApp(app);
        return;
      }
      setActiveAppPreview(app);
    },
    [activeProfile, openFocusSheet]
  );

  const dismissMindfulGate = useCallback(() => setMindfulGateApp(null), []);
  const proceedPastMindfulGate = useCallback((app: IosAppItem) => {
    setMindfulGateApp(null);
    setActiveAppPreview(app);
  }, []);
  const dismissAppPreview = useCallback(() => setActiveAppPreview(null), []);

  const recordBreatheCycle = useCallback(() => {
    setStats((s) => ({
      dateKey: getTodayKey(),
      focusedMinutesToday: s.focusedMinutesToday,
      completedSessionsToday: s.completedSessionsToday,
      breatheMinutesToday: s.breatheMinutesToday + 1
    }));
  }, []);

  const selectDuration = useCallback((minutes: number) => {
    setTimer({
      durationMinutes: minutes,
      remainingSeconds: minutes * 60,
      isRunning: false,
      isCompleted: false
    });
  }, []);

  const toggleTimerRunning = useCallback(() => {
    setTimer((prev) => {
      if (prev.isCompleted || prev.remainingSeconds <= 0) {
        return {
          ...prev,
          remainingSeconds: prev.durationMinutes * 60,
          isRunning: true,
          isCompleted: false
        };
      }
      return {
        ...prev,
        isRunning: !prev.isRunning,
        isCompleted: false
      };
    });
  }, []);

  const resetTimer = useCallback(() => {
    setTimer((prev) => ({
      ...prev,
      remainingSeconds: prev.durationMinutes * 60,
      isRunning: false,
      isCompleted: false
    }));
  }, []);

  const actionsValue = useMemo<FocusActionsContextValue>(
    () => ({
      activeProfile,
      stats,
      isFocusSheetOpen,
      focusSheetTab,
      isLockScreenOpen,
      isSpotlightOpen,
      isTorchOn,
      mindfulGateApp,
      activeAppPreview,
      batteryPercent,
      isCharging,
      setFocusProfile,
      openFocusSheet,
      closeFocusSheet,
      openLockScreen,
      unlockScreen,
      openSpotlight,
      closeSpotlight,
      toggleTorch,
      handleAppPress,
      dismissMindfulGate,
      proceedPastMindfulGate,
      dismissAppPreview,
      recordBreatheCycle,
      selectDuration,
      toggleTimerRunning,
      resetTimer
    }),
    [
      activeProfile,
      stats,
      isFocusSheetOpen,
      focusSheetTab,
      isLockScreenOpen,
      isSpotlightOpen,
      isTorchOn,
      mindfulGateApp,
      activeAppPreview,
      batteryPercent,
      isCharging,
      setFocusProfile,
      openFocusSheet,
      closeFocusSheet,
      openLockScreen,
      unlockScreen,
      openSpotlight,
      closeSpotlight,
      toggleTorch,
      handleAppPress,
      dismissMindfulGate,
      proceedPastMindfulGate,
      dismissAppPreview,
      recordBreatheCycle,
      selectDuration,
      toggleTimerRunning,
      resetTimer
    ]
  );

  return (
    <FocusActionsContext.Provider value={actionsValue}>
      <FocusTimerContext.Provider value={timer}>{children}</FocusTimerContext.Provider>
    </FocusActionsContext.Provider>
  );
};

// eslint-disable-next-line react-refresh/only-export-components
export function useFocusActions(): FocusActionsContextValue {
  const ctx = useContext(FocusActionsContext);
  if (!ctx) throw new Error('useFocusActions must be used inside FocusProvider');
  return ctx;
}

// eslint-disable-next-line react-refresh/only-export-components
export function useFocusTimer(): FocusTimerState {
  const ctx = useContext(FocusTimerContext);
  if (!ctx) throw new Error('useFocusTimer must be used inside FocusProvider');
  return ctx;
}
