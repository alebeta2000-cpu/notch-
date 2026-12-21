import React, {useRef, useState} from 'react';
import {
  ArrowUp,
  BatteryCharging,
  BatteryLow,
  Bell,
  Bluetooth,
  Check,
  ClipboardList,
  Clock,
  CornerUpLeft,
  CornerUpRight,
  CreditCard,
  Disc3,
  Dumbbell,
  ExternalLink,
  Flashlight,
  Gauge,
  Instagram,
  KeyRound,
  Lock,
  MapPin,
  MessageCircle,
  Moon,
  Music2,
  Navigation,
  Package,
  Pause,
  Phone,
  PhoneOff,
  Plane,
  Play,
  PlaySquare,
  Send,
  ShieldCheck,
  SkipBack,
  SkipForward,
  Sparkles,
  Sun,
  Timer,
  Trophy,
  Undo2,
  VolumeX,
  X,
} from 'lucide-react';
import {
  IslandActivity,
  IslandCalibration,
  NavDirection,
  NavStepItem,
  NotchNotificationItem,
  PhoneScreenBackdrop,
  SystemAlertKind,
  TrackItem,
  VideoItem,
} from '../types/island';

interface DynamicNotchPhoneProps {
  activity: IslandActivity;
  secondaryActivity: IslandActivity | null;
  expanded: boolean;
  onToggleExpand: () => void;
  onCollapse: () => void;
  onDismissActive: () => void;
  onSwapSecondary: () => void;
  backdrop: PhoneScreenBackdrop;
  onChangeBackdrop: (b: PhoneScreenBackdrop) => void;
  calibration: IslandCalibration;
  track: TrackItem;
  video: VideoItem;
  isPlaying: boolean;
  musicElapsed: number;
  videoElapsed: number;
  onTogglePlay: () => void;
  onPrevTrack: () => void;
  onNextTrack: () => void;
  navStep: NavStepItem;
  onNextNavStep: () => void;
  systemAlertKind: SystemAlertKind;
  onCycleSystemAlert: () => void;
  timerSeconds: number;
  timerRunning: boolean;
  onToggleTimer: () => void;
  onAddMinute: () => void;
  callSeconds: number;
  callAnswered: boolean;
  callMuted: boolean;
  onAnswerCall: () => void;
  onMuteCall: () => void;
  onEndCall: () => void;
  whatsappMsg: NotchNotificationItem;
  instagramMsg: NotchNotificationItem;
  otherAppMsg: NotchNotificationItem;
  onSendQuickReply: (app: 'whatsapp' | 'instagram', replyText: string) => void;
  batteryPct: number;
  tick: number;
  onSelectActivity: (a: IslandActivity) => void;
}

const formatSec = (total: number) => {
  const m = Math.floor(total / 60);
  const s = total % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
};

const renderNavArrow = (direction: NavDirection, className = 'w-3.5 h-3.5 text-[#38BDF8]') => {
  switch (direction) {
    case 'right':
      return <CornerUpRight className={className} />;
    case 'left':
      return <CornerUpLeft className={className} />;
    case 'uturn':
      return <Undo2 className={className} />;
    case 'arrive':
      return <MapPin className={className} />;
    default:
      return <ArrowUp className={className} />;
  }
};

export const DynamicNotchPhone: React.FC<DynamicNotchPhoneProps> = ({
  activity,
  secondaryActivity,
  expanded,
  onToggleExpand,
  onCollapse,
  onDismissActive,
  onSwapSecondary,
  backdrop,
  onChangeBackdrop,
  calibration,
  track,
  video,
  isPlaying,
  musicElapsed,
  videoElapsed,
  onTogglePlay,
  onPrevTrack,
  onNextTrack,
  navStep,
  onNextNavStep,
  systemAlertKind,
  onCycleSystemAlert,
  timerSeconds,
  timerRunning,
  onToggleTimer,
  onAddMinute,
  callSeconds,
  callAnswered,
  callMuted,
  onAnswerCall,
  onMuteCall,
  onEndCall,
  whatsappMsg,
  instagramMsg,
  otherAppMsg,
  onSendQuickReply,
  batteryPct,
  tick,
  onSelectActivity,
}) => {
  const [replyDraft, setReplyDraft] = useState('');
  const [replySentBanner, setReplySentBanner] = useState(false);
  const [swipedHidden, setSwipedHidden] = useState(false);
  const [swipeDir, setSwipeDir] = useState<'left' | 'right'>('right');
  const [gestureToast, setGestureToast] = useState<string | null>(null);

  const pressTimerRef = useRef<number | null>(null);
  const longPressedRef = useRef(false);
  const dragStartXRef = useRef<number | null>(null);

  const showToast = (msg: string) => {
    setGestureToast(msg);
    window.setTimeout(() => setGestureToast(null), 1500);
  };

  const isIdle = activity === 'idle';
  const isMono = calibration.monochromeFocus;
  const privacyAlert = calibration.showPrivacyDots && (calibration.privacyCam || calibration.privacyMic);
  const isLockedScreen = backdrop === 'lockscreen';
  const hideSensitive = isLockedScreen && calibration.hideOnLockScreen;
  const isNav = activity === 'maps' || activity === 'waze';

  const safeCompactWidth = swipedHidden
    ? 52
    : isIdle
      ? Math.min(calibration.idleWidth, 112)
      : Math.min(calibration.maxCompactWidth, 156);

  const hasSplit =
    !expanded && !isIdle && !swipedHidden && secondaryActivity !== null && secondaryActivity !== activity;

  const getSystemAlertMeta = () => {
    switch (systemAlertKind) {
      case 'silent':
        return {label: 'Modo silencio', sub: 'Alertas silenciadas', badge: 'SIL', Icon: VolumeX, color: '#A78BFA'};
      case 'airplane':
        return {label: 'Modo avión', sub: 'Conexiones pausadas', badge: 'AIR', Icon: Plane, color: '#38BDF8'};
      case 'flashlight':
        return {label: 'Linterna encendida', sub: 'Flash activo', badge: 'LUZ', Icon: Flashlight, color: '#FACC15'};
      case 'focus':
        return {label: 'Concentración', sub: 'No molestar activo', badge: 'DND', Icon: Moon, color: '#818CF8'};
      case 'low_battery':
        return {label: 'Batería baja', sub: '15% restante', badge: '15%', Icon: BatteryLow, color: '#EF4444'};
    }
  };

  const renderCompactLeft = () => {
    if (swipedHidden) return null;
    switch (activity) {
      case 'whatsapp':
        return <MessageCircle className="w-3.5 h-3.5 text-[#25D366]" />;
      case 'instagram':
        return <Instagram className="w-3.5 h-3.5 text-[#E1306C]" />;
      case 'call':
        return <Phone className="w-3.5 h-3.5 text-[#16A34A]" />;
      case 'music':
        return calibration.showCoverArt ? (
          <span
            className="w-4 h-4 rounded-full border border-white/20 flex items-center justify-center shrink-0"
            style={{background: `linear-gradient(135deg, ${track.coverStart}, ${track.coverEnd})`}}
          >
            <span className="text-[7px] text-white leading-none">♪</span>
          </span>
        ) : (
          <Disc3 className={`w-3.5 h-3.5 text-[#1DB954] ${isPlaying ? 'animate-spin' : ''}`} style={{animationDuration: '3s'}} />
        );
      case 'youtube':
        return calibration.showCoverArt ? (
          <span
            className="w-5 h-3.5 rounded-[4px] border border-white/20 flex items-center justify-center shrink-0"
            style={{background: `linear-gradient(135deg, ${video.thumbStart}, ${video.thumbEnd})`}}
          >
            <span className="text-[6px] text-white leading-none">▶</span>
          </span>
        ) : (
          <PlaySquare className="w-3.5 h-3.5 text-[#FF0033]" />
        );
      case 'maps':
      case 'waze':
        return renderNavArrow(navStep.direction, activity === 'waze' ? 'w-3.5 h-3.5 text-[#33CCFF]' : 'w-3.5 h-3.5 text-[#4ADE80]');
      case 'sports':
        return <Trophy className="w-3.5 h-3.5 text-[#F59E0B]" />;
      case 'payment':
        return <CreditCard className="w-3.5 h-3.5 text-[#3B82F6]" />;
      case 'connectivity':
        return <Bluetooth className="w-3.5 h-3.5 text-[#60A5FA]" />;
      case 'system': {
        const meta = getSystemAlertMeta();
        return <meta.Icon className="w-3.5 h-3.5" style={{color: meta.color}} />;
      }
      case 'timer':
        return <Clock className="w-3.5 h-3.5 text-[#D71921]" />;
      case 'ai':
        return (
          <span
            className="w-4 h-4 rounded-full animate-pulse shrink-0"
            style={{background: 'conic-gradient(from 0deg, #38BDF8, #A855F7, #EC4899, #22D3EE, #38BDF8)'}}
          />
        );
      case 'weather':
        return <Sun className="w-3.5 h-3.5 text-[#FBBF24]" />;
      case 'gaming':
        return <Gauge className="w-3.5 h-3.5 text-[#22C55E]" />;
      case 'telegram':
        return <MessageCircle className="w-3.5 h-3.5 text-[#29A9EB]" />;
      case 'tiktok':
        return (
          <span className="relative w-4 h-4 flex items-center justify-center animate-pulse shrink-0">
            <Music2 className="w-3.5 h-3.5 text-[#25F4EE] absolute -translate-x-[1px] -translate-y-[0.5px]" />
            <Music2 className="w-3.5 h-3.5 text-[#FE2C55] absolute translate-x-[1px] translate-y-[0.5px]" />
            <Music2 className="w-3.5 h-3.5 text-white relative" />
          </span>
        );
      case 'clipboard':
        return <ClipboardList className="w-3.5 h-3.5 text-[#94A3B8]" />;
      case 'app_launch':
        return <ExternalLink className="w-3.5 h-3.5 text-[#F4F4F5]" />;
      case 'pomodoro':
        return <Timer className="w-3.5 h-3.5 text-[#D71921]" />;
      case 'telemetry':
        return <Gauge className="w-3.5 h-3.5 text-[#38BDF8]" />;
      case 'password':
        return <KeyRound className="w-3.5 h-3.5 text-[#E4E4E7]" />;
      case 'amazon':
        return <Package className="w-3.5 h-3.5 text-[#FB923C]" />;
      case 'mercadolibre':
        return <Package className="w-3.5 h-3.5 text-[#FACC15]" />;
      case 'workout':
        return <Dumbbell className="w-3.5 h-3.5 text-[#22C55E]" />;
      case 'charging':
        return <BatteryCharging className="w-3.5 h-3.5 text-[#16A34A]" />;
      case 'other_app':
        return <Bell className="w-3.5 h-3.5 text-[#F4F4F5]" />;
      default:
        return null;
    }
  };

  const renderCompactRight = () => {
    if (swipedHidden) return null;
    const dot = privacyAlert ? (
      <span className="w-1.5 h-1.5 rounded-full bg-[#D71921] ml-1 shrink-0" title="Cámara o micrófono en uso" />
    ) : null;

    let inner: React.ReactNode = null;
    switch (activity) {
      case 'whatsapp':
        inner = <span className="text-[10px] font-medium text-[#25D366]">WA</span>;
        break;
      case 'instagram':
        inner = <span className="text-[10px] font-medium text-[#E1306C]">IG</span>;
        break;
      case 'call':
        inner = <span className="font-mono text-[10px] text-[#16A34A] tabular-nums">{callAnswered ? formatSec(callSeconds) : 'ENTR.'}</span>;
        break;
      case 'amazon':
        inner = <span className="font-mono text-[10px] font-semibold text-[#FB923C] tabular-nums">20:00</span>;
        break;
      case 'mercadolibre':
        inner = <span className="font-mono text-[10px] font-semibold text-[#FACC15] tabular-nums">15-18h</span>;
        break;
      case 'workout':
        inner = <span className="font-mono text-[10px] font-semibold text-[#22C55E] tabular-nums">{formatSec(tick % 3600)}</span>;
        break;
      case 'music':
      case 'youtube': {
        const eqColor = activity === 'youtube' ? '#FF0033' : '#1DB954';
        inner = (
          <div className="flex items-end gap-[2px] h-3">
            {[0, 1, 2].map((bar) => (
              <span
                key={bar}
                className="w-[2px] rounded-full transition-all duration-150"
                style={{backgroundColor: eqColor, height: `${isPlaying ? 4 + ((tick + bar * 2) % 4) * 2 : 3}px`}}
              />
            ))}
          </div>
        );
        break;
      }
      case 'maps':
      case 'waze':
        inner = <span className={`font-mono text-[10px] font-semibold tabular-nums ${activity === 'waze' ? 'text-[#33CCFF]' : 'text-[#4ADE80]'}`}>{navStep.distance}</span>;
        break;
      case 'sports':
        inner = <span className="font-mono text-[10px] font-semibold text-[#F59E0B] tabular-nums">2-1</span>;
        break;
      case 'payment':
        inner = <span className="text-[10px] font-semibold text-[#3B82F6]">NFC</span>;
        break;
      case 'connectivity':
        inner = <span className="font-mono text-[10px] text-[#60A5FA] tabular-nums">84%</span>;
        break;
      case 'system': {
        const meta = getSystemAlertMeta();
        inner = <span className="font-mono text-[10px] font-semibold" style={{color: meta.color}}>{meta.badge}</span>;
        break;
      }
      case 'timer':
        inner = <span className="font-mono text-[10px] text-[#F4F4F5] tabular-nums">{formatSec(timerSeconds)}</span>;
        break;
      case 'ai':
        inner = (
          <div className="flex items-end gap-[2px] h-3">
            {['#38BDF8', '#A855F7', '#EC4899', '#22D3EE'].map((c, idx) => (
              <span
                key={idx}
                className="w-[2px] rounded-full transition-all duration-150"
                style={{backgroundColor: c, height: `${4 + ((tick + idx * 2) % 4) * 2.2}px`}}
              />
            ))}
          </div>
        );
        break;
      case 'weather':
        inner = <span className="font-mono text-[10px] font-semibold text-[#FBBF24] tabular-nums">23°</span>;
        break;
      case 'gaming':
        inner = <span className="font-mono text-[9px] font-semibold text-[#22C55E] tabular-nums">120FPS</span>;
        break;
      case 'telegram':
        inner = <span className="text-[10px] font-medium text-[#29A9EB]">TG</span>;
        break;
      case 'tiktok':
        inner = (
          <div className="flex items-end gap-[2px] h-3">
            {['#25F4EE', '#FFFFFF', '#FE2C55'].map((c, idx) => (
              <span
                key={idx}
                className="w-[2px] rounded-full transition-all duration-150"
                style={{backgroundColor: c, height: `${4 + ((tick + idx * 2) % 4) * 2.2}px`}}
              />
            ))}
          </div>
        );
        break;
      case 'clipboard':
        inner = <span className="text-[10px] font-medium text-[#94A3B8] font-mono">STASH</span>;
        break;
      case 'app_launch':
        inner = <span className="text-[9px] font-bold text-[#F4F4F5] font-mono">SPOTIFY</span>;
        break;
      case 'pomodoro':
        inner = <span className="text-[10px] font-bold text-[#D71921] font-mono tabular-nums">24:59</span>;
        break;
      case 'telemetry':
        inner = <span className="text-[9px] font-bold text-[#38BDF8] font-mono tabular-nums">86%·54%</span>;
        break;
      case 'password':
        inner = <span className="text-[9px] font-bold text-[#E4E4E7] font-mono">CLAVE</span>;
        break;
      case 'charging':
        inner = <span className="font-mono text-[10px] text-[#22C55E] tabular-nums">67W</span>;
        break;
      case 'other_app':
        inner = <span className="text-[10px] font-medium text-[#D4D4D8] truncate max-w-[38px]">{otherAppMsg.app.slice(0, 3)}</span>;
        break;
    }

    return (
      <span className="flex items-center">
        {inner}
        {dot}
      </span>
    );
  };

  const handleNotchPointerDown = (e: React.PointerEvent) => {
    dragStartXRef.current = e.clientX;
    longPressedRef.current = false;
    if (calibration.enableGestures && !isIdle && !swipedHidden) {
      pressTimerRef.current = window.setTimeout(() => {
        longPressedRef.current = true;
        onToggleExpand();
        showToast(expanded ? 'Isla contraída' : 'Mantener presionado: expandida');
      }, 420);
    }
  };

  const handleNotchPointerUp = (e: React.PointerEvent) => {
    if (pressTimerRef.current) {
      window.clearTimeout(pressTimerRef.current);
      pressTimerRef.current = null;
    }
    const startX = dragStartXRef.current;
    dragStartXRef.current = null;

    if (calibration.enableGestures && startX !== null) {
      const dx = e.clientX - startX;
      if (Math.abs(dx) > 36) {
        if (!swipedHidden && !isIdle) {
          setSwipedHidden(true);
          setSwipeDir(dx > 0 ? 'right' : 'left');
          if (expanded) onCollapse();
          showToast('Oculto · desliza al lado opuesto');
        } else if (swipedHidden && ((dx > 0 && swipeDir === 'left') || (dx < 0 && swipeDir === 'right'))) {
          setSwipedHidden(false);
          showToast('Isla restaurada');
        }
        return;
      }
    }

    if (longPressedRef.current) return;
    if (swipedHidden) {
      setSwipedHidden(false);
      showToast('Isla restaurada');
      return;
    }

    if (expanded) {
      onCollapse();
    } else if (isIdle) {
      onToggleExpand();
    } else if (calibration.enableGestures) {
      onToggleExpand();
      showToast('1 toque abre la app · mantén para expandir');
    } else {
      onToggleExpand();
    }
  };

  const handleReplySubmit = (e: React.FormEvent, app: 'whatsapp' | 'instagram') => {
    e.preventDefault();
    if (!replyDraft.trim()) return;
    onSendQuickReply(app, replyDraft.trim());
    setReplyDraft('');
    setReplySentBanner(true);
    setTimeout(() => setReplySentBanner(false), 1600);
  };

  const renderExpandedBody = () => {
    switch (activity) {
      case 'maps':
      case 'waze': {
        const isWaze = activity === 'waze';
        const accent = isWaze ? '#33CCFF' : '#4ADE80';
        return (
          <div className="flex flex-col gap-2.5" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-3">
              {/* Mini radar GPS vectorial */}
              <div className="w-16 h-12 rounded-xl bg-[#0D1724] border border-white/15 flex items-center justify-center shrink-0 overflow-hidden relative">
                <svg viewBox="0 0 64 48" className="w-full h-full">
                  <line x1="0" y1="24" x2="64" y2="24" stroke={accent} strokeOpacity="0.18" strokeWidth="1" />
                  <line x1="28" y1="0" x2="28" y2="48" stroke={accent} strokeOpacity="0.18" strokeWidth="1" />
                  {navStep.direction === 'right' && (
                    <path d="M28 42 L28 20 L54 20" fill="none" stroke={accent} strokeWidth="3.5" strokeLinecap="round" />
                  )}
                  {navStep.direction === 'left' && (
                    <path d="M28 42 L28 20 L10 20" fill="none" stroke={accent} strokeWidth="3.5" strokeLinecap="round" />
                  )}
                  {navStep.direction === 'straight' && (
                    <path d="M28 42 L28 8" fill="none" stroke={accent} strokeWidth="3.5" strokeLinecap="round" />
                  )}
                  {navStep.direction === 'uturn' && (
                    <path d="M28 42 L28 14 L14 14 L14 32" fill="none" stroke={accent} strokeWidth="3.5" strokeLinecap="round" />
                  )}
                  {navStep.direction === 'arrive' && (
                    <circle cx="28" cy="18" r="7" fill={accent} fillOpacity="0.3" stroke={accent} strokeWidth="2.5" />
                  )}
                  <circle cx="28" cy="40" r="3.5" fill="#FFFFFF" />
                </svg>
              </div>
              <div className="min-w-0 flex-1">
                <div className="text-[10px] font-semibold uppercase tracking-wide" style={{color: accent}}>
                  {isWaze ? 'Waze GPS' : 'Google Maps'}
                </div>
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">{navStep.instruction}</div>
                <div className="text-[11px] text-[#9CA3AF] truncate">
                  {navStep.distance} · Llegada {navStep.eta}
                </div>
              </div>
              <button
                type="button"
                onClick={onDismissActive}
                aria-label="Cerrar ruta"
                className="p-1 text-[#71717A] hover:text-white shrink-0"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={onNextNavStep}
                className="flex-1 py-1.5 rounded-xl text-[11px] font-medium text-black flex items-center justify-center gap-1.5"
                style={{backgroundColor: accent}}
              >
                <Navigation className="w-3 h-3" />
                Siguiente indicación
              </button>
              <button
                type="button"
                onClick={() => showToast(`Abriendo ${isWaze ? 'Waze' : 'Google Maps'}`)}
                className="px-3 py-1.5 rounded-xl bg-[#1C1C22] text-[11px] font-medium text-[#F4F4F5]"
              >
                Abrir
              </button>
            </div>
          </div>
        );
      }

      case 'sports':
        return (
          <div className="flex items-center justify-between gap-3" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-9 h-9 rounded-full bg-[#2B2210] flex items-center justify-center shrink-0">
                <Trophy className="w-4 h-4 text-[#F59E0B]" />
              </div>
              <div className="min-w-0">
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">Real Madrid vs Barça</div>
                <div className="text-[11px] text-[#F59E0B]">En vivo · 78&apos;</div>
              </div>
            </div>
            <span className="font-mono text-base font-bold text-[#F59E0B] tabular-nums">2 - 1</span>
          </div>
        );

      case 'payment':
        return (
          <div className="flex items-center justify-between gap-3" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-full bg-[#162338] flex items-center justify-center shrink-0">
                <CreditCard className="w-4 h-4 text-[#3B82F6]" />
              </div>
              <div>
                <div className="text-xs font-semibold text-[#F4F4F5]">Pago NFC aprobado</div>
                <div className="text-[11px] text-[#9CA3AF]">Google Wallet · $149.00</div>
              </div>
            </div>
            <Check className="w-4 h-4 text-[#22C55E]" />
          </div>
        );

      case 'ai':
        return (
          <div className="flex items-center justify-between gap-3" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5">
              <span
                className="w-9 h-9 rounded-full shrink-0 animate-spin"
                style={{
                  background: 'conic-gradient(from 0deg, #38BDF8, #A855F7, #EC4899, #22D3EE, #38BDF8)',
                  animationDuration: '4s',
                }}
              />
              <div>
                <div className="text-xs font-semibold text-[#F4F4F5] flex items-center gap-1">
                  <Sparkles className="w-3 h-3 text-[#A855F7]" /> Gemini · ChatGPT
                </div>
                <div className="text-[11px] text-[#9CA3AF]">Escuchando voz en tiempo real...</div>
              </div>
            </div>
            <button type="button" onClick={onDismissActive} className="p-1 text-[#71717A] hover:text-white"><X className="w-3.5 h-3.5" /></button>
          </div>
        );

      case 'weather':
        return (
          <div className="flex items-center justify-between gap-3" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-full bg-[#2D220D] flex items-center justify-center shrink-0">
                <Sun className="w-5 h-5 text-[#FBBF24]" />
              </div>
              <div>
                <div className="text-xs font-semibold text-[#F4F4F5]">Ciudad de México</div>
                <div className="text-[11px] text-[#9CA3AF]">Soleado · Máx 26° / Mín 13°</div>
              </div>
            </div>
            <span className="font-mono text-lg font-bold text-[#FBBF24] tabular-nums">23°</span>
          </div>
        );

      case 'gaming':
        return (
          <div className="flex flex-col gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="grid grid-cols-3 gap-1.5 text-center">
              <div className="rounded-lg bg-[#1A1A20] py-1.5">
                <div className="font-mono text-xs font-bold text-[#22C55E]">120</div>
                <div className="text-[9px] text-[#9CA3AF]">FPS</div>
              </div>
              <div className="rounded-lg bg-[#1A1A20] py-1.5">
                <div className="font-mono text-xs font-bold text-[#F59E0B]">37.8°C</div>
                <div className="text-[9px] text-[#9CA3AF]">TEMP</div>
              </div>
              <div className="rounded-lg bg-[#1A1A20] py-1.5">
                <div className="font-mono text-xs font-bold text-[#38BDF8]">54%</div>
                <div className="text-[9px] text-[#9CA3AF]">RAM</div>
              </div>
            </div>
          </div>
        );

      case 'telegram':
        return (
          <div className="flex items-center justify-between gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-8 h-8 rounded-full bg-[#0F2636] flex items-center justify-center shrink-0">
                <MessageCircle className="w-4 h-4 text-[#29A9EB]" />
              </div>
              <div className="min-w-0">
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">Telegram · Canal Android</div>
                <div className="text-[11px] text-[#9CA3AF] truncate">Nueva actualización v1.3.0 lista</div>
              </div>
            </div>
            <button type="button" onClick={onDismissActive} className="p-1 text-[#71717A] hover:text-white"><X className="w-3.5 h-3.5" /></button>
          </div>
        );

      case 'tiktok':
        return (
          <div className="flex items-center justify-between gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-9 h-9 rounded-full bg-[#15121B] border border-[#FE2C55]/40 flex items-center justify-center shrink-0 relative">
                <Music2 className="w-4 h-4 text-[#25F4EE] absolute -translate-x-[1px] -translate-y-[0.5px]" />
                <Music2 className="w-4 h-4 text-[#FE2C55] absolute translate-x-[1px] translate-y-[0.5px]" />
                <Music2 className="w-4 h-4 text-white relative" />
              </div>
              <div className="min-w-0">
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">TikTok · Para ti</div>
                <div className="text-[11px] text-[#9CA3AF] truncate">Viendo videos · animación activa</div>
              </div>
            </div>
            <button type="button" onClick={onDismissActive} className="p-1 text-[#71717A] hover:text-white"><X className="w-3.5 h-3.5" /></button>
          </div>
        );

      case 'clipboard':
        return (
          <div className="flex flex-col gap-1.5" onClick={(e) => e.stopPropagation()}>
            <div className="text-[10px] font-mono text-[#9CA3AF] uppercase">Stash & Portapapeles</div>
            {['https://github.com/nothing-notch', 'Nos vemos hoy a las 7 PM'].map((item) => (
              <div key={item} className="px-2.5 py-1.5 rounded-lg bg-[#1A1A20] text-[11px] text-[#F4F4F5] truncate">{item}</div>
            ))}
          </div>
        );

      case 'app_launch':
        return (
          <div className="flex items-center justify-between gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-8 h-8 rounded-full bg-[#18181E] border border-[#2A2A32] flex items-center justify-center shrink-0">
                <ExternalLink className="w-4 h-4 text-[#F4F4F5]" />
              </div>
              <div className="min-w-0">
                <div className="text-[10px] font-mono text-[#9CA3AF] uppercase">App Launch</div>
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">Abriendo Spotify</div>
              </div>
            </div>
            <button type="button" onClick={onDismissActive} aria-label="Cerrar" className="w-6 h-6 rounded-full bg-[#141418] border border-[#292930] flex items-center justify-center text-[#9CA3AF]"><X className="w-3 h-3" /></button>
          </div>
        );

      case 'pomodoro':
        return (
          <div className="flex flex-col gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between">
              <div>
                <div className="text-[10px] font-mono text-[#D71921] uppercase">Focus · Pomodoro</div>
                <div className="font-mono text-lg font-bold text-[#F4F4F5] tabular-nums leading-none mt-0.5">24:59</div>
              </div>
              <button type="button" onClick={onDismissActive} aria-label="Cerrar" className="w-6 h-6 rounded-full bg-[#141418] border border-[#292930] flex items-center justify-center text-[#9CA3AF]"><X className="w-3 h-3" /></button>
            </div>
            <div className="flex gap-1">
              {Array.from({length: 16}).map((_, i) => (
                <span key={i} className={`flex-1 h-1 rounded-[1px] ${i < 13 ? (isMono ? 'bg-[#F4F4F5]' : 'bg-[#D71921]') : 'bg-[#23232A]'}`} />
              ))}
            </div>
          </div>
        );

      case 'telemetry':
        return (
          <div className="flex flex-col gap-1.5" onClick={(e) => e.stopPropagation()}>
            <div className="text-[10px] font-mono text-[#9CA3AF] uppercase">Pocket Telemetry</div>
            <div className="grid grid-cols-3 gap-1.5 text-center">
              <div className="rounded-lg bg-[#141418] border border-[#26262B] py-1.5"><div className="font-mono text-[11px] font-bold text-[#38BDF8]">Wi-Fi</div><div className="text-[9px] text-[#9CA3AF]">RED</div></div>
              <div className="rounded-lg bg-[#141418] border border-[#26262B] py-1.5"><div className="font-mono text-[11px] font-bold text-[#F4F4F5]">{batteryPct}%</div><div className="text-[9px] text-[#9CA3AF]">BAT</div></div>
              <div className="rounded-lg bg-[#141418] border border-[#26262B] py-1.5"><div className="font-mono text-[11px] font-bold text-[#38BDF8]">54%</div><div className="text-[9px] text-[#9CA3AF]">RAM</div></div>
            </div>
          </div>
        );

      case 'password':
        return (
          <div className="flex flex-col gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between">
              <span className="text-[10px] font-mono text-[#E4E4E7] uppercase">Clave offline generada</span>
              <button type="button" onClick={onDismissActive} aria-label="Cerrar" className="w-6 h-6 rounded-full bg-[#141418] border border-[#292930] flex items-center justify-center text-[#9CA3AF]"><X className="w-3 h-3" /></button>
            </div>
            <div className="px-2.5 py-2 rounded-lg bg-[#141418] border border-[#292930] font-mono text-xs text-center text-[#F4F4F5] tracking-wider">
              kN9#xP4!mR2@vQ7z
            </div>
          </div>
        );

      case 'amazon':
      case 'mercadolibre': {
        const isAmz = activity === 'amazon';
        const activeStage = isAmz ? 2 : 1;
        const accent = isAmz ? '#FB923C' : '#FACC15';
        const stages = ['Ped', 'Env', 'Rep', 'Ent'];
        return (
          <div className="flex flex-col gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between gap-2">
              <div className="min-w-0">
                <div className="text-[10px] font-mono uppercase" style={{color: accent}}>{isAmz ? 'Amazon · En reparto' : 'Mercado Libre · En camino'}</div>
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">{isAmz ? 'Llega hoy antes de las 20:00' : 'Llega entre 15:00 y 18:00'}</div>
              </div>
              <button type="button" onClick={onDismissActive} aria-label="Cerrar" className="w-6 h-6 rounded-full bg-[#141418] border border-[#292930] flex items-center justify-center text-[#9CA3AF] shrink-0"><X className="w-3 h-3" /></button>
            </div>
            <div className="grid grid-cols-4 gap-1.5">
              {stages.map((st, idx) => (
                <div key={st} className="flex flex-col items-center gap-1">
                  <span className="w-full h-1 rounded-full" style={{backgroundColor: idx <= activeStage ? accent : '#26262E'}} />
                  <span className={`font-mono text-[9px] ${idx <= activeStage ? 'text-[#F4F4F5]' : 'text-[#71717A]'}`}>{st}</span>
                </div>
              ))}
            </div>
          </div>
        );
      }

      case 'workout':
        return (
          <div className="flex flex-col gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between">
              <div>
                <div className="text-[10px] font-mono text-[#22C55E] uppercase">Ejercicio · Correr</div>
                <div className="font-mono text-lg font-bold text-[#F4F4F5] tabular-nums leading-none mt-0.5">{formatSec(124 + (tick % 600))}</div>
              </div>
              <button type="button" onClick={onDismissActive} aria-label="Cerrar" className="w-6 h-6 rounded-full bg-[#141418] border border-[#292930] flex items-center justify-center text-[#9CA3AF]"><X className="w-3 h-3" /></button>
            </div>
            <div className="grid grid-cols-3 gap-1.5 text-center">
              <div className="rounded-lg bg-[#141418] border border-[#26262B] py-1"><div className="font-mono text-[11px] font-bold text-[#22C55E]">2.4 km</div><div className="text-[9px] text-[#9CA3AF]">DIST</div></div>
              <div className="rounded-lg bg-[#141418] border border-[#26262B] py-1"><div className="font-mono text-[11px] font-bold text-[#FB923C]">148</div><div className="text-[9px] text-[#9CA3AF]">KCAL</div></div>
              <div className="rounded-lg bg-[#141418] border border-[#26262B] py-1"><div className="font-mono text-[11px] font-bold text-[#F4F4F5]">Offline</div><div className="text-[9px] text-[#9CA3AF]">MODO</div></div>
            </div>
          </div>
        );

      case 'connectivity':
        return (
          <div className="flex flex-col gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between">
              <div className="text-xs font-semibold text-[#F4F4F5]">Ear (2) conectados</div>
              <Bluetooth className="w-3.5 h-3.5 text-[#60A5FA]" />
            </div>
            <div className="grid grid-cols-3 gap-1.5 text-center">
              <div className="rounded-lg bg-[#1A1A20] py-1"><div className="font-mono text-xs font-bold text-[#60A5FA]">92%</div><div className="text-[9px] text-[#9CA3AF]">IZQ (L)</div></div>
              <div className="rounded-lg bg-[#1A1A20] py-1"><div className="font-mono text-xs font-bold text-[#60A5FA]">88%</div><div className="text-[9px] text-[#9CA3AF]">DER (R)</div></div>
              <div className="rounded-lg bg-[#1A1A20] py-1"><div className="font-mono text-xs font-bold text-[#22C55E]">64%</div><div className="text-[9px] text-[#9CA3AF]">ESTUCHE</div></div>
            </div>
          </div>
        );

      case 'system': {
        const meta = getSystemAlertMeta();
        return (
          <div className="flex items-center justify-between gap-3" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-full bg-[#1F1F26] flex items-center justify-center shrink-0">
                <meta.Icon className="w-4 h-4" style={{color: meta.color}} />
              </div>
              <div>
                <div className="text-xs font-semibold text-[#F4F4F5]">{meta.label}</div>
                <div className="text-[11px] text-[#9CA3AF]">{meta.sub}</div>
              </div>
            </div>
            <button
              type="button"
              onClick={onCycleSystemAlert}
              className="px-2.5 py-1 rounded-lg bg-[#1F1F26] text-[10px] font-medium text-[#F4F4F5]"
            >
              Cambiar
            </button>
          </div>
        );
      }

      case 'whatsapp':
      case 'instagram': {
        const isWa = activity === 'whatsapp';
        const msg = isWa ? whatsappMsg : instagramMsg;
        return (
          <div className="flex flex-col gap-2.5" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-start justify-between gap-2">
              <div className="flex items-center gap-2.5 min-w-0">
                <div className="w-8 h-8 rounded-full bg-[#18181E] border border-[#2A2A32] flex items-center justify-center shrink-0">
                  {isWa ? <MessageCircle className="w-4 h-4 text-[#25D366]" /> : <Instagram className="w-4 h-4 text-[#E1306C]" />}
                </div>
                <div className="min-w-0">
                  <div className="text-xs font-semibold text-[#F4F4F5] truncate">{msg.app} · {msg.sender}</div>
                  <div className="text-[11px] text-[#9CA3AF] truncate">
                    {hideSensitive ? (
                      <span className="inline-flex items-center gap-1 text-[#A1A1AA]">
                        <Lock className="w-3 h-3" /> Contenido oculto en bloqueo
                      </span>
                    ) : msg.message}
                  </div>
                </div>
              </div>
              <button type="button" onClick={onDismissActive} aria-label="Cerrar notificación" className="p-1 text-[#71717A] hover:text-white shrink-0">
                <X className="w-3.5 h-3.5" />
              </button>
            </div>
            {!hideSensitive && (
              <form onSubmit={(e) => handleReplySubmit(e, activity)} className="flex items-center gap-1.5">
                <input
                  type="text"
                  value={replyDraft}
                  onChange={(e) => setReplyDraft(e.target.value)}
                  placeholder={replySentBanner ? 'Respuesta enviada' : 'Responder rápido...'}
                  className="flex-1 min-w-0 bg-[#141418] border border-[#26262B] rounded-full px-3 py-1.5 text-[11px] text-[#F4F4F5] placeholder:text-[#71717A] focus:outline-none focus:border-[#D71921]"
                />
                <button type="submit" aria-label="Enviar respuesta" className="w-7 h-7 rounded-full bg-[#D71921] text-white flex items-center justify-center shrink-0">
                  <Send className="w-3 h-3" />
                </button>
              </form>
            )}
          </div>
        );
      }

      case 'other_app':
        return (
          <div className="flex items-center justify-between gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-8 h-8 rounded-full bg-[#18181E] border border-[#2A2A32] flex items-center justify-center shrink-0">
                <Bell className="w-4 h-4 text-[#F4F4F5]" />
              </div>
              <div className="min-w-0">
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">{otherAppMsg.app} · {otherAppMsg.sender}</div>
                <div className="text-[11px] text-[#9CA3AF] truncate">{hideSensitive ? 'Notificación privada oculta' : otherAppMsg.message}</div>
              </div>
            </div>
            <button type="button" onClick={onDismissActive} aria-label="Descartar" className="p-1.5 rounded-full bg-[#18181E] text-[#9CA3AF] hover:text-white shrink-0">
              <X className="w-3.5 h-3.5" />
            </button>
          </div>
        );

      case 'call':
        return (
          <div className="flex flex-col gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between gap-2">
              <div className="min-w-0">
                <div className="text-[10px] font-mono text-[#25D366] uppercase">WhatsApp</div>
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">{hideSensitive ? 'Llamada entrante' : 'Armando'}</div>
                <div className="text-[11px] font-mono text-[#9CA3AF] tabular-nums">{callAnswered ? `En llamada · ${formatSec(callSeconds)}` : 'Llamada entrante'}</div>
              </div>
              {callAnswered && (
                <div className="flex items-center gap-2 shrink-0">
                  <button type="button" onClick={onMuteCall} aria-label="Silenciar" className={`w-8 h-8 rounded-full flex items-center justify-center ${callMuted ? 'bg-[#F4F4F5] text-black' : 'bg-[#1F1F26] text-white'}`}>
                    <VolumeX className="w-3.5 h-3.5" />
                  </button>
                  <button type="button" onClick={onEndCall} aria-label="Colgar" className="w-8 h-8 rounded-full bg-[#D71921] text-white flex items-center justify-center">
                    <PhoneOff className="w-3.5 h-3.5" />
                  </button>
                </div>
              )}
            </div>
            {!callAnswered && (
              <div className="grid grid-cols-2 gap-2">
                <button type="button" onClick={onEndCall} className="py-1.5 rounded-xl bg-[#D71921] text-white text-xs font-semibold flex items-center justify-center gap-1.5">
                  <PhoneOff className="w-3.5 h-3.5" /> Rechazar
                </button>
                <button type="button" onClick={onAnswerCall} className="py-1.5 rounded-xl bg-[#16A34A] text-white text-xs font-semibold flex items-center justify-center gap-1.5">
                  <Check className="w-3.5 h-3.5" /> Contestar
                </button>
              </div>
            )}
          </div>
        );

      case 'music':
      case 'youtube': {
        const isYt = activity === 'youtube';
        const title = isYt ? video.title : track.title;
        const subtitle = isYt ? `YouTube · ${video.channel}` : `Spotify · ${track.artist}`;
        const elapsed = isYt ? videoElapsed : musicElapsed;
        const duration = isYt ? video.durationSec : track.durationSec;
        const pct = Math.min(100, Math.round((elapsed / duration) * 100));
        const accent = isYt ? '#FF0033' : '#1DB954';
        const startColor = isYt ? video.thumbStart : track.coverStart;
        const endColor = isYt ? video.thumbEnd : track.coverEnd;
        return (
          <div className="flex flex-col gap-2.5" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2.5 min-w-0">
                <div
                  className={`${isYt ? 'w-12 h-8' : 'w-10 h-10'} rounded-lg border border-white/15 flex items-center justify-center shrink-0`}
                  style={calibration.showCoverArt ? {background: `linear-gradient(135deg, ${startColor}, ${endColor})`} : {backgroundColor: '#18181D'}}
                >
                  {isYt ? <PlaySquare className="w-4 h-4 text-white" /> : <Disc3 className={`w-4 h-4 text-white ${isPlaying ? 'animate-spin' : ''}`} style={{animationDuration: '4s'}} />}
                </div>
                <div className="min-w-0">
                  <div className="text-xs font-semibold text-[#F4F4F5] truncate">{title}</div>
                  <div className="text-[11px] text-[#9CA3AF] truncate">{subtitle}</div>
                </div>
              </div>
              <div className="flex items-center gap-1.5 shrink-0">
                <button type="button" onClick={onPrevTrack} aria-label="Anterior" className="p-1 text-[#D4D4D8] hover:text-white"><SkipBack className="w-3.5 h-3.5" /></button>
                <button type="button" onClick={onTogglePlay} aria-label={isPlaying ? 'Pausar' : 'Reproducir'} className="w-7 h-7 rounded-full text-white flex items-center justify-center" style={{backgroundColor: accent}}>
                  {isPlaying ? <Pause className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5 ml-0.5" />}
                </button>
                <button type="button" onClick={onNextTrack} aria-label="Siguiente" className="p-1 text-[#D4D4D8] hover:text-white"><SkipForward className="w-3.5 h-3.5" /></button>
              </div>
            </div>
            <div className="flex items-center gap-2 text-[10px] font-mono text-[#9CA3AF] tabular-nums">
              <span>{formatSec(elapsed)}</span>
              <div className="flex-1 h-1 rounded-full bg-[#26262B] overflow-hidden">
                <div className="h-full transition-all duration-300" style={{width: `${pct}%`, backgroundColor: accent}} />
              </div>
              <span>{formatSec(duration)}</span>
            </div>
          </div>
        );
      }

      case 'timer':
        return (
          <div className="flex items-center justify-between gap-3" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center gap-2.5">
              <Clock className="w-4 h-4 text-[#D71921]" />
              <div>
                <div className="text-[11px] text-[#9CA3AF]">Temporizador</div>
                <div className="font-mono text-lg font-semibold text-[#F4F4F5] tabular-nums leading-none mt-0.5">{formatSec(timerSeconds)}</div>
              </div>
            </div>
            <div className="flex items-center gap-1.5">
              <button type="button" onClick={onAddMinute} className="px-2.5 py-1 rounded-full bg-[#1C1C22] text-[11px] font-medium text-[#F4F4F5]">+1m</button>
              <button type="button" onClick={onToggleTimer} className="w-8 h-8 rounded-full bg-[#D71921] text-white flex items-center justify-center" aria-label={timerRunning ? 'Pausar' : 'Reanudar'}>
                {timerRunning ? <Pause className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5 ml-0.5" />}
              </button>
            </div>
          </div>
        );

      case 'charging':
        return (
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <BatteryCharging className="w-5 h-5 text-[#16A34A]" />
              <div>
                <div className="text-xs font-semibold text-[#F4F4F5]">Carga rápida Nothing</div>
                <div className="text-[11px] text-[#9CA3AF] tabular-nums">{batteryPct}% · 14 min restantes</div>
              </div>
            </div>
            <span className="font-mono text-sm font-semibold text-[#16A34A] tabular-nums">{batteryPct}%</span>
          </div>
        );

      default:
        return (
          <div className="flex flex-col gap-2" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between gap-2">
              <div className="min-w-0">
                <div className="flex items-center gap-1.5">
                  <span className="w-1.5 h-1.5 rounded-full bg-[#D71921] shrink-0" />
                  <span className="font-mono text-lg font-bold text-[#F4F4F5] tabular-nums leading-none">16:24</span>
                </div>
                <div className="font-mono text-[9.5px] text-[#9CA3AF] uppercase mt-1">
                  LUN 21 DIC · WI-FI · <span className="text-[#F4F4F5] font-semibold">{batteryPct}%</span>
                </div>
              </div>
              <div className="flex items-center gap-1.5 shrink-0">
                <button
                  type="button"
                  onClick={() => onSelectActivity('ai')}
                  aria-label="Abrir IA"
                  className={`w-7 h-7 rounded-full bg-[#16161B] border flex items-center justify-center ${
                    isMono ? 'border-[#3E3E46] text-[#F4F4F5]' : 'border-[#A855F7]/50 text-[#D8B4FE]'
                  }`}
                >
                  <Sparkles className="w-3.5 h-3.5" />
                </button>
                <button
                  type="button"
                  onClick={onCollapse}
                  aria-label="Cerrar"
                  className="w-7 h-7 rounded-full bg-[#141418] border border-[#292930] flex items-center justify-center text-[#9CA3AF]"
                >
                  <X className="w-3.5 h-3.5" />
                </button>
              </div>
            </div>
          </div>
        );
    }
  };

  return (
    <div className="flex flex-col gap-5">
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#26262B] pb-4">
        <div>
          <h2 className="text-lg font-semibold text-[#F4F4F5] tracking-tight">
            Nothing Phone (3) · Vista interactiva
          </h2>
          <p className="text-xs text-[#9CA3AF] mt-0.5">
            {gestureToast ?? 'Mantén presionado para expandir, arrastra lateralmente para ocultar o toca la burbuja secundaria'}
          </p>
        </div>

        <div className="inline-flex items-center gap-1 p-1 bg-[#0B0B0D] border border-[#26262B] rounded-lg">
          {(
            [
              {id: 'homescreen', label: 'Inicio'},
              {id: 'lockscreen', label: 'Bloqueo'},
              {id: 'maps', label: 'Mapa'},
              {id: 'apps', label: 'Apps'},
            ] as const
          ).map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => onChangeBackdrop(tab.id)}
              className={`px-2.5 py-1 rounded-md text-xs font-medium transition-colors ${
                backdrop === tab.id ? 'bg-[#D71921] text-white' : 'text-[#9CA3AF] hover:text-[#F4F4F5]'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </div>

      <div className="flex flex-col items-center gap-2.5">
        <div
          onClick={() => {
            if (expanded) onCollapse();
          }}
          className="relative w-full max-w-[336px] aspect-[9/19.2] rounded-[44px] bg-[#09090B] border-2 border-[#2E2E36] p-2.5 shadow-2xl overflow-hidden select-none"
        >
          <div className="relative w-full h-full rounded-[34px] bg-[#0E0E12] border border-[#1E1E24] overflow-hidden flex flex-col">
            <div className="relative z-20 px-4 pt-2 h-10 grid grid-cols-[54px_1fr_54px] items-center">
              <span
                className={`font-mono text-[11px] font-medium text-[#F4F4F5] tabular-nums transition-opacity duration-200 ${
                  calibration.cleanStatusBarPreview ? 'opacity-0' : 'opacity-100'
                }`}
              >
                15:00
              </span>

              <div className="flex items-center justify-center gap-1">
                <button
                  type="button"
                  onPointerDown={handleNotchPointerDown}
                  onPointerUp={handleNotchPointerUp}
                  onClick={(e) => e.stopPropagation()}
                  aria-label="Notch Nothing interactivo"
                  style={{
                    width: `${safeCompactWidth}px`,
                    transform: `translate(${calibration.horizontalOffset}px, ${
                      calibration.verticalOffset + (calibration.touchSafeMode ? 26 : 0)
                    }px)`,
                    transitionTimingFunction: calibration.bouncyAnimation
                      ? 'cubic-bezier(0.32, 1.38, 0.48, 1)'
                      : 'cubic-bezier(0.22, 1, 0.36, 1)',
                  }}
                  className={`h-7 rounded-full bg-[#000000] px-2 flex items-center justify-between transition-all duration-[360ms] shrink-0 cursor-pointer relative overflow-hidden ${
                    privacyAlert
                      ? 'border border-[#D71921]'
                      : calibration.showBorder
                        ? 'border border-[#2A2A32] hover:border-[#3E3E48]'
                        : 'border border-transparent'
                  } ${isMono ? 'grayscale' : ''}`}
                >
                  {swipedHidden ? (
                    <span className="w-full flex items-center justify-center">
                      <span className="w-1.5 h-1.5 rounded-full bg-[#D71921]" />
                    </span>
                  ) : (
                    <>
                      <span className="flex items-center min-w-[14px]">{renderCompactLeft()}</span>
                      <span
                        aria-hidden="true"
                        style={{width: `${Math.min(Math.max(calibration.cameraGap, 14), 38)}px`}}
                        className="h-3 flex items-center justify-center shrink-0"
                      >
                        <span className="w-3 h-3 rounded-full bg-[#09090D] border border-[#22222A]" />
                      </span>
                      <span className="flex items-center justify-end min-w-[14px]">{renderCompactRight()}</span>
                    </>
                  )}
                </button>

                {hasSplit && secondaryActivity && (
                  <button
                    type="button"
                    onClick={(e) => {
                      e.stopPropagation();
                      onSwapSecondary();
                    }}
                    style={{
                      transform: `translateY(${calibration.touchSafeMode ? 26 : 0}px)`,
                    }}
                    title="Intercambiar con actividad secundaria"
                    className="w-7 h-7 rounded-full bg-[#000000] border border-[#2A2A32] hover:border-[#D71921] flex items-center justify-center shrink-0 transition-all duration-300"
                  >
                    {secondaryActivity === 'timer' && <Clock className="w-3 h-3 text-[#D71921]" />}
                    {secondaryActivity === 'music' && <Disc3 className="w-3 h-3 text-[#1DB954]" />}
                    {secondaryActivity === 'youtube' && <PlaySquare className="w-3 h-3 text-[#FF0033]" />}
                    {secondaryActivity === 'maps' && <Navigation className="w-3 h-3 text-[#4ADE80]" />}
                    {secondaryActivity === 'waze' && <Navigation className="w-3 h-3 text-[#33CCFF]" />}
                    {secondaryActivity === 'charging' && <BatteryCharging className="w-3 h-3 text-[#16A34A]" />}
                  </button>
                )}
              </div>

              <span
                className={`font-mono text-[11px] font-medium text-[#F4F4F5] tabular-nums text-right transition-opacity duration-200 ${
                  calibration.cleanStatusBarPreview ? 'opacity-0' : 'opacity-100'
                }`}
              >
                5G {batteryPct}%
              </span>
            </div>

            {expanded && !swipedHidden && (
              <div
                onClick={(e) => e.stopPropagation()}
                style={{
                  transitionTimingFunction: calibration.bouncyAnimation
                    ? 'cubic-bezier(0.32, 1.28, 0.48, 1)'
                    : 'cubic-bezier(0.22, 1, 0.36, 1)',
                }}
                className={`absolute left-3 right-3 ${
                  calibration.touchSafeMode ? 'top-[72px]' : 'top-[46px]'
                } z-30 rounded-[26px] bg-[#000000] border ${
                  privacyAlert ? 'border-[#D71921]' : 'border-[#2E2E36]'
                } p-3.5 shadow-[0_14px_34px_rgba(0,0,0,0.85)] transition-all duration-300 origin-top overflow-hidden ${
                  isMono ? 'grayscale' : ''
                }`}
              >
                {renderExpandedBody()}
                {activity === 'pomodoro' && (
                  <div className="absolute bottom-0 left-0 right-0 h-[2px] bg-white/10">
                    <div className={`h-full w-4/5 ${isMono ? 'bg-white' : 'bg-[#D71921]'}`} />
                  </div>
                )}
              </div>
            )}

            <div className="flex-1 px-4 pt-4 pb-4 flex flex-col justify-between">
              {(backdrop === 'maps' || isNav) && (
                <div className="flex-1 rounded-2xl bg-[#0D1724] border border-[#22344D] p-4 flex flex-col justify-between relative overflow-hidden">
                  <svg viewBox="0 0 260 320" className="absolute inset-0 w-full h-full opacity-55">
                    <path d="M0 70 L260 70 M0 160 L260 160 M0 250 L260 250 M80 0 L80 320 M180 0 L180 320" stroke="#334155" strokeWidth="1" />
                    <path
                      d="M120 300 L120 160 L215 160 L215 65"
                      fill="none"
                      stroke={activity === 'waze' ? '#33CCFF' : '#4ADE80'}
                      strokeWidth="5"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    />
                    <circle cx="120" cy="292" r="7" fill="#FFFFFF" />
                    <circle cx="215" cy="65" r="7" fill={activity === 'waze' ? '#33CCFF' : '#4ADE80'} />
                  </svg>
                  <div className="relative z-10 flex items-center justify-between text-[11px] font-medium text-[#E2E8F0]">
                    <span>{activity === 'waze' ? 'Waze · Seguimiento GPS' : 'Google Maps · Seguimiento GPS'}</span>
                    <span className="font-mono">{navStep.eta}</span>
                  </div>
                  <div className="relative z-10 rounded-xl bg-[#0B0B0D]/90 border border-[#26262B] p-3">
                    <div className="text-xs font-semibold text-[#F4F4F5]">{navStep.instruction}</div>
                    <div className="text-[11px] text-[#9CA3AF] mt-0.5">{navStep.street} · {navStep.distance}</div>
                  </div>
                </div>
              )}

              {backdrop === 'homescreen' && !isNav && (
                <>
                  <div className="grid grid-cols-2 gap-3 pt-2">
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onSelectActivity('maps');
                      }}
                      className="rounded-2xl bg-[#111C2A] border border-[#22344D] hover:border-[#4ADE80] p-3.5 flex flex-col justify-between aspect-square text-left transition-colors"
                    >
                      <Navigation className="w-5 h-5 text-[#4ADE80]" />
                      <div>
                        <div className="text-xs font-medium text-[#F4F4F5]">Maps GPS</div>
                        <div className="text-[10px] text-[#9CA3AF]">{navStep.eta} · {navStep.distance}</div>
                      </div>
                    </button>
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onSelectActivity('waze');
                      }}
                      className="rounded-2xl bg-[#10202D] border border-[#213B4D] hover:border-[#33CCFF] p-3.5 flex flex-col justify-between aspect-square text-left transition-colors"
                    >
                      <Navigation className="w-5 h-5 text-[#33CCFF]" />
                      <div>
                        <div className="text-xs font-medium text-[#F4F4F5]">Waze GPS</div>
                        <div className="text-[10px] text-[#9CA3AF]">Tráfico en vivo</div>
                      </div>
                    </button>
                  </div>

                  <div className="grid grid-cols-4 gap-3 py-2">
                    {(
                      [
                        {id: 'music', label: 'Spotify', icon: Disc3},
                        {id: 'youtube', label: 'YouTube', icon: PlaySquare},
                        {id: 'sports', label: 'Deportes', icon: Trophy},
                        {id: 'payment', label: 'Pago NFC', icon: CreditCard},
                      ] as const
                    ).map((app) => (
                      <button
                        key={app.id}
                        type="button"
                        onClick={(e) => {
                          e.stopPropagation();
                          onSelectActivity(app.id);
                        }}
                        className="flex flex-col items-center gap-1.5 group"
                      >
                        <div className="w-12 h-12 rounded-2xl bg-[#18181E] border border-[#26262B] group-hover:border-[#D71921] flex items-center justify-center transition-colors">
                          <app.icon className="w-5 h-5 text-[#E4E4E7]" />
                        </div>
                        <span className="text-[10px] text-[#9CA3AF] truncate max-w-full">{app.label}</span>
                      </button>
                    ))}
                  </div>
                </>
              )}

              {backdrop === 'lockscreen' && !isNav && (
                <div className="flex-1 flex flex-col items-center justify-between py-6">
                  <div className="text-center">
                    <div className="text-xs text-[#9CA3AF]">Pantalla bloqueada</div>
                    <div className="font-display text-6xl font-semibold text-[#F4F4F5] tabular-nums tracking-tight mt-1">15:00</div>
                  </div>
                  <div className="w-full rounded-2xl bg-[#16161B] border border-[#26262B] p-3 text-center text-[11px] text-[#9CA3AF]">
                    {calibration.hideOnLockScreen ? 'Privacidad activa: mensajes ocultos en bloqueo' : 'Vista previa de mensajes visible en bloqueo'}
                  </div>
                </div>
              )}

              {backdrop === 'apps' && !isNav && (
                <div className="flex-1 flex flex-col gap-2 pt-1">
                  <div className="text-xs font-medium text-[#9CA3AF]">Actividades disponibles</div>
                  {(
                    [
                      {id: 'maps', title: 'Google Maps', desc: navStep.instruction},
                      {id: 'waze', title: 'Waze', desc: `Llegada ${navStep.eta} · ${navStep.distance}`},
                      {id: 'sports', title: 'Marcadores en vivo', desc: 'Real Madrid 2 - 1 Barça'},
                      {id: 'connectivity', title: 'Audífonos BT', desc: 'Batería al 84%'},
                    ] as const
                  ).map((row) => (
                    <button
                      key={row.id}
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onSelectActivity(row.id);
                      }}
                      className={`w-full text-left px-3.5 py-2.5 rounded-xl border transition-colors ${
                        activity === row.id ? 'bg-[#1A1A20] border-[#D71921]' : 'bg-[#16161B] border-[#26262B] hover:border-[#3A3A44]'
                      }`}
                    >
                      <div className="text-xs font-medium text-[#F4F4F5]">{row.title}</div>
                      <div className="text-[11px] text-[#9CA3AF] truncate">{row.desc}</div>
                    </button>
                  ))}
                </div>
              )}

              <div className="pt-2 flex justify-center">
                <div className="w-24 h-1 rounded-full bg-[#3F3F46]" />
              </div>
            </div>
          </div>
        </div>

        <span className="text-xs text-[#9CA3AF]">
          Nothing Phone (3) · Sin Glyph · Sin permiso de Internet
        </span>
      </div>
    </div>
  );
};
