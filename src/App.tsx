import {useEffect, useState} from 'react';
import {Download} from 'lucide-react';
import {AndroidRepoExplorer} from './components/AndroidRepoExplorer';
import {DynamicNotchPhone} from './components/DynamicNotchPhone';
import {IslandControlsPanel} from './components/IslandControlsPanel';
import {buildAndroidRepoFiles} from './data/androidRepoCatalog';
import {
  IslandActivity,
  IslandCalibration,
  NotchNotificationItem,
  PhoneScreenBackdrop,
  TrackItem,
} from './types/island';
import {createZipBlob} from './utils/zipBuilder';

type SectionTab = 'simulator' | 'android';

const CALIBRATION_KEY = 'nothing_notch_safe_cal_v2';

const TRACKS: TrackItem[] = [
  {id: 't1', title: 'Nothing Sound 01', artist: 'London Audio', durationSec: 196},
  {id: 't2', title: 'Monochrome Beat', artist: 'Studio K', durationSec: 184},
];

const DEFAULT_CALIBRATION: IslandCalibration = {
  idleWidth: 84,
  maxCompactWidth: 142,
  hideOnLockScreen: true,
  allowAllApps: true,
  enabledApps: {
    whatsapp: true,
    instagram: true,
    calls: true,
    music: true,
    others: true,
  },
};

export default function App() {
  const [section, setSection] = useState<SectionTab>('simulator');
  const [activity, setActivity] = useState<IslandActivity>('whatsapp');
  const [secondaryActivity, setSecondaryActivity] = useState<IslandActivity | null>('music');
  const [expanded, setExpanded] = useState(false);
  const [backdrop, setBackdrop] = useState<PhoneScreenBackdrop>('homescreen');

  const [calibration, setCalibration] = useState<IslandCalibration>(() => {
    try {
      const saved = localStorage.getItem(CALIBRATION_KEY);
      if (saved) return JSON.parse(saved);
    } catch {
      // Ignore storage error
    }
    return DEFAULT_CALIBRATION;
  });

  useEffect(() => {
    try {
      localStorage.setItem(CALIBRATION_KEY, JSON.stringify(calibration));
    } catch {
      // Ignore storage error
    }
  }, [calibration]);

  const [whatsappMsg, setWhatsappMsg] = useState<NotchNotificationItem>({
    app: 'WhatsApp',
    sender: 'Álex',
    message: '¿Quedamos hoy a las 18:30?',
    time: '15:00',
  });

  const [instagramMsg, setInstagramMsg] = useState<NotchNotificationItem>({
    app: 'Instagram',
    sender: '@carl.studio',
    message: 'Te ha enviado un mensaje directo',
    time: '14:58',
  });

  const [otherAppMsg] = useState<NotchNotificationItem>({
    app: 'Telegram',
    sender: 'Grupo Android',
    message: 'Nueva compilación lista para instalar',
    time: '14:55',
  });

  const [trackIndex, setTrackIndex] = useState(0);
  const [isPlaying, setIsPlaying] = useState(true);
  const [musicElapsed, setMusicElapsed] = useState(42);

  const [timerSeconds, setTimerSeconds] = useState(299);
  const [timerRunning, setTimerRunning] = useState(true);

  const [callAnswered, setCallAnswered] = useState(false);
  const [callMuted, setCallMuted] = useState(false);
  const [callSeconds, setCallSeconds] = useState(0);

  const [tick, setTick] = useState(0);
  const track = TRACKS[trackIndex];

  useEffect(() => {
    const animTimer = window.setInterval(() => {
      setTick((prev) => prev + 1);
    }, 300);
    return () => window.clearInterval(animTimer);
  }, []);

  useEffect(() => {
    const secTimer = window.setInterval(() => {
      if (isPlaying && (activity === 'music' || secondaryActivity === 'music')) {
        setMusicElapsed((prev) => (prev + 1 >= track.durationSec ? 0 : prev + 1));
      }
      if (timerRunning && (activity === 'timer' || secondaryActivity === 'timer')) {
        setTimerSeconds((prev) => (prev > 0 ? prev - 1 : 300));
      }
      if (callAnswered && activity === 'call') {
        setCallSeconds((prev) => prev + 1);
      }
    }, 1000);
    return () => window.clearInterval(secTimer);
  }, [
    isPlaying,
    activity,
    secondaryActivity,
    track.durationSec,
    timerRunning,
    callAnswered,
  ]);

  const handleSelectActivity = (next: IslandActivity) => {
    if (next === 'call') {
      setCallAnswered(false);
      setCallSeconds(0);
      setCallMuted(false);
    }
    setActivity(next);
    if (next === 'idle') {
      setExpanded(false);
    }
  };

  const handleToggleSecondary = () => {
    if (secondaryActivity !== null) {
      setSecondaryActivity(null);
    } else {
      setSecondaryActivity(activity === 'music' ? 'timer' : 'music');
    }
  };

  const handleSendQuickReply = (app: 'whatsapp' | 'instagram', text: string) => {
    if (app === 'whatsapp') {
      setWhatsappMsg((prev) => ({...prev, message: `Tú: ${text}`}));
    } else {
      setInstagramMsg((prev) => ({...prev, message: `Tú: ${text}`}));
    }
  };

  const handleDownloadAndroidZip = () => {
    const files = buildAndroidRepoFiles();
    const blob = createZipBlob(files.map((f) => ({path: f.path, content: f.content})));
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'nothing-phone-3-notch-android.zip';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  };

  return (
    <div className="min-h-screen bg-[#0B0B0D] text-[#F4F4F5] flex flex-col">
      {/* Top Bar Contract: 3 zonas */}
      <header className="sticky top-0 z-30 bg-[#0B0B0D]/95 backdrop-blur-md border-b border-[#26262B]">
        <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between gap-8">
          <button
            type="button"
            onClick={() => setSection('simulator')}
            className="font-display text-lg font-bold tracking-tight text-[#F4F4F5] whitespace-nowrap shrink-0"
          >
            Nothing Notch
          </button>

          <nav className="flex items-center gap-6 overflow-x-auto" aria-label="Navegación">
            <button
              type="button"
              onClick={() => setSection('simulator')}
              className={`text-sm font-medium transition-colors whitespace-nowrap shrink-0 py-1 border-b-2 ${
                section === 'simulator'
                  ? 'text-[#F4F4F5] border-[#D71921]'
                  : 'text-[#9CA3AF] border-transparent hover:text-[#F4F4F5]'
              }`}
            >
              Simulador
            </button>
            <button
              type="button"
              onClick={() => {
                setSection('simulator');
                handleSelectActivity('whatsapp');
                setExpanded(true);
              }}
              className="text-sm font-medium text-[#9CA3AF] hover:text-[#F4F4F5] border-b-2 border-transparent transition-colors whitespace-nowrap shrink-0 py-1"
            >
              WhatsApp &amp; IG
            </button>
            <button
              type="button"
              onClick={() => {
                setSection('simulator');
                handleSelectActivity('call');
                setExpanded(true);
              }}
              className="text-sm font-medium text-[#9CA3AF] hover:text-[#F4F4F5] border-b-2 border-transparent transition-colors whitespace-nowrap shrink-0 py-1"
            >
              Llamadas
            </button>
            <button
              type="button"
              onClick={() => setSection('android')}
              className={`text-sm font-medium transition-colors whitespace-nowrap shrink-0 py-1 border-b-2 ${
                section === 'android'
                  ? 'text-[#F4F4F5] border-[#D71921]'
                  : 'text-[#9CA3AF] border-transparent hover:text-[#F4F4F5]'
              }`}
            >
              Android GitHub
            </button>
          </nav>

          <div className="shrink-0">
            <button
              type="button"
              onClick={handleDownloadAndroidZip}
              className="px-4 py-2 rounded-lg bg-[#D71921] hover:bg-[#b8151c] text-white text-xs font-medium flex items-center gap-2 transition-colors whitespace-nowrap shrink-0 min-h-[38px]"
            >
              <Download className="w-3.5 h-3.5" />
              <span className="hidden sm:inline">Descargar Android ZIP</span>
              <span className="sm:hidden">ZIP</span>
            </button>
          </div>
        </div>
      </header>

      <main className="flex-1 max-w-7xl w-full mx-auto px-6 py-8">
        {section === 'simulator' ? (
          <div className="flex flex-col gap-8">
            <section className="flex flex-col gap-2">
              <h1 className="text-3xl sm:text-4xl font-semibold text-[#F4F4F5] tracking-tight max-w-2xl text-balance">
                Notch Dinámico ligero y seguro para Nothing Phone (3)
              </h1>
              <p className="text-sm text-[#9CA3AF] max-w-2xl leading-relaxed">
                Diseñado al estilo iPhone con estética Nothing OS, sin usar Glyph y respetando siempre la hora y la batería. Controla Spotify y recibe WhatsApp, Instagram, llamadas y cualquier app sin permisos de Internet.
              </p>
            </section>

            <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
              <div className="lg:col-span-7 bg-[#141417] border border-[#26262B] rounded-2xl p-6">
                <DynamicNotchPhone
                  activity={activity}
                  secondaryActivity={secondaryActivity}
                  expanded={expanded}
                  onToggleExpand={() => setExpanded((prev) => !prev)}
                  onCollapse={() => setExpanded(false)}
                  onDismissActive={() => {
                    setExpanded(false);
                    setActivity('idle');
                  }}
                  backdrop={backdrop}
                  onChangeBackdrop={setBackdrop}
                  calibration={calibration}
                  track={track}
                  isPlaying={isPlaying}
                  musicElapsed={musicElapsed}
                  onTogglePlay={() => setIsPlaying((prev) => !prev)}
                  onPrevTrack={() => {
                    setTrackIndex((prev) => (prev - 1 + TRACKS.length) % TRACKS.length);
                    setMusicElapsed(0);
                  }}
                  onNextTrack={() => {
                    setTrackIndex((prev) => (prev + 1) % TRACKS.length);
                    setMusicElapsed(0);
                  }}
                  timerSeconds={timerSeconds}
                  timerRunning={timerRunning}
                  onToggleTimer={() => setTimerRunning((prev) => !prev)}
                  onAddMinute={() => setTimerSeconds((prev) => prev + 60)}
                  callSeconds={callSeconds}
                  callAnswered={callAnswered}
                  callMuted={callMuted}
                  onAnswerCall={() => setCallAnswered(true)}
                  onMuteCall={() => setCallMuted((prev) => !prev)}
                  onEndCall={() => {
                    setCallAnswered(false);
                    setExpanded(false);
                    setActivity('idle');
                  }}
                  whatsappMsg={whatsappMsg}
                  instagramMsg={instagramMsg}
                  otherAppMsg={otherAppMsg}
                  onSendQuickReply={handleSendQuickReply}
                  batteryPct={86}
                  tick={tick}
                  onSelectActivity={handleSelectActivity}
                />
              </div>

              <div className="lg:col-span-5">
                <IslandControlsPanel
                  activity={activity}
                  secondaryActivity={secondaryActivity}
                  expanded={expanded}
                  onSelectActivity={handleSelectActivity}
                  onToggleSecondary={handleToggleSecondary}
                  onToggleExpand={() => setExpanded((prev) => !prev)}
                  calibration={calibration}
                  onChangeCalibration={setCalibration}
                />
              </div>
            </div>
          </div>
        ) : (
          <AndroidRepoExplorer onDownloadZip={handleDownloadAndroidZip} />
        )}
      </main>

      <footer className="border-t border-[#26262B] py-5 px-6">
        <div className="max-w-7xl mx-auto flex flex-wrap items-center justify-between gap-4 text-xs text-[#71717A]">
          <span>Nothing Notch · Android SDK 35 (Sin Glyph · 100% offline)</span>
          <span className="font-mono tabular-nums">Nothing Phone (3)</span>
        </div>
      </footer>
    </div>
  );
}
