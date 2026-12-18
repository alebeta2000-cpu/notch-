export type IslandActivity =
  | 'idle'
  | 'whatsapp'
  | 'instagram'
  | 'call'
  | 'music'
  | 'timer'
  | 'charging'
  | 'other_app';

export type PhoneScreenBackdrop = 'homescreen' | 'lockscreen' | 'maps' | 'apps';

export interface TrackItem {
  id: string;
  title: string;
  artist: string;
  durationSec: number;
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
  hideOnLockScreen: boolean;
  allowAllApps: boolean;
  enabledApps: {
    whatsapp: boolean;
    instagram: boolean;
    calls: boolean;
    music: boolean;
    others: boolean;
  };
}
