export type IslandActivity =
  | 'idle'
  | 'whatsapp'
  | 'instagram'
  | 'call'
  | 'music'
  | 'youtube'
  | 'timer'
  | 'maps'
  | 'waze'
  | 'sports'
  | 'payment'
  | 'connectivity'
  | 'charging'
  | 'system'
  | 'ai'
  | 'weather'
  | 'gaming'
  | 'telegram'
  | 'clipboard'
  | 'tiktok'
  | 'app_launch'
  | 'pomodoro'
  | 'telemetry'
  | 'password'
  | 'amazon'
  | 'mercadolibre'
  | 'workout'
  | 'other_app';

export type NavDirection = 'straight' | 'right' | 'left' | 'uturn' | 'arrive';

export type SystemAlertKind =
  | 'silent'
  | 'airplane'
  | 'flashlight'
  | 'focus'
  | 'low_battery';

export type PhoneScreenBackdrop = 'homescreen' | 'lockscreen' | 'maps' | 'apps';

export interface TrackItem {
  id: string;
  title: string;
  artist: string;
  durationSec: number;
  coverStart: string;
  coverEnd: string;
}

export interface VideoItem {
  id: string;
  title: string;
  channel: string;
  durationSec: number;
  thumbStart: string;
  thumbEnd: string;
}

export interface NavStepItem {
  id: string;
  direction: NavDirection;
  instruction: string;
  street: string;
  distance: string;
  eta: string;
}

export interface NotchNotificationItem {
  app: 'WhatsApp' | 'Instagram' | 'Telegram' | 'Gmail' | 'Sistema';
  sender: string;
  message: string;
  time: string;
  replied?: boolean;
}

export interface IslandCalibration {
  idleWidth: number;
  maxCompactWidth: number;
  cameraGap: number;
  horizontalOffset: number;
  verticalOffset: number;
  autoHideSeconds: number;
  showCoverArt: boolean;
  bouncyAnimation: boolean;
  showBorder: boolean;
  showPrivacyDots: boolean;
  privacyCam: boolean;
  privacyMic: boolean;
  enableGestures: boolean;
  touchSafeMode: boolean;
  monochromeFocus: boolean;
  cleanStatusBarPreview: boolean;
  hideOnLockScreen: boolean;
  allowAllApps: boolean;
  enabledApps: {
    whatsapp: boolean;
    instagram: boolean;
    calls: boolean;
    music: boolean;
    youtube: boolean;
    navigation: boolean;
    sports: boolean;
    system: boolean;
    others: boolean;
  };
}
