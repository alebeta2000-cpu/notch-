import React, {useState} from 'react';
import {
  BatteryCharging,
  Bell,
  Check,
  Clock,
  Disc3,
  Instagram,
  Lock,
  MessageCircle,
  Pause,
  Phone,
  PhoneOff,
  Play,
  Send,
  ShieldCheck,
  SkipBack,
  SkipForward,
  VolumeX,
  X,
} from 'lucide-react';
import {
  IslandActivity,
  IslandCalibration,
  NotchNotificationItem,
  PhoneScreenBackdrop,
  TrackItem,
} from '../types/island';

interface DynamicNotchPhoneProps {
  activity: IslandActivity;
  secondaryActivity: IslandActivity | null;
  expanded: boolean;
  onToggleExpand: () => void;
  onCollapse: () => void;
  onDismissActive: () => void;
  backdrop: PhoneScreenBackdrop;
  onChangeBackdrop: (b: PhoneScreenBackdrop) => void;
  calibration: IslandCalibration;
  track: TrackItem;
  isPlaying: boolean;
  musicElapsed: number;
  onTogglePlay: () => void;
  onPrevTrack: () => void;
  onNextTrack: () => void;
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

export const DynamicNotchPhone: React.FC<DynamicNotchPhoneProps> = ({
  activity,
  secondaryActivity,
  expanded,
  onToggleExpand,
  onCollapse,
  onDismissActive,
  backdrop,
  onChangeBackdrop,
  calibration,
  track,
  isPlaying,
  musicElapsed,
  onTogglePlay,
  onPrevTrack,
  onNextTrack,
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

  const isIdle = activity === 'idle';
  const isLockedScreen = backdrop === 'lockscreen';
  const hideSensitive = isLockedScreen && calibration.hideOnLockScreen;

  // Ancho compacto limitado estrictamente para no tocar la hora (izq) ni batería (der)
  const safeCompactWidth = isIdle
    ? Math.min(calibration.idleWidth, 112)
    : Math.min(calibration.maxCompactWidth, 152);

  const hasSplit =
    !expanded && !isIdle && secondaryActivity !== null && secondaryActivity !== activity;

  const renderCompactLeft = () => {
    switch (activity) {
      case 'whatsapp':
        return <MessageCircle className="w-3.5 h-3.5 text-[#25D366]" />;
      case 'instagram':
        return <Instagram className="w-3.5 h-3.5 text-[#E1306C]" />;
      case 'call':
        return <Phone className="w-3.5 h-3.5 text-[#16A34A]" />;
      case 'music':
        return (
          <Disc3
            className={`w-3.5 h-3.5 text-[#1DB954] ${isPlaying ? 'animate-spin' : ''}`}
            style={{animationDuration: '3s'}}
          />
        );
      case 'timer':
        return <Clock className="w-3.5 h-3.5 text-[#D71921]" />;
      case 'charging':
        return <BatteryCharging className="w-3.5 h-3.5 text-[#16A34A]" />;
      case 'other_app':
        return <Bell className="w-3.5 h-3.5 text-[#F4F4F5]" />;
      default:
        return null;
    }
  };

  const renderCompactRight = () => {
    switch (activity) {
      case 'whatsapp':
        return (
          <span className="text-[10px] font-medium text-[#25D366] truncate max-w-[44px]">
            WA
          </span>
        );
      case 'instagram':
        return (
          <span className="text-[10px] font-medium text-[#E1306C] truncate max-w-[44px]">
            IG
          </span>
        );
      case 'call':
        return (
          <span className="font-mono text-[10px] text-[#16A34A] tabular-nums">
            {callAnswered ? formatSec(callSeconds) : 'Llamada'}
          </span>
        );
      case 'music':
        return (
          <div className="flex items-end gap-[2px] h-3">
            {[0, 1, 2].map((bar) => (
              <span
                key={bar}
                className="w-[2px] rounded-full bg-[#1DB954] transition-all duration-150"
                style={{
                  height: `${isPlaying ? 4 + ((tick + bar * 2) % 4) * 2 : 3}px`,
                }}
              />
            ))}
          </div>
        );
      case 'timer':
        return (
          <span className="font-mono text-[10px] text-[#F4F4F5] tabular-nums">
            {formatSec(timerSeconds)}
          </span>
        );
      case 'charging':
        return (
          <span className="font-mono text-[10px] text-[#16A34A] tabular-nums">
            {batteryPct}%
          </span>
        );
      case 'other_app':
        return (
          <span className="text-[10px] font-medium text-[#D4D4D8] truncate max-w-[44px]">
            {otherAppMsg.app}
          </span>
        );
      default:
        return null;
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
      case 'whatsapp':
      case 'instagram': {
        const isWa = activity === 'whatsapp';
        const msg = isWa ? whatsappMsg : instagramMsg;
        return (
          <div className="flex flex-col gap-2.5" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-start justify-between gap-2">
              <div className="flex items-center gap-2.5 min-w-0">
                <div className="w-8 h-8 rounded-full bg-[#18181E] border border-[#2A2A32] flex items-center justify-center shrink-0">
                  {isWa ? (
                    <MessageCircle className="w-4 h-4 text-[#25D366]" />
                  ) : (
                    <Instagram className="w-4 h-4 text-[#E1306C]" />
                  )}
                </div>
                <div className="min-w-0">
                  <div className="text-xs font-semibold text-[#F4F4F5] truncate">
                    {msg.app} · {msg.sender}
                  </div>
                  <div className="text-[11px] text-[#9CA3AF] truncate">
                    {hideSensitive ? (
                      <span className="inline-flex items-center gap-1 text-[#A1A1AA]">
                        <Lock className="w-3 h-3" />
                        Contenido oculto en bloqueo
                      </span>
                    ) : (
                      msg.message
                    )}
                  </div>
                </div>
              </div>
              <button
                type="button"
                onClick={onDismissActive}
                aria-label="Cerrar notificación"
                className="p-1 text-[#71717A] hover:text-white shrink-0"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            </div>

            {!hideSensitive && (
              <form
                onSubmit={(e) => handleReplySubmit(e, activity)}
                className="flex items-center gap-1.5"
              >
                <input
                  type="text"
                  value={replyDraft}
                  onChange={(e) => setReplyDraft(e.target.value)}
                  placeholder={replySentBanner ? 'Respuesta enviada' : 'Responder rápido...'}
                  className="flex-1 min-w-0 bg-[#141418] border border-[#26262B] rounded-full px-3 py-1.5 text-[11px] text-[#F4F4F5] placeholder:text-[#71717A] focus:outline-none focus:border-[#D71921]"
                />
                <button
                  type="submit"
                  aria-label="Enviar respuesta"
                  className="w-7 h-7 rounded-full bg-[#D71921] text-white flex items-center justify-center shrink-0"
                >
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
                <div className="text-xs font-semibold text-[#F4F4F5] truncate">
                  {otherAppMsg.app} · {otherAppMsg.sender}
                </div>
                <div className="text-[11px] text-[#9CA3AF] truncate">
                  {hideSensitive ? 'Notificación privada oculta' : otherAppMsg.message}
                </div>
              </div>
            </div>
            <button
              type="button"
              onClick={onDismissActive}
              aria-label="Descartar"
              className="p-1.5 rounded-full bg-[#18181E] text-[#9CA3AF] hover:text-white shrink-0"
            >
              <X className="w-3.5 h-3.5" />
            </button>
          </div>
        );

      case 'call':
        return (
          <div className="flex items-center justify-between gap-3" onClick={(e) => e.stopPropagation()}>
            <div className="min-w-0">
              <div className="text-xs font-semibold text-[#F4F4F5] truncate">
                {hideSensitive ? 'Llamada entrante' : 'Carl · Móvil'}
              </div>
              <div className="text-[11px] font-mono text-[#16A34A] tabular-nums">
                {callAnswered ? `En curso · ${formatSec(callSeconds)}` : 'Llamando...'}
              </div>
            </div>
            <div className="flex items-center gap-2 shrink-0">
              {callAnswered ? (
                <button
                  type="button"
                  onClick={onMuteCall}
                  aria-label="Silenciar"
                  className={`w-8 h-8 rounded-full flex items-center justify-center ${
                    callMuted ? 'bg-[#F4F4F5] text-black' : 'bg-[#1F1F26] text-white'
                  }`}
                >
                  <VolumeX className="w-3.5 h-3.5" />
                </button>
              ) : (
                <button
                  type="button"
                  onClick={onAnswerCall}
                  aria-label="Contestar"
                  className="w-8 h-8 rounded-full bg-[#16A34A] text-white flex items-center justify-center"
                >
                  <Check className="w-4 h-4" />
                </button>
              )}
              <button
                type="button"
                onClick={onEndCall}
                aria-label="Colgar"
                className="w-8 h-8 rounded-full bg-[#D71921] text-white flex items-center justify-center"
              >
                <PhoneOff className="w-3.5 h-3.5" />
              </button>
            </div>
          </div>
        );

      case 'music': {
        const pct = Math.min(100, Math.round((musicElapsed / track.durationSec) * 100));
        return (
          <div className="flex flex-col gap-2.5" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2.5 min-w-0">
                <div className="w-9 h-9 rounded-xl bg-[#18181D] border border-[#2C2C34] flex items-center justify-center shrink-0">
                  <Disc3
                    className={`w-4 h-4 text-[#1DB954] ${isPlaying ? 'animate-spin' : ''}`}
                    style={{animationDuration: '4s'}}
                  />
                </div>
                <div className="min-w-0">
                  <div className="text-xs font-semibold text-[#F4F4F5] truncate">
                    {track.title}
                  </div>
                  <div className="text-[11px] text-[#9CA3AF] truncate">
                    Spotify · {track.artist}
                  </div>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={onPrevTrack}
                  aria-label="Anterior"
                  className="p-1 text-[#D4D4D8] hover:text-white"
                >
                  <SkipBack className="w-3.5 h-3.5" />
                </button>
                <button
                  type="button"
                  onClick={onTogglePlay}
                  aria-label={isPlaying ? 'Pausar' : 'Reproducir'}
                  className="w-7 h-7 rounded-full bg-[#1DB954] text-black flex items-center justify-center"
                >
                  {isPlaying ? <Pause className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5 ml-0.5" />}
                </button>
                <button
                  type="button"
                  onClick={onNextTrack}
                  aria-label="Siguiente"
                  className="p-1 text-[#D4D4D8] hover:text-white"
                >
                  <SkipForward className="w-3.5 h-3.5" />
                </button>
              </div>
            </div>

            <div className="flex items-center gap-2 text-[10px] font-mono text-[#9CA3AF] tabular-nums">
              <span>{formatSec(musicElapsed)}</span>
              <div className="flex-1 h-1 rounded-full bg-[#26262B] overflow-hidden">
                <div className="h-full bg-[#1DB954]" style={{width: `${pct}%`}} />
              </div>
              <span>{formatSec(track.durationSec)}</span>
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
                <div className="font-mono text-lg font-semibold text-[#F4F4F5] tabular-nums leading-none mt-0.5">
                  {formatSec(timerSeconds)}
                </div>
              </div>
            </div>
            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={onAddMinute}
                className="px-2.5 py-1 rounded-full bg-[#1C1C22] text-[11px] font-medium text-[#F4F4F5]"
              >
                +1m
              </button>
              <button
                type="button"
                onClick={onToggleTimer}
                className="w-8 h-8 rounded-full bg-[#D71921] text-white flex items-center justify-center"
                aria-label={timerRunning ? 'Pausar' : 'Reanudar'}
              >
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
                <div className="text-[11px] text-[#9CA3AF] tabular-nums">
                  {batteryPct}% · 14 min restantes
                </div>
              </div>
            </div>
            <span className="font-mono text-sm font-semibold text-[#16A34A] tabular-nums">
              {batteryPct}%
            </span>
          </div>
        );

      default:
        return (
          <div className="flex items-center justify-between text-xs text-[#9CA3AF]">
            <span className="inline-flex items-center gap-1.5">
              <ShieldCheck className="w-3.5 h-3.5 text-[#16A34A]" />
              Nothing Notch · Offline seguro
            </span>
            <span className="font-mono text-[11px] text-[#D71921]">NP3</span>
          </div>
        );
    }
  };

  return (
    <div className="flex flex-col gap-5">
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#26262B] pb-4">
        <div>
          <h2 className="text-lg font-semibold text-[#F4F4F5] tracking-tight">
            Nothing Phone (3) · Vista segura
          </h2>
          <p className="text-xs text-[#9CA3AF] mt-0.5">
            Observa cómo la hora (15:00) y la batería (86%) permanecen siempre libres y legibles
          </p>
        </div>

        <div className="inline-flex items-center gap-1 p-1 bg-[#0B0B0D] border border-[#26262B] rounded-lg">
          {(
            [
              {id: 'homescreen', label: 'Inicio'},
              {id: 'lockscreen', label: 'Bloqueo'},
              {id: 'maps', label: 'Mapas'},
              {id: 'apps', label: 'Apps'},
            ] as const
          ).map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => onChangeBackdrop(tab.id)}
              className={`px-2.5 py-1 rounded-md text-xs font-medium transition-colors ${
                backdrop === tab.id
                  ? 'bg-[#D71921] text-white'
                  : 'text-[#9CA3AF] hover:text-[#F4F4F5]'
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
            {/* BARRA DE ESTADO PROTEGIDA: Hora izquierda | Zona Notch centro | Señal+Batería derecha */}
            <div className="relative z-20 px-4 pt-2 h-10 grid grid-cols-[58px_1fr_58px] items-center">
              <span className="font-mono text-[11px] font-medium text-[#F4F4F5] tabular-nums">
                15:00
              </span>

              <div className="flex items-center justify-center gap-1">
                {/* Notch compacto centrado en la cámara frontal (nunca invade izq/der) */}
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    onToggleExpand();
                  }}
                  aria-label="Notch Nothing interactivo"
                  style={{width: `${safeCompactWidth}px`}}
                  className="h-7 rounded-full bg-[#000000] border border-[#2A2A32] px-2.5 flex items-center justify-between transition-all duration-150 hover:border-[#3E3E48] shrink-0"
                >
                  <span className="flex items-center min-w-[14px]">
                    {renderCompactLeft()}
                  </span>
                  <span
                    aria-hidden="true"
                    className="w-3 h-3 rounded-full bg-[#09090D] border border-[#22222A] shrink-0"
                  />
                  <span className="flex items-center justify-end min-w-[14px]">
                    {renderCompactRight()}
                  </span>
                </button>

                {hasSplit && secondaryActivity && (
                  <button
                    type="button"
                    onClick={(e) => {
                      e.stopPropagation();
                      onSelectActivity(secondaryActivity);
                    }}
                    title="Cambiar a actividad secundaria"
                    className="w-7 h-7 rounded-full bg-[#000000] border border-[#2A2A32] flex items-center justify-center shrink-0"
                  >
                    {secondaryActivity === 'timer' && (
                      <Clock className="w-3 h-3 text-[#D71921]" />
                    )}
                    {secondaryActivity === 'music' && (
                      <Disc3 className="w-3 h-3 text-[#1DB954]" />
                    )}
                    {secondaryActivity === 'charging' && (
                      <BatteryCharging className="w-3 h-3 text-[#16A34A]" />
                    )}
                  </button>
                )}
              </div>

              <span className="font-mono text-[11px] font-medium text-[#F4F4F5] tabular-nums text-right">
                5G {batteryPct}%
              </span>
            </div>

            {/* CÁPSULA EXPANDIDA: Se despliega DEBAJO de la hora y batería sin taparlas jamás */}
            {expanded && (
              <div
                onClick={(e) => e.stopPropagation()}
                className="absolute left-3 right-3 top-[46px] z-30 rounded-[24px] bg-[#000000] border border-[#2E2E36] p-3.5 shadow-[0_14px_34px_rgba(0,0,0,0.85)] transition-all duration-150"
              >
                {renderExpandedBody()}
              </div>
            )}

            {/* Pantalla Nothing OS debajo */}
            <div className="flex-1 px-4 pt-4 pb-4 flex flex-col justify-between">
              {backdrop === 'homescreen' && (
                <>
                  <div className="grid grid-cols-2 gap-3 pt-2">
                    <div className="rounded-2xl bg-[#16161B] border border-[#26262B] p-3.5 flex flex-col justify-between aspect-square">
                      <span className="text-[11px] text-[#9CA3AF]">Nothing OS</span>
                      <span className="font-display text-3xl font-semibold text-[#F4F4F5] tabular-nums">
                        21°
                      </span>
                      <span className="text-[11px] text-[#71717A]">Despejado</span>
                    </div>
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onSelectActivity('whatsapp');
                      }}
                      className="rounded-2xl bg-[#16161B] border border-[#26262B] hover:border-[#25D366] p-3.5 flex flex-col justify-between aspect-square text-left transition-colors"
                    >
                      <MessageCircle className="w-5 h-5 text-[#25D366]" />
                      <div>
                        <div className="text-xs font-medium text-[#F4F4F5]">WhatsApp</div>
                        <div className="text-[10px] text-[#9CA3AF]">Probar mensaje</div>
                      </div>
                    </button>
                  </div>

                  <div className="grid grid-cols-4 gap-3 py-2">
                    {(
                      [
                        {id: 'whatsapp', label: 'WhatsApp', icon: MessageCircle},
                        {id: 'instagram', label: 'Instagram', icon: Instagram},
                        {id: 'call', label: 'Llamada', icon: Phone},
                        {id: 'music', label: 'Spotify', icon: Disc3},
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
                        <span className="text-[10px] text-[#9CA3AF] truncate max-w-full">
                          {app.label}
                        </span>
                      </button>
                    ))}
                  </div>
                </>
              )}

              {backdrop === 'lockscreen' && (
                <div className="flex-1 flex flex-col items-center justify-between py-6">
                  <div className="text-center">
                    <div className="text-xs text-[#9CA3AF]">Pantalla bloqueada</div>
                    <div className="font-display text-6xl font-semibold text-[#F4F4F5] tabular-nums tracking-tight mt-1">
                      15:00
                    </div>
                  </div>
                  <div className="w-full rounded-2xl bg-[#16161B] border border-[#26262B] p-3 text-center text-[11px] text-[#9CA3AF]">
                    {calibration.hideOnLockScreen
                      ? 'Privacidad activa: los mensajes se ocultan en bloqueo'
                      : 'Vista previa de mensajes visible en bloqueo'}
                  </div>
                </div>
              )}

              {backdrop === 'maps' && (
                <div className="flex-1 rounded-2xl bg-[#121216] border border-[#26262B] p-4 flex flex-col justify-between">
                  <div className="text-xs font-medium text-[#D4D4D8]">
                    App en pantalla completa · Sin interferencias con la barra superior
                  </div>
                  <div className="rounded-xl bg-[#0B0B0D] border border-[#26262B] p-3 flex items-center justify-between">
                    <div>
                      <div className="text-xs font-semibold text-[#F4F4F5]">Centro · 12 min</div>
                      <div className="text-[11px] text-[#9CA3AF]">Notch ligero flotando arriba</div>
                    </div>
                  </div>
                </div>
              )}

              {backdrop === 'apps' && (
                <div className="flex-1 flex flex-col gap-2 pt-1">
                  <div className="text-xs font-medium text-[#9CA3AF]">
                    Todas las apps conectadas
                  </div>
                  {(
                    [
                      {id: 'whatsapp', title: 'WhatsApp', desc: whatsappMsg.sender},
                      {id: 'instagram', title: 'Instagram', desc: instagramMsg.sender},
                      {id: 'other_app', title: otherAppMsg.app, desc: otherAppMsg.sender},
                      {id: 'call', title: 'Teléfono', desc: 'Llamada entrante'},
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
                        activity === row.id
                          ? 'bg-[#1A1A20] border-[#D71921]'
                          : 'bg-[#16161B] border-[#26262B] hover:border-[#3A3A44]'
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
          Nothing Phone (3) · Toca el notch para expandir o fuera para cerrar
        </span>
      </div>
    </div>
  );
};
