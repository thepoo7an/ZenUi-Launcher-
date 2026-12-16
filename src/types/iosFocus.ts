export type FocusProfileId = 'deep_work' | 'mindfulness' | 'sleep' | 'personal' | 'off';

export type IosIconKey =
  | 'appstore'
  | 'youtube'
  | 'shazam'
  | 'settings'
  | 'contacts'
  | 'clock'
  | 'whatsapp'
  | 'notes'
  | 'calendar'
  | 'signal'
  | 'slack'
  | 'books'
  | 'dropbox'
  | 'maps'
  | 'music'
  | 'podcasts'
  | 'phone'
  | 'messages'
  | 'safari'
  | 'focus'
  | 'breathe';

export interface IosAppItem {
  id: string;
  label: string;
  iconKey: IosIconKey;
  category: 'focus' | 'productivity' | 'communication' | 'media' | 'utility';
  badgeCount?: number;
  inDock?: boolean;
  /** Apps that trigger a gentle 5s Mindful Pause when Focus mode is active */
  distractingInFocus?: boolean;
}

export interface FocusProfile {
  id: FocusProfileId;
  label: string;
  shortLabel: string;
  description: string;
  untilLabel: string;
  accentHex: string;
  ringSecondaryHex: string;
  defaultMinutes: number;
  silencedSummary: string;
}

export interface FocusStats {
  dateKey: string;
  focusedMinutesToday: number;
  completedSessionsToday: number;
  breatheMinutesToday: number;
}

export interface FocusTimerState {
  durationMinutes: number;
  remainingSeconds: number;
  isRunning: boolean;
  isCompleted: boolean;
}

export interface LockNotificationItem {
  id: string;
  appLabel: string;
  iconKey: IosIconKey;
  timeLabel: string;
  title: string;
  summary: string;
  count: number;
}

export type FocusSheetTab = 'timer' | 'breathe' | 'modes';
