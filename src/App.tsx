import {useEffect, useState} from 'react';
import {Download} from 'lucide-react';
import {AndroidRepoExplorer} from './components/AndroidRepoExplorer';
import {DynamicNotchPhone} from './components/DynamicNotchPhone';
import {IslandControlsPanel} from './components/IslandControlsPanel';
import {buildAndroidRepoFiles} from './data/androidRepoCatalog';
import {
  IslandActivity,
  IslandCalibration,
  NavStepItem,
  NotchNotificationItem,
  PhoneScreenBackdrop,
  SystemAlertKind,
  TrackItem,
  VideoItem,
} from './types/island';
import {createZipBlob} from './utils/zipBuilder';

type SectionTab = 'simulator' | 'android';

const CALIBRATION_KEY = 'nothing_notch_safe_cal_v5';

const TRACKS: TrackItem[] = [
  {
    id: 't1',
    title: 'Nothing Sound 01',
    artist: 'London Audio',
    durationSec: 196,
    coverStart: '#1DB954',
    coverEnd: '#092414',
  },
  {
    id: 't2',
    title: 'Monochrome Beat',
    artist: 'Studio K',
    durationSec: 184,
    coverStart: '#16A34A',
    coverEnd: '#111827',
  },
];

const VIDEOS: VideoItem[] = [
  {
    id: 'v1',
    title: 'Nothing Phone (3) Review',
    channel: 'Canal Tech',
    durationSec: 540,
    thumbStart: '#FF0033',
    thumbEnd: '#2A0810',
  },
  {
    id: 'v2',
    title: 'Lo-Fi Beats para programar',
    channel: 'Night Session',
    durationSec: 1200,
    thumbStart: '#DC2626',
    thumbEnd: '#18181B',
  },
];

const NAV_STEPS: NavStepItem[] = [
  {id: 'n1', direction: 'right', instruction: 'Gira a la derecha en Reforma', street: 'Av. Paseo de la Reforma', distance: '250 m', eta: '12 min'},
  {id: 'n2', direction: 'straight', instruction: 'Continúa recto por Insurgentes', street: 'Insurgentes Sur', distance: '1.2 km', eta: '9 min'},
  {id: 'n3', direction: 'left', instruction: 'Gira a la izquierda en Álvaro Obregón', street: 'Colonia Roma', distance: '400 m', eta: '4 min'},
  {id: 'n4', direction: 'arrive', instruction: 'Has llegado a tu destino', street: 'Entrada principal', distance: '0 m', eta: 'Ahora'},
];

const SYSTEM_ORDER: SystemAlertKind[] = ['silent', 'airplane', 'flashlight', 'focus', 'low_battery'];

const DEFAULT_CALIBRATION: IslandCalibration = {
  idleWidth: 74,
  maxCompactWidth: 146,
  cameraGap: 26,
  horizontalOffset: 0,
  verticalOffset: 0,
  autoHideSeconds: 6,
  showCoverArt: true,
  bouncyAnimation: true,
  showBorder: true,
  showPrivacyDots: true,
  privacyCam: false,
  privacyMic: false,
  enableGestures: true,
  touchSafeMode: false,
  monochromeFocus: false,
  cleanStatusBarPreview: false,
  hideOnLockScreen: false,
  allowAllApps: true,
  enabledApps: {
    whatsapp: true,
    instagram: true,
    calls: true,
    music: true,
    youtube: true,
    navigation: true,
    sports: true,
    system: true,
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
  const [videoIndex, setVideoIndex] = useState(0);
  const [navStepIndex, setNavStepIndex] = useState(0);
  const [systemAlertIndex, setSystemAlertIndex] = useState(0);
  const [isPlaying, setIsPlaying] = useState(true);
  const [musicElapsed, setMusicElapsed] = useState(42);
  const [videoElapsed, setVideoElapsed] = useState(85);

  const [timerSeconds, setTimerSeconds] = useState(299);
  const [timerRunning, setTimerRunning] = useState(true);

  const [callAnswered, setCallAnswered] = useState(false);
  const [callMuted, setCallMuted] = useState(false);
  const [callSeconds, setCallSeconds] = useState(0);

  const [tick, setTick] = useState(0);
  const track = TRACKS[trackIndex];
  const video = VIDEOS[videoIndex];
  const navStep = NAV_STEPS[navStepIndex];
  const systemAlertKind = SYSTEM_ORDER[systemAlertIndex];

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
      if (isPlaying && (activity === 'youtube' || secondaryActivity === 'youtube')) {
        setVideoElapsed((prev) => (prev + 1 >= video.durationSec ? 0 : prev + 1));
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
    video.durationSec,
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
                Notch Dinámico completo para Nothing Phone (3)
              </h1>
              <p className="text-sm text-[#9CA3AF] max-w-2xl leading-relaxed">
                Actividades en vivo (Spotify, YouTube con portada, Google Maps y Waze GPS giro a giro, llamadas, temporizadores y marcadores), alertas del sistema, puntos de privacidad, multitarea dividida y gestos táctiles — 100% offline y sin Glyph.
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
                    if (secondaryActivity && secondaryActivity !== activity) {
                      setActivity(secondaryActivity);
                      setSecondaryActivity(null);
                    } else {
                      setActivity('idle');
                    }
                  }}
                  onSwapSecondary={() => {
                    if (!secondaryActivity) return;
                    const prev = activity;
                    setActivity(secondaryActivity);
                    setSecondaryActivity(prev === 'idle' ? null : prev);
                  }}
                  backdrop={backdrop}
                  onChangeBackdrop={setBackdrop}
                  calibration={calibration}
                  track={track}
                  video={video}
                  isPlaying={isPlaying}
                  musicElapsed={musicElapsed}
                  videoElapsed={videoElapsed}
                  navStep={navStep}
                  onNextNavStep={() => setNavStepIndex((prev) => (prev + 1) % NAV_STEPS.length)}
                  systemAlertKind={systemAlertKind}
                  onCycleSystemAlert={() => setSystemAlertIndex((prev) => (prev + 1) % SYSTEM_ORDER.length)}
                  onTogglePlay={() => setIsPlaying((prev) => !prev)}
                  onPrevTrack={() => {
                    if (activity === 'youtube') {
                      setVideoIndex((prev) => (prev - 1 + VIDEOS.length) % VIDEOS.length);
                      setVideoElapsed(0);
                    } else {
                      setTrackIndex((prev) => (prev - 1 + TRACKS.length) % TRACKS.length);
                      setMusicElapsed(0);
                    }
                  }}
                  onNextTrack={() => {
                    if (activity === 'youtube') {
                      setVideoIndex((prev) => (prev + 1) % VIDEOS.length);
                      setVideoElapsed(0);
                    } else {
                      setTrackIndex((prev) => (prev + 1) % TRACKS.length);
                      setMusicElapsed(0);
                    }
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
                  onCycleSystemAlert={() => setSystemAlertIndex((prev) => (prev + 1) % SYSTEM_ORDER.length)}
                  calibration={calibration}
                  onChangeCalibration={setCalibration}
                  onResetCalibration={() => setCalibration(DEFAULT_CALIBRATION)}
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
