import { FocusProfile, IosAppItem, LockNotificationItem } from '../types/iosFocus';

export const FOCUS_PROFILES: Record<FocusProfile['id'], FocusProfile> = {
  deep_work: {
    id: 'deep_work',
    label: 'Deep Work',
    shortLabel: 'Work',
    description: 'Silences social & media apps for uninterrupted flow.',
    untilLabel: 'Until session ends',
    accentHex: '#38BDF8',
    ringSecondaryHex: '#60A5FA',
    defaultMinutes: 25,
    silencedSummary: 'Messages, YouTube & Slack silenced'
  },
  mindfulness: {
    id: 'mindfulness',
    label: 'Mindfulness',
    shortLabel: 'Mindful',
    description: 'Gentle breathing cadence and pause before distractions.',
    untilLabel: '15 min calm window',
    accentHex: '#34D399',
    ringSecondaryHex: '#2DD4BF',
    defaultMinutes: 15,
    silencedSummary: 'All alerts muted for mindful breathing'
  },
  sleep: {
    id: 'sleep',
    label: 'Sleep',
    shortLabel: 'Sleep',
    description: 'Dims distracting notifications and prepares rest.',
    untilLabel: 'Until 7:00 AM',
    accentHex: '#818CF8',
    ringSecondaryHex: '#A78BFA',
    defaultMinutes: 45,
    silencedSummary: 'Only urgent calls & alarms allowed'
  },
  personal: {
    id: 'personal',
    label: 'Personal',
    shortLabel: 'Personal',
    description: 'Quiet evening boundary without work interruptions.',
    untilLabel: 'For 1 hour',
    accentHex: '#FBBF24',
    ringSecondaryHex: '#FB923C',
    defaultMinutes: 30,
    silencedSummary: 'Work threads & Slack paused'
  },
  off: {
    id: 'off',
    label: 'Focus Off',
    shortLabel: 'Off',
    description: 'All apps open immediately with no mindful pause.',
    untilLabel: 'Tap to enable Focus',
    accentHex: '#94A3B8',
    ringSecondaryHex: '#CBD5E1',
    defaultMinutes: 25,
    silencedSummary: 'All notifications active'
  }
};

export const FOCUS_PROFILE_LIST: FocusProfile[] = [
  FOCUS_PROFILES.deep_work,
  FOCUS_PROFILES.mindfulness,
  FOCUS_PROFILES.sleep,
  FOCUS_PROFILES.personal,
  FOCUS_PROFILES.off
];

export const FOCUS_DURATION_PRESETS = [5, 15, 25, 45, 60] as const;

/**
 * Top-left 4 icons sit alongside the 2x2 Focus Rings widget (matching iOS 26 Clear Home Screen),
 * followed by 3 rows of 4 icons, plus the 4-icon Liquid Glass Dock.
 */
export const IOS_TOP_LEFT_APPS: IosAppItem[] = [
  { id: 'focus', label: 'Focus', iconKey: 'focus', category: 'focus' },
  { id: 'breathe', label: 'Breathe', iconKey: 'breathe', category: 'focus' },
  { id: 'clock', label: 'Clock', iconKey: 'clock', category: 'utility' },
  { id: 'notes', label: 'Notes', iconKey: 'notes', category: 'productivity' }
];

export const IOS_MAIN_GRID_APPS: IosAppItem[] = [
  { id: 'calendar', label: 'Calendar', iconKey: 'calendar', category: 'productivity' },
  { id: 'contacts', label: 'Contacts', iconKey: 'contacts', category: 'communication' },
  { id: 'whatsapp', label: 'WhatsApp', iconKey: 'whatsapp', category: 'communication', distractingInFocus: true, badgeCount: 2 },
  { id: 'youtube', label: 'YouTube', iconKey: 'youtube', category: 'media', distractingInFocus: true },
  { id: 'signal', label: 'Signal', iconKey: 'signal', category: 'communication', distractingInFocus: true },
  { id: 'slack', label: 'Slack', iconKey: 'slack', category: 'productivity', distractingInFocus: true, badgeCount: 4 },
  { id: 'books', label: 'Books', iconKey: 'books', category: 'productivity' },
  { id: 'dropbox', label: 'Dropbox', iconKey: 'dropbox', category: 'utility' },
  { id: 'maps', label: 'Maps', iconKey: 'maps', category: 'utility' },
  { id: 'music', label: 'Music', iconKey: 'music', category: 'media' },
  { id: 'podcasts', label: 'Podcasts', iconKey: 'podcasts', category: 'media' },
  { id: 'appstore', label: 'App Store', iconKey: 'appstore', category: 'utility', distractingInFocus: true }
];

export const IOS_DOCK_APPS: IosAppItem[] = [
  { id: 'phone', label: 'Phone', iconKey: 'phone', category: 'communication', inDock: true },
  { id: 'messages', label: 'Messages', iconKey: 'messages', category: 'communication', inDock: true, distractingInFocus: true },
  { id: 'safari', label: 'Safari', iconKey: 'safari', category: 'utility', inDock: true, distractingInFocus: true },
  { id: 'focus_dock', label: 'Focus', iconKey: 'focus', category: 'focus', inDock: true }
];

export const ALL_IOS_APPS: IosAppItem[] = [
  ...IOS_TOP_LEFT_APPS,
  ...IOS_MAIN_GRID_APPS,
  ...IOS_DOCK_APPS.filter((d) => d.id !== 'focus_dock')
];

export const LOCK_FOCUS_NOTIFICATIONS: LockNotificationItem[] = [
  {
    id: 'notif-1',
    appLabel: 'Slack',
    iconKey: 'slack',
    timeLabel: 'Silenced · 12m ago',
    title: 'Design Review · #ios-26-glass',
    summary: '4 team updates held cleanly inside your Deep Work Focus summary.',
    count: 4
  },
  {
    id: 'notif-2',
    appLabel: 'WhatsApp',
    iconKey: 'whatsapp',
    timeLabel: 'Silenced · 28m ago',
    title: '2 Direct Messages',
    summary: 'Delivered quietly until your active Focus window finishes.',
    count: 2
  }
];
